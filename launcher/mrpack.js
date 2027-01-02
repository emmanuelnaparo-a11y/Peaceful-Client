// Importa um modpack do Modrinth (.mrpack) para uma pasta de instância nova.
const fs=require('node:fs'),path=require('node:path'),crypto=require('node:crypto'),Zip=require('adm-zip');
const HOSTS=new Set(['cdn.modrinth.com','github.com','raw.githubusercontent.com','gitlab.com']);
const LIMITE=2*1024**3;

// caminho relativo que nunca sai da pasta da instância
function seguro(base,rel){
  const partes=String(rel).split(/[\\/]/);
  if(partes.some(p=>!p||p==='.'||p==='..'||/[<>:"|?*\x00-\x1f]|[. ]$/.test(p)||/^(con|prn|aux|nul|com\d|lpt\d)(\.|$)/i.test(p)))
    throw Error('o pacote tem um caminho inválido: '+rel);
  return path.join(base,...partes);
}
function ler(arquivo,versoes){
  const zip=new Zip(arquivo),entrada=zip.getEntry('modrinth.index.json');
  if(!entrada)throw Error('não é um .mrpack (falta modrinth.index.json)');
  const idx=JSON.parse(entrada.getData().toString('utf8')),dep=idx.dependencies||{};
  if(idx.formatVersion!==1||idx.game!=='minecraft'||!Array.isArray(idx.files))throw Error('formato de .mrpack não suportado');
  if(dep.forge||dep.neoforge||dep['quilt-loader']||!dep['fabric-loader'])throw Error('o Peaceful só aceita modpacks Fabric');
  if(!versoes.includes(dep.minecraft))throw Error('Minecraft '+dep.minecraft+' não é suportado pelo Peaceful');
  return {zip,idx,version:dep.minecraft,name:String(idx.name||'Modpack').trim().slice(0,32)||'Modpack'};
}
async function instalar(pacote,destino,aviso=()=>{},get=fetch){
  const arquivos=pacote.idx.files.filter(f=>f.env?.client!=='unsupported');
  if(arquivos.length>2000)throw Error('pacote grande demais');
  let total=0,n=0;
  for(const f of arquivos){
    const alvo=seguro(destino,f.path),sha=f.hashes?.sha512;
    const url=(f.downloads||[]).find(u=>{try{const x=new URL(u);return x.protocol==='https:'&&HOSTS.has(x.hostname)}catch{return false}});
    if(!url||!/^[a-f0-9]{128}$/i.test(sha||''))throw Error('arquivo sem origem ou verificação segura: '+f.path);
    const r=await get(url,{headers:{'user-agent':'peaceful-client'},signal:AbortSignal.timeout(300000)});
    if(!r.ok)throw Error('falha ao baixar '+f.path+' ('+r.status+')');
    const dados=Buffer.from(await r.arrayBuffer());
    if((total+=dados.length)>LIMITE)throw Error('pacote grande demais');
    if(crypto.createHash('sha512').update(dados).digest('hex')!==sha.toLowerCase())throw Error('arquivo alterado: '+f.path);
    fs.mkdirSync(path.dirname(alvo),{recursive:true});fs.writeFileSync(alvo,dados);
    aviso(Math.round(++n/arquivos.length*100));
  }
  // overrides primeiro; client-overrides tem prioridade
  for(const pasta of ['overrides/','client-overrides/'])for(const e of pacote.zip.getEntries()){
    if(e.isDirectory||!e.entryName.startsWith(pasta))continue;
    const alvo=seguro(destino,e.entryName.slice(pasta.length));
    if((total+=e.header.size)>LIMITE)throw Error('pacote grande demais');
    fs.mkdirSync(path.dirname(alvo),{recursive:true});fs.writeFileSync(alvo,e.getData());
  }
  return n;
}
module.exports={ler,instalar,seguro};
