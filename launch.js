// Processo separado: baixa Java e o jogo. Encerrar este processo cancela o download.
const fs=require('fs'),path=require('path'),{execFileSync}=require('child_process'),{limpar}=require('./manut'),{janela,versaoJava}=require('./ajustes'),{Client}=require('minecraft-launcher-core');
const send=m=>process.parentPort.postMessage(m);
const {javaFor,fabric}=require('./preparar');
const {onlineUrl}=require('./config.json');
function find(dir){if(!fs.existsSync(dir))return;for(const e of fs.readdirSync(dir,{withFileTypes:true})){const p=path.join(dir,e.name);if(e.isDirectory()){const f=find(p);if(f)return f}else if(e.name=='javaw.exe')return p}}
async function java(root,v){
  if(process.platform!='win32')return'java';
  const dir=path.join(root,'java-'+v);let exe=find(dir);if(exe)return exe;
  send({phase:'Baixando Java '+v});
  const r=await fetch(`https://api.adoptium.net/v3/binary/latest/${v}/ga/windows/x64/jre/hotspot/normal/eclipse`);
  if(!r.ok)throw new Error('Não foi possível baixar o Java ('+r.status+')');
  const zip=dir+'.zip',tmp=dir+'.tmp';fs.writeFileSync(zip,Buffer.from(await r.arrayBuffer()));
  fs.rmSync(tmp,{recursive:true,force:true});fs.mkdirSync(tmp,{recursive:true});
  execFileSync('tar',['-xf',zip,'-C',tmp]);fs.rmSync(dir,{recursive:true,force:true});fs.renameSync(tmp,dir);fs.rmSync(zip);
  const installed=find(dir);
  if(!installed)throw new Error('O pacote Java '+v+' não contém javaw.exe.');
  return installed;
}
// Java escolhido nos Ajustes; sem escolha, o launcher baixa o certo
function escolhido(exe,precisa){
  const v=versaoJava(exe);
  if(v<precisa)throw new Error(`O Java escolhido em Ajustes ${v?'é o '+v:'não abriu'}. Esta versão precisa do ${precisa} ou mais novo. Volte para Automático.`);
  return exe;
}
process.parentPort.once('message',async({data:{root,inst,auth,server,cfg}})=>{
  try{
    fs.mkdirSync(root,{recursive:true});
    const precisa=javaFor(inst.version),javaPath=cfg.java?escolhido(cfg.java,precisa):await java(root,precisa),mc=new Client();let log='';
    mc.on('progress',p=>send({phase:'Baixando '+p.type,pct:p.total?Math.round(p.task/p.total*100):0}));
    const dir=path.join(root,'instances',inst.id),arq=path.join(dir,'launcher.log');fs.mkdirSync(dir,{recursive:true});fs.writeFileSync(arq,'');
    // endereço do online para o mod; só quando o Worker já foi publicado
    if(/^https:\/\//.test(onlineUrl||'')){fs.mkdirSync(path.join(dir,'config'),{recursive:true});fs.writeFileSync(path.join(dir,'config','peaceful-online.txt'),onlineUrl);}
    const anota=d=>{try{fs.appendFileSync(arq,limpar(String(d),auth.access_token)+'\n')}catch{}};
    let ready=false;mc.on('data',d=>{anota(d);log=(log+d).slice(-3000);if(!ready&&String(d).includes('Sound engine started')){ready=true;send({ready:true})}});mc.on('debug',d=>{anota(d);log=(log+d+'\n').slice(-3000)});
    mc.on('close',code=>{send({done:true,error:code!==0?limpar(log||'O Minecraft fechou com código '+code,auth.access_token):null});setTimeout(()=>process.exit(),200)});
    send({phase:'Preparando'});
    send({phase:'Preparando Fabric'});
    const custom=await fabric(root,inst.version);
    const quick=server?{quickPlay:{type:+inst.version.split('.')[1]>=20?'multiplayer':'legacy',identifier:server}}:{};
    const child=await mc.launch({...quick,window:janela(cfg),authorization:auth,root,javaPath,version:{number:inst.version,type:'release',custom},memory:{max:inst.ram+'G',min:Math.ceil(inst.ram/2)+'G'},customArgs:[...(cfg.gpuTarget?['-Dpeaceful.gpu='+cfg.gpuTarget]:[]),...(cfg.fpsCap?['-Dpeaceful.fps='+cfg.fpsCap]:[]),'-XX:+UnlockExperimentalVMOptions','-XX:+UseG1GC','-XX:G1NewSizePercent=20','-XX:G1ReservePercent=20','-XX:G1HeapRegionSize=32M','-XX:MaxGCPauseMillis=50','-XX:+ParallelRefProcEnabled','-XX:+DisableExplicitGC','-Xlog:gc'],overrides:{gameDirectory:path.join(root,'instances',inst.id)}});
    if(!child)throw new Error(log||'O jogo não abriu');
    send({running:true});
  }catch(e){try{fs.appendFileSync(path.join(root,'instances',inst.id,'launcher.log'),limpar(String(e.stack||e),auth.access_token))}catch{}send({done:true,error:limpar(String(e.message||e),auth.access_token)});setTimeout(()=>process.exit(),200)}
});
