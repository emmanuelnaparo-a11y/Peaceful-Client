// Reparar instância e registro do jogo.
const fs=require('fs'),path=require('path');
// apaga só o que o launcher baixa de novo; mundos, mods e ajustes ficam
function reparar(root,version){
  if(!/^\d+\.\d+(\.\d+)?$/.test(version))throw new Error('Versão inválida');
  for(const p of [['versions',version],['versions','fabric-'+version],['natives',version],['libraries']])fs.rmSync(path.join(root,...p),{recursive:true,force:true});
}
const limpar=(t,token)=>(token?t.split(token).join('***'):t).replace(/(--accessToken[ ,=]+)[^\s,]+/g,'$1***').replace(/eyJ[\w-]+\.[\w-]+\.[\w-]+/g,'***');
function fim(f,max=20000){
  try{const n=fs.statSync(f).size,len=Math.min(n,max),b=Buffer.alloc(len),h=fs.openSync(f,'r');
    try{fs.readSync(h,b,0,len,n-len)}finally{fs.closeSync(h)}return b.toString('utf8')}catch{return''}
}
function registro(dir){
  return limpar([['LAUNCHER','launcher.log'],['JOGO',path.join('logs','latest.log')]]
    .map(([t,f])=>[t,fim(path.join(dir,f))]).filter(x=>x[1]).map(([t,x])=>`== ${t} ==\n${x}`).join('\n'));
}
// duplicar, backup e restauração; as cópias são assíncronas para não travar a janela
const pasta=(root,...p)=>{if(!/^[a-z0-9]+$/i.test(p[1]))throw new Error('Instância inválida');return path.join(root,...p)};
// copia para um nome provisório: uma cópia interrompida nunca conta como pronta
async function copiar(de,para){const t=para+'.tmp';fs.rmSync(t,{recursive:true,force:true});
  try{await fs.promises.cp(de,t,{recursive:true});fs.renameSync(t,para)}catch(e){fs.rmSync(t,{recursive:true,force:true});throw e}}
async function duplicar(root,de,para){
  const o=pasta(root,'instances',de),d=pasta(root,'instances',para);if(fs.existsSync(d))throw new Error('A cópia já existe');
  if(fs.existsSync(o))await copiar(o,d);
}
const backups=(root,id)=>{try{return fs.readdirSync(pasta(root,'backups',id)).filter(n=>/^\d+$/.test(n)).sort((a,b)=>a-b)}catch{return[]}};
async function backup(root,id){
  const o=pasta(root,'instances',id),b=pasta(root,'backups',id);
  if(!fs.existsSync(o))throw new Error('Ainda não há nada para guardar. Abra o jogo uma vez.');
  fs.mkdirSync(b,{recursive:true});await copiar(o,path.join(b,String(Date.now())));
  // ficam os 3 mais novos
  for(const n of backups(root,id).slice(0,-3))fs.rmSync(path.join(b,n),{recursive:true,force:true});
}
async function restaurar(root,id){
  const ultimo=backups(root,id).pop();if(!ultimo)throw new Error('Esta instância ainda não tem backup');
  const d=pasta(root,'instances',id),antes=d+'.antes';fs.rmSync(antes,{recursive:true,force:true});
  if(fs.existsSync(d))fs.renameSync(d,antes);
  try{await copiar(path.join(pasta(root,'backups',id),ultimo),d)}catch(e){if(fs.existsSync(antes))fs.renameSync(antes,d);throw e}
  fs.rmSync(antes,{recursive:true,force:true});
  return +ultimo;
}
// importa mods (só Fabric), config, opções e servidores de uma pasta .minecraft
async function importar(root,id,origem){
  const d=pasta(root,'instances',id),o=path.resolve(origem),tem=f=>fs.existsSync(path.join(o,f));
  if(o===d||o.startsWith(d+path.sep)||d.startsWith(o+path.sep))throw new Error('Escolha uma pasta fora desta instância');
  if(!['mods','config','options.txt'].some(tem))throw new Error('Essa pasta não tem mods, config nem options.txt');
  // o que já existe na instância fica guardado antes de qualquer mudança
  if(fs.existsSync(d))await backup(root,id);
  const r={mods:0,pulados:0,config:tem('config'),opcoes:tem('options.txt')};
  fs.mkdirSync(path.join(d,'mods'),{recursive:true});
  for(const n of tem('mods')?fs.readdirSync(path.join(o,'mods')):[]){
    if(!/\.jar(\.disabled)?$/i.test(n))continue;
    const de=path.join(o,'mods',n),base=path.join(d,'mods',n.replace(/\.disabled$/i,''));
    // o launcher já cuida da Fabric API e do Peaceful; nomes de arquivos ficam sem compressão dentro do .jar
    if(/^(fabric-api|peaceful)/i.test(n)||fs.existsSync(base)||fs.existsSync(base+'.disabled')||!fs.statSync(de).isFile()||!fs.readFileSync(de).includes('fabric.mod.json')){r.pulados++;continue}
    await fs.promises.copyFile(de,path.join(d,'mods',n));r.mods++;
  }
  if(r.config)await fs.promises.cp(path.join(o,'config'),path.join(d,'config'),{recursive:true,force:false});
  if(r.opcoes){const t=path.join(d,'options.txt');if(fs.existsSync(t))fs.copyFileSync(t,t+'.antes');fs.copyFileSync(path.join(o,'options.txt'),t)}
  if(tem('servers.dat')&&!fs.existsSync(path.join(d,'servers.dat')))fs.copyFileSync(path.join(o,'servers.dat'),path.join(d,'servers.dat'));
  return r;
}
// perfil do mod: módulos, ajustes, posições do HUD e armas. Waypoints ficam de fora (revelam bases).
const PERFIL=['peaceful.txt','peaceful-guarda.txt'];
function exportar(root,id,destino){
  const c=path.join(pasta(root,'instances',id),'config'),arquivos={};
  for(const n of PERFIL)if(fs.existsSync(path.join(c,n)))arquivos[n]=fs.readFileSync(path.join(c,n),'utf8');
  if(!Object.keys(arquivos).length)throw new Error('Esta instância ainda não tem perfil. Abra o jogo e o menu uma vez.');
  fs.writeFileSync(destino,JSON.stringify({peaceful:1,arquivos}));
}
function receber(root,id,origem){
  const c=path.join(pasta(root,'instances',id),'config');let j;
  try{if(fs.statSync(origem).size<300000)j=JSON.parse(fs.readFileSync(origem,'utf8'))}catch{}
  // só os nomes conhecidos são gravados: o arquivo pode vir de outra pessoa
  const novos=PERFIL.filter(n=>j?.peaceful===1&&typeof j.arquivos?.[n]=='string');
  if(!novos.length)throw new Error('Esse arquivo não é um perfil do Peaceful');
  fs.mkdirSync(c,{recursive:true});
  for(const n of novos){const f=path.join(c,n);if(fs.existsSync(f))fs.copyFileSync(f,f+'.antes');fs.writeFileSync(f,j.arquivos[n])}
}
module.exports={exportar,receber,importar,reparar,registro,limpar,duplicar,backup,backups,restaurar};
