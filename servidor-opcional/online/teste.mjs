// node teste.mjs  (D1 imitado com SQLite, Mojang imitada)
import { DatabaseSync } from 'node:sqlite';
import fs from 'node:fs';
import assert from 'node:assert';
import w from './worker.js';
const s = new DatabaseSync(':memory:'); s.exec(fs.readFileSync(new URL('schema.sql', import.meta.url), 'utf8'));
const DB = { prepare: q => ({ bind: (...a) => ({ run: async () => s.prepare(q).run(...a), first: async () => s.prepare(q).get(...a) ?? null, all: async () => ({ results: s.prepare(q).all(...a) }) }) }) };
globalThis.fetch = async u => { const n = new URL(u).searchParams.get('username'), id = { Ana: 'abc', Bia: 'def' }[n]; return id ? Response.json({ id, name: n }) : new Response(null, { status: 204 }); };
const call = async (path, body, token) => { const r = await w.fetch(new Request('https://x' + path, { method: body ? 'POST' : 'GET', body: body && JSON.stringify(body), headers: token ? { authorization: 'Bearer ' + token } : {} }), { DB }); return [r.status, await r.json()]; };
const [, { serverId }] = await call('/auth');
const [ok, { token }] = await call('/auth', { nick: 'Ana', serverId }); assert.equal(ok, 200);
assert.equal((await call('/auth', { nick: 'Ana', serverId }))[0], 401); // não repete
assert.equal((await call('/ping', {}, 'falso'))[0], 401);
assert.equal((await call('/ping', {}, token))[1].online, 1);
assert.deepEqual((await call('/sala', { sala: 'a'.repeat(64) }, token))[1].users, ['abc']);
const bia = (await call('/auth', { nick: 'Bia', serverId: (await call('/auth'))[1].serverId }))[1].token;
const lista = async t => (await call('/amigos', {}, t))[1];
assert.equal((await call('/amigos', {}, 'falso'))[0], 401);
await call('/ping', { servidor: 'jogo.exemplo.com:25565' }, token);
await call('/amigos/pedir', { nick: 'bia' }, token);
assert.deepEqual(await lista(bia), { amigos: [], pedidos: ['Ana'] });
assert.deepEqual(await lista(token), { amigos: [], pedidos: [] }); // sem aceite, nada aparece
await call('/amigos/pedir', { nick: 'Ana' }, bia);
assert.deepEqual(await lista(bia), { amigos: [{ nick: 'Ana', online: true, servidor: 'jogo.exemplo.com:25565' }], pedidos: [] });
await call('/ping', {}, token); // parou de compartilhar
assert.equal((await lista(bia)).amigos[0].servidor, null);
await call('/ping', { servidor: '<script>' }, token);
assert.equal((await lista(bia)).amigos[0].servidor, null);
s.prepare('UPDATE users SET visto = 0 WHERE uuid = ?').run('abc');
assert.equal((await lista(bia)).amigos[0].online, false);
assert.deepEqual((await call('/amigos/pedir', { nick: 'Ninguem' }, bia))[1], { ok: true });
assert.equal((await call('/amigos/pedir', { nick: "a' OR 1" }, bia))[0], 400);
await call('/amigos/remover', { nick: 'Ana' }, bia);
assert.deepEqual(await lista(bia), { amigos: [], pedidos: [] });
assert.deepEqual(await lista(token), { amigos: [], pedidos: [] });
assert.deepEqual(await call('/saude'), [200, { ok: true }]);
globalThis.fetch = async () => new Response(null, { status: 403 });
assert.equal((await call('/auth', { nick: 'Ana', serverId: (await call('/auth'))[1].serverId }))[0], 502);
console.log('worker: todos os testes passaram');
