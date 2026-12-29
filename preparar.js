// Preparação local do Peaceful. Não usa o perfil global do Minecraft.
const fs=require('node:fs'),path=require('node:path'),crypto=require('node:crypto');
const versions=require('./versions.json');
function javaFor(version){
  if(!versions.includes(version))throw new Error('Versão de Minecraft não suportada.');
  const [,minor,patch=0]=version.split('.').map(Number);
  return minor>20||(minor===20&&patch>=5)?21:17;
}
function select(instances,id,maxRam,server){
  if(typeof id!=='string'||!/^[a-zA-Z0-9_-]{1,80}$/.test(id))throw new Error('Identificador de instância inválido.');
  const matches=instances.filter(i=>i?.id===id);
  if(matches.length!==1)throw new Error('Instância indisponível. Selecione outra em Instâncias.');
  const inst=matches[0];
  javaFor(inst.version);
  if(server!=null){
    if(typeof server!=='string'||!/^([a-z0-9_-]+\.)*[a-z0-9_-]+(:\d{1,5})?$/i.test(server)||server.length>259)
      throw new Error('Endereço do servidor inválido.');
    const port=Number(server.split(':')[1]??25565);
    if(port<1||port>65535)throw new Error('Porta inválida. Use de 1 a 65535.');
  }
  return {id,name:inst.name,version:inst.version,ram:Math.min(maxRam,Math.max(2,Math.floor(Number(inst.ram)||2)))};
}
function atomic(file,bytes){
  fs.mkdirSync(path.dirname(file),{recursive:true});
  const tmp=file+'.'+crypto.randomUUID()+'.tmp';
  try{fs.writeFileSync(tmp,bytes,{flag:'wx'});fs.renameSync(tmp,file)}
  finally{fs.rmSync(tmp,{force:true})}
}
const digest=data=>crypto.createHash('sha256').update(data).digest('hex');
function checkJar(base,version){
  javaFor(version);
  const file=path.join(base,'peaceful-'+version+'.jar');
  if(!fs.existsSync(file))throw new Error('Falta o mod Peaceful para Minecraft '+version+'. Reinstale o pacote completo.');
  let expected;
  try{expected=JSON.parse(fs.readFileSync(path.join(base,'peaceful-jars.json'),'utf8'))[version]}catch{}
  if(!expected)throw new Error('Falta o índice peaceful-jars.json do pacote. Use o build completo do launcher.');
  const data=fs.readFileSync(file);
  if(digest(data)!==expected)throw new Error('O mod Peaceful de '+version+' foi trocado ou está danificado. Reinstale o launcher.');
  return {data,expected};
}
function installJar(dir,jar){
  const file=path.join(dir,'mods','peaceful.jar');
  if(fs.existsSync(file)&&digest(fs.readFileSync(file))===jar.expected)return false;
  atomic(file,jar.data);return true;
}
function validProfile(profile,v){
  return profile?.inheritsFrom===v && typeof profile.mainClass==='string' && profile.mainClass.endsWith('.KnotClient') &&
    Array.isArray(profile.libraries) && profile.libraries.some(lib=>lib?.name?.startsWith('net.fabricmc:fabric-loader:'));
}
async function fabric(root,v,request=fetch){
  javaFor(v);
  const custom='fabric-'+v,file=path.join(root,'versions',custom,custom+'.json');
  try{if(validProfile(JSON.parse(fs.readFileSync(file,'utf8')),v))return custom}catch{}
  const meta='https://meta.fabricmc.net/v2/versions/loader/'+v;
  async function get(url){
    const r=await request(url,{signal:AbortSignal.timeout(30000)});
    if(!r.ok)throw new Error('Fabric indisponível para '+v+' (HTTP '+r.status+').');
    return r.json();
  }
  const list=await get(meta);
  const loader=Array.isArray(list)&&list.find(x=>x.loader?.stable===true&&x.loader.version)?.loader.version;
  if(!loader)throw new Error('Sem Fabric Loader estável para '+v+'.');
  const profile=await get(meta+'/'+encodeURIComponent(loader)+'/profile/json');
  if(!validProfile(profile,v)||!profile.libraries.some(l=>l.name==='net.fabricmc:fabric-loader:'+loader))
    throw new Error('O perfil do Fabric não corresponde ao Minecraft '+v+'. Tente novamente.');
  atomic(file,JSON.stringify(profile));return custom;
}
module.exports={javaFor,select,atomic,checkJar,installJar,fabric};
