import {codes,cleanup} from './codes.js';
// Peaceful online (Cloudflare Worker + D1). O token da conta Minecraft nunca chega aqui.
const json = (d, status = 200) => new Response(JSON.stringify(d), { status, headers: { 'content-type': 'application/json' } });
const hex = b => [...new Uint8Array(b)].map(x => x.toString(16).padStart(2, '0')).join('');
const sha = async s => hex(await crypto.subtle.digest('SHA-256', new TextEncoder().encode(s)));
const rand = () => hex(crypto.getRandomValues(new Uint8Array(20)));

// Amizade = os dois lados pediram. Uma linha (de, para) é um pedido.
const LIMITE = 100;
async function amigos(rota, body, db, eu, now) {
  if (rota === '/amigos') {
    const amigos = await db.prepare(`SELECT u.nick, u.visto, u.servidor FROM amigos a JOIN amigos b ON b.de = a.para AND b.para = a.de
      JOIN users u ON u.uuid = a.para WHERE a.de = ? ORDER BY u.visto DESC`).bind(eu).all();
    const pedidos = await db.prepare(`SELECT u.nick FROM amigos a JOIN users u ON u.uuid = a.de
      WHERE a.para = ? AND NOT EXISTS (SELECT 1 FROM amigos b WHERE b.de = a.para AND b.para = a.de) LIMIT ${LIMITE}`).bind(eu).all();
    return json({
      amigos: amigos.results.map(u => { const on = u.visto > now - 150; return { nick: u.nick, online: on, servidor: on ? u.servidor : null }; }),
      pedidos: pedidos.results.map(u => u.nick),
    });
  }
  const nick = String(body.nick || '');
  if (!/^\w{1,16}$/.test(nick)) return json({ erro: 'nick' }, 400);
  const outro = await db.prepare('SELECT uuid FROM users WHERE nick = ? COLLATE NOCASE ORDER BY visto DESC').bind(nick).first();
  if (rota === '/amigos/pedir') {
    const { n } = await db.prepare('SELECT COUNT(*) AS n FROM amigos WHERE de = ?').bind(eu).first();
    if (n >= LIMITE) return json({ erro: 'cheio' }, 400);
    // a resposta é a mesma com nick desconhecido, para não revelar quem usa o Peaceful
    if (outro && outro.uuid !== eu) await db.prepare('INSERT OR IGNORE INTO amigos VALUES (?, ?)').bind(eu, outro.uuid).run();
    return json({ ok: true });
  }
  if (rota === '/amigos/remover') {
    if (outro) await db.prepare('DELETE FROM amigos WHERE (de = ?1 AND para = ?2) OR (de = ?2 AND para = ?1)').bind(eu, outro.uuid).run();
    return json({ ok: true });
  }
  return json({ erro: 'rota' }, 404);
}

export default {
  async scheduled(event,env){await cleanup(env,Math.floor(event.scheduledTime/1000))},
  async fetch(req, env) {
    const { pathname } = new URL(req.url), db = env.DB, now = Math.floor(Date.now() / 1000);
    if(pathname==="/profiles"||pathname.startsWith("/profiles/"))return codes(req,env,pathname,now);
    const body = req.method === 'POST' ? await req.json().catch(() => ({})) : {};
    // usado pelo workflow para conferir se o Worker e o banco respondem
    if (pathname === '/saude') { await db.prepare('SELECT COUNT(*) AS n FROM nonces').bind().first(); return json({ ok: true }); }
    if (pathname === '/auth' && req.method === 'GET') {
      const id = rand();
      await db.prepare('DELETE FROM nonces WHERE ate < ?').bind(now).run();
      await db.prepare('INSERT INTO nonces VALUES (?, ?)').bind(id, now + 60).run();
      return json({ serverId: id });
    }
    if (pathname === '/auth' && req.method === 'POST') {
      const nick = String(body.nick || ''), id = String(body.serverId || '');
      if (!/^\w{1,16}$/.test(nick)) return json({ erro: 'nick' }, 400);
      const used = await db.prepare('DELETE FROM nonces WHERE id = ? AND ate >= ? RETURNING id').bind(id, now).first();
      if (!used) return json({ erro: 'expirado' }, 401);
      const r = await fetch(`https://sessionserver.mojang.com/session/minecraft/hasJoined?username=${nick}&serverId=${id}`);
      // bloqueio ou queda da Mojang não é culpa da conta
      if (r.status === 403 || r.status === 429 || r.status >= 500) return json({ erro: 'mojang', status: r.status }, 502);
      if (r.status !== 200) return json({ erro: 'conta' }, 401);
      const p = await r.json(), token = rand();
      await db.prepare('INSERT OR REPLACE INTO users (uuid, token, visto, sala, nick, servidor) VALUES (?, ?, ?, NULL, ?, NULL)').bind(p.id, await sha(token), now, String(p.name || nick)).run();
      return json({ token });
    }
    const token = (req.headers.get('authorization') || '').replace('Bearer ', '');
    const me = token && await db.prepare('SELECT uuid FROM users WHERE token = ?').bind(await sha(token)).first();
    if (!me || req.method !== 'POST') return json({ erro: 'auth' }, 401);
    const sala = /^[0-9a-f]{64}$/.test(body.sala) ? body.sala : null;
    if (pathname === '/ping' || pathname === '/sala') {
      // o servidor do jogo só é guardado se o mod mandar (opção do jogador) e só amigos aceitos o veem
      // uma gravação só por pedido: o plano grátis limita as linhas gravadas por dia
      if (pathname === '/ping') await db.prepare('UPDATE users SET visto = ?, sala = ?, servidor = ? WHERE uuid = ?')
        .bind(now, sala, typeof body.servidor === 'string' && /^[\w.-]{1,253}(:\d{1,5})?$/.test(body.servidor) ? body.servidor : null, me.uuid).run();
      else await db.prepare('UPDATE users SET visto = ?, sala = ? WHERE uuid = ?').bind(now, sala, me.uuid).run();
      if (pathname === '/ping') return json({ online: (await db.prepare('SELECT COUNT(*) AS n FROM users WHERE visto > ?').bind(now - 150).first()).n });
      const r = sala ? await db.prepare('SELECT uuid FROM users WHERE sala = ? AND visto > ? LIMIT 100').bind(sala, now - 150).all() : { results: [] };
      return json({ users: r.results.map(u => u.uuid) });
    }
    if (pathname === '/amigos' || pathname.startsWith('/amigos/')) return amigos(pathname, body, db, me.uuid, now);
    return json({ erro: 'rota' }, 404);
  }
};
