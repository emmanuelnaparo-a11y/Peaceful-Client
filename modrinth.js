const fs=require('fs'),path=require('path'),crypto=require('crypto');
const API='https://api.modrinth.com/v2',UA={headers:{'User-Agent':'PeacefulClient/0.3'}};
const {atomic}=require('./preparar');
const options=(signal,ms)=>({...UA,signal:signal?AbortSignal.any([signal,AbortSignal.timeout(ms)]):AbortSignal.timeout(ms)});
async function get(u,signal){const r=await fetch(API+u,options(signal,30000));if(!r.ok)throw new Error(r.status==429?'Muitas buscas. Espere um pouco.':'Modrinth respondeu '+r.status);return r.json()}
const TYPES={mod:['mods','fabric'],shader:['shaderpacks','iris'],resourcepack:['resourcepacks','minecraft']};
exports.search=async({q,type,version,offset=0})=>(await get(`/search?limit=24&offset=${+offset}&query=${encodeURIComponent(q)}&facets=${encodeURIComponent(JSON.stringify([['project_type:'+type],['versions:'+version]]))}`)).hits;
// registro do que foi instalado em cada instância (só conta se o arquivo ainda existir)
const read=dir=>{try{return JSON.parse(fs.readFileSync(path.join(dir,'peaceful-mods.json')))}catch{return{}}};
exports.installed=dir=>Object.entries(read(dir)).filter(([,f])=>fs.existsSync(path.join(dir,f))||fs.existsSync(path.join(dir,f+'.disabled'))).map(([id])=>id);
exports.install=async function install({project,type,version,dir,signal},seen=new Set){
  signal?.throwIfAborted();
  if(seen.has(project))return;seen.add(project);
  if(exports.installed(dir).includes(project))return;
  const[folder,loader]=TYPES[type];
  const v=(await get(`/project/${project}/version?game_versions=${encodeURIComponent(JSON.stringify([version]))}&loaders=${encodeURIComponent(JSON.stringify([loader]))}`,signal))[0];
  if(!v)throw new Error('Sem arquivo para a versão '+version);
  if(!exports.installed(dir).includes(v.project_id)){
    const f=v.files.find(f=>f.primary)||v.files[0],r=await fetch(f.url,options(signal,120000));if(!r.ok)throw new Error('Download falhou ('+r.status+')');
    const buf=Buffer.from(await r.arrayBuffer());
    if(crypto.createHash('sha1').update(buf).digest('hex')!=f.hashes.sha1)throw new Error('Arquivo corrompido. Tente de novo.');
    const rel=path.join(folder,path.basename(f.filename));
    signal?.throwIfAborted();
    atomic(path.join(dir,rel),buf);
    atomic(path.join(dir,'peaceful-mods.json'),JSON.stringify({...read(dir),[v.project_id]:rel}));
  }
  for(const d of v.dependencies)if(d.dependency_type=='required'&&d.project_id)await install({project:d.project_id,type:'mod',version,dir,signal},seen);
  if(type=='shader')await install({project:'iris',type:'mod',version,dir,signal},seen);
};

// A lista da biblioteca também mostra itens desativados. O jogo precisa da API ativa.
exports.ensureFabric=async function(dir,version,signal){
  const resolveApi=()=>{
    const record=read(dir);
    const file=record['fabric-api']||record['P7dR8mSH']||Object.values(record).find(f=>typeof f==='string'&&/^fabric-api-.*[.]jar$/i.test(path.basename(f)));
    if(typeof file!=='string'||path.dirname(file)!=='mods')return false;
    const full=path.join(dir,file);
    if(fs.existsSync(full+'.disabled')&&!fs.existsSync(full))throw new Error('Fabric API desativada. Ative a Fabric API em Mods para jogar.');
    if(!fs.existsSync(full))return false;
    if(!fs.statSync(full).size)throw new Error('Fabric API vazia. Remova o arquivo em Mods para baixar novamente.');
    return true;
  };
  // API colocada à mão conta: sem isto o launcher baixava uma segunda cópia
  if(require('./diagnostico').apiAtiva(dir,version))return;
  if(resolveApi())return;
  await exports.install({project:'fabric-api',type:'mod',version,dir,signal});
  signal?.throwIfAborted();
  if(!resolveApi())throw new Error('A Fabric API não foi instalada para '+version+'.');
};

// Mods de desempenho: entram uma vez por instância e nunca impedem o jogo de abrir.
// Quem remover na aba Mods não recebe de novo.
const PERF=[['sodium',/sodium-fabric|^sodium-[0-9m]/i],['lithium',/^lithium/i],['immediatelyfast',/^immediatelyfast/i],['ferrite-core',/^ferritecore/i],['entityculling',/^entityculling/i]];
exports.ensurePerf=async function(dir,version,signal){
  const marca=path.join(dir,'peaceful-desempenho.json');
  let feito=[];try{feito=JSON.parse(fs.readFileSync(marca))}catch{}
  let jars=[];try{jars=fs.readdirSync(path.join(dir,'mods'))}catch{}
  const optifine=jars.some(f=>/optifine|optifabric/i.test(f));
  for(const[slug,re]of PERF){
    if(feito.includes(slug)||optifine&&slug=='sodium'||jars.some(f=>re.test(f))){continue}
    try{await exports.install({project:slug,type:'mod',version,dir,signal});feito.push(slug)}
    catch(e){signal?.throwIfAborted();if(/Sem arquivo/.test(e.message))feito.push(slug)}
  }
  atomic(marca,JSON.stringify(feito));
};
