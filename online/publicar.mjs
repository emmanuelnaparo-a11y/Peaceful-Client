// Publica o online pela sua conta Cloudflare. Chamado pelo PUBLICAR-ONLINE.bat.
import { execSync } from 'node:child_process';
import fs from 'node:fs';
process.chdir(new URL('.', import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, '$1').replace(/%20/g, ' '));
const W = 'npx --yes wrangler@4';
const mostrar = c => execSync(`${W} ${c}`, { stdio: 'inherit' });
const ler = c => execSync(`${W} ${c}`, { encoding: 'utf8', stdio: ['inherit', 'pipe', 'inherit'] });
const achar = () => { const s = ler('d1 list --json'); return JSON.parse(s.slice(s.indexOf('['), s.lastIndexOf(']') + 1)).find(d => d.name === 'peaceful')?.uuid; };
let entrou = false;
try {
  console.log('\n1/4  Autorize no navegador que vai abrir...');
  mostrar('login'); entrou = true;
  console.log('\n2/4  Banco de dados...');
  let id = achar();
  if (!id) { mostrar('d1 create peaceful'); id = achar(); }
  if (!id) throw new Error('nao achei o banco peaceful');
  fs.writeFileSync('wrangler.toml', fs.readFileSync('wrangler.toml', 'utf8').replace(/^database_id = .*$/m, `database_id = "${id}"`));
  mostrar('d1 execute peaceful --remote --file schema.sql --yes');
  console.log('\n3/4  Publicando o servidor...');
  try { mostrar("r2 bucket info peaceful-profiles"); } catch { mostrar("r2 bucket create peaceful-profiles"); }
  const saida = ler('deploy'); console.log(saida);
  const url = saida.match(/https:\/\/[A-Za-z0-9.-]+\.workers\.dev/)?.[0];
  if (!url) throw new Error('sem endereco workers.dev. Abra "Workers & Pages" no site da Cloudflare e rode de novo');
  fs.writeFileSync('endereco.txt', url);
  if (fs.existsSync('../config.json')) {
    const c = JSON.parse(fs.readFileSync('../config.json', 'utf8'));
    c.onlineUrl = url;
    fs.writeFileSync('../config.json', JSON.stringify(c));
    console.log('Endereco gravado no config.json');
  }
  console.log('\n4/4  Conferindo...');
  let ok = false;
  for (let i = 0; i < 12 && !ok; i++) {
    ok = await fetch(url + '/saude').then(r => r.ok, () => false);
    if (!ok) await new Promise(r => setTimeout(r, 10000));
  }
  console.log(ok ? `\nPRONTO! Online no ar: ${url}` : `\nPublicado em ${url}, mas ainda nao respondeu. Abra ${url}/saude daqui a pouco.`);
} catch (e) {
  console.error('\nDEU ERRO: ' + e.message + '\nTire um print desta janela e me mande.');
  process.exitCode = 1;
} finally {
  if (entrou) try { mostrar('logout'); } catch {}
}
