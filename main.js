const central=require('./central'),core98=require('./core98');
const prep=require('./preparar'),diag=require('./diagnostico');
const {app,BrowserWindow,ipcMain,utilityProcess,shell,dialog}=require('electron'),fs=require('fs'),path=require('path'),os=require('os'),modrinth=require('./modrinth'),auth=require('./auth'),ping=require('./ping'),mods=require('./mods'),manut=require('./manut'),perfil=require('./perfil'),ajustes=require('./ajustes'),verificar=require('./verificar'),atualizacao=require('./atualizacao'),config=require('./config.json');
const discord=require('./discord')(config.discordClientId);
let nova=null;
async function atualizar(){const r=await atualizacao.procurar(config.repo,app.getVersion());nova=r.nova?r:null;return r}
const VERSIONS=require('./versions.json');
const maxRam=Math.max(2,Math.min(16,Math.floor(os.totalmem()/2**30/2)));
let win,session=null,game=null,copiando=false;
const db=()=>path.join(app.getPath('userData'),'instances.json');
const list=()=>{try{return JSON.parse(fs.readFileSync(db()))}catch{return[]}};
const write=l=>prep.atomic(db(),JSON.stringify(l,null,1));
const pf=()=>path.join(app.getPath('userData'),'perfil.json');
const guardar=()=>session&&perfil.salvar(pf(),session).catch(()=>{});
const af=()=>path.join(app.getPath('userData'),'ajustes.json');
const state=()=>({name:session?.name||null,instances:list(),versions:VERSIONS,maxRam,cfg:ajustes.ler(af()),versao:app.getVersion(),temRepo:!!config.repo});
// só aceita a miniatura gerada pela tela (JPEG pequeno)
const photo=f=>typeof f=='string'&&f.length<300000&&/^data:image\/jpeg;base64,[A-Za-z0-9+\/=]+$/.test(f)?f:'';
const emit=m=>win&&!win.isDestroyed()&&win.webContents.send('ev',m);
// sem conta Microsoft nada funciona, nem que a tela peça
const LIVRE=['state','login','logout','perfil','abrirLogin','novidades'];
const rota=(canal,fn)=>ipcMain.handle(canal,(...a)=>session||LIVRE.includes(canal)?fn(...a):null);
let pagina='';
rota('state',async()=>{if(!session)try{session=await auth.restore();guardar()}catch(e){return{...state(),error:'Não consegui entrar com a conta salva: '+e.message}}return state()});
rota('login',async()=>{try{session=await auth.login((code,uri)=>{pagina=uri;emit({code})});guardar();return state()}catch(e){return{...state(),error:e.message}}});
rota('abrirLogin',()=>/^https:\/\/([\w-]+\.)*(microsoft\.com|live\.com)\//.test(pagina)&&shell.openExternal(pagina));
rota('logout',()=>{if(game)return state();auth.logout();perfil.apagar(pf());session=null;return state()});
rota('save',(_,i)=>{const name=String(i.name).trim().slice(0,32),ram=Math.min(maxRam,Math.max(2,+i.ram||2));
  if(name&&VERSIONS.includes(i.version)){
    const id=require('crypto').randomUUID().replaceAll('-','');
    write([...list(),{id,name,version:i.version,ram,foto:photo(i.foto)}]);
    return {...state(),selectedId:id};
  }return state()});
rota('edit',(_,e)=>{const name=String(e.name).trim().slice(0,32),ram=Math.min(maxRam,Math.max(2,+e.ram||2));
  if(name)write(list().map(i=>i.id==e.id?{...i,name,ram,foto:photo(e.foto)}:i));return state()});
rota('del',(_,id)=>{if(!game&&!copiando&&list().some(i=>i.id==id)){write(list().filter(i=>i.id!=id));fs.rmSync(path.join(app.getPath('userData'),'game','backups',id),{recursive:true,force:true});fs.rmSync(path.join(app.getPath('userData'),'game','instances',id),{recursive:true,force:true})}return state()});
rota('play',async(_,{id,server}={})=>{
  if(game||copiando)return {error:game?'Já existe um jogo em preparação ou aberto.':'Espere a cópia terminar.'};
  const job={controller:new AbortController(),running:false};
  game=job;
  const signal=job.controller.signal;
  function finish(error){
    if(game!==job)return;
    game=null;discord.estado('No launcher');
    if(win&&!win.isDestroyed()&&win.isMinimized())win.restore();
    emit({done:true,error:signal.aborted?null:error||null});
  }
  try{
    const inst=prep.select(list(),id,maxRam,server),root=path.join(app.getPath('userData'),'game'),dir=path.join(root,'instances',inst.id);
    emit({step:0,phase:'Conferindo Peaceful '+inst.version});
    const jar=prep.checkJar(__dirname,inst.version);
    if(!(session?.expiresAt>Date.now()+120000)){
      emit({step:0,phase:'Renovando a sessão Microsoft'});
      const fresh=await auth.restore();
      signal.throwIfAborted();
      if(!fresh)throw new Error('Entre novamente com sua conta Microsoft.');
      session=fresh;
    }
    const prefs=ajustes.ler(af());
    if(prefs.autoRam)inst.ram=central.ram(dir,maxRam);
    if(prefs.autoBackup){
      emit({step:0,phase:'Backup de mundos e opções'});
      await central.backup(root,inst.id,signal);
      signal.throwIfAborted();
    }
    emit({step:0,phase:'Conferindo Fabric API'});
    await modrinth.ensureFabric(dir,inst.version,signal);
    await modrinth.ensurePerf(dir,inst.version,signal);
    signal.throwIfAborted();
    prep.installJar(dir,jar);
    const cfg=ajustes.ler(af()),child=job.child=utilityProcess.fork(path.join(__dirname,'launch.js'));
    child.on('message',m=>{
      if(game!==job||signal.aborted||job.ended)return;
      if(m.done){job.ended=true;job.error=m.error;return}
      if(m.running){job.running=true;discord.estado('Jogando Minecraft '+inst.version)}
      if(m.ready&&cfg.aoAbrir=='minimizar')win?.minimize();
      emit(m);
    });
    child.on('exit',code=>{
      const err=job.ended?job.error:'O processo de inicialização fechou inesperadamente ('+code+').';
      if(!err||signal.aborted)return finish(err);
      const why=core98.causa(err+'\n'+manut.registro(dir));
      finish(why+'\n\n'+err);
    });
    child.postMessage({root,inst,server,auth:session,cfg});
    return {ok:true};
  }catch(e){
    job.child?.kill();
    finish(manut.limpar(String(e.message||e),session?.access_token));
    return {ok:false};
  }
});
rota('cancel',()=>{
  if(!game||game.running||game.ended)return;
  game.controller.abort();game.child?.kill();
});
const sdb=()=>path.join(app.getPath('userData'),'servers.json');
const servers=()=>{try{return JSON.parse(fs.readFileSync(sdb()))}catch{return[]}};
const saveServers=l=>(fs.writeFileSync(sdb(),JSON.stringify(l)),l);
rota('servers',()=>servers());
rota('addServer',(_,ip)=>{ip=String(ip).trim();return /^[\w.-]+(:\d{1,5})?$/.test(ip)&&!servers().includes(ip)?saveServers([...servers(),ip]):servers()});
rota('delServer',(_,ip)=>saveServers(servers().filter(s=>s!=ip)));
rota('search',async(_,a)=>{try{return{hits:await modrinth.search(a)}}catch(e){return{error:e.message}}});
rota('install',async(_,{project,type,id})=>{const i=list().find(i=>i.id==id);if(!i)return'Crie uma instância';if(game)return'Feche o jogo antes de instalar';
  try{await modrinth.install({project,type,version:i.version,dir:path.join(app.getPath('userData'),'game','instances',i.id)});return''}catch(e){return e.message}});
rota('installed',(_,id)=>list().some(i=>i.id==id)?modrinth.installed(path.join(app.getPath('userData'),'game','instances',id)):[]);
const idir=id=>list().some(i=>i.id==id)?path.join(app.getPath('userData'),'game','instances',id):null;
rota('ping',(_,ip)=>servers().includes(ip)?ping(ip):{ok:false});
rota('mods',(_,id)=>idir(id)?mods.list(idir(id)):[]);
rota('modChange',(_,{id,file,action})=>{const d=idir(id);if(!d)return{mods:[]};if(game)return{mods:mods.list(d),error:'Feche o jogo antes de mexer nos mods'};
  try{return{mods:mods.change(d,file,action)}}catch(e){return{mods:mods.list(d),error:e.message}}});
rota('repair',(_,id)=>{const i=list().find(i=>i.id==id);if(!i)return'Instância não encontrada';if(game)return'Feche o jogo antes de reparar';
  try{manut.reparar(path.join(app.getPath('userData'),'game'),i.version);return''}catch(e){return'Não consegui reparar: '+e.message}});
// uma cópia por vez e nunca com o jogo aberto
async function copia(id,fn){
  const i=list().find(i=>i.id==id);if(!i)return'Instância não encontrada';
  if(game)return'Feche o jogo primeiro';if(copiando)return'Espere a cópia terminar';
  copiando=true;try{return await fn(i,path.join(app.getPath('userData'),'game'))}catch(e){return'Não deu certo: '+e.message}finally{copiando=false}}
rota('dup',async(_,id)=>{const msg=await copia(id,async(i,root)=>{const novo=Date.now().toString(36);await manut.duplicar(root,i.id,novo);
  write([...list(),{...i,id:novo,name:(i.name.slice(0,24)+' (cópia)')}]);return'Instância duplicada'});return{...state(),msg}});
rota('backup',(_,id)=>copia(id,async(i,root)=>{await manut.backup(root,i.id);return'Backup guardado (ficam os 3 últimos)'}));
rota('restore',(_,id)=>copia(id,async(i,root)=>'Restaurado o backup de '+new Date(await manut.restaurar(root,i.id)).toLocaleString('pt-BR')));
rota('import',(_,id)=>copia(id,async(i,root)=>{
  const e=await dialog.showOpenDialog(win,{title:dialogName('Escolha a pasta .minecraft ou de outra instância','Choose a .minecraft or instance folder'),defaultPath:path.join(app.getPath('appData'),'.minecraft'),properties:['openDirectory','showHiddenFiles']});
  if(e.canceled)return'';
  const r=await manut.importar(root,i.id,e.filePaths[0]);
  return `${r.mods} mods importados${r.pulados?`, ${r.pulados} pulados`:''}. Confira se são da versão ${i.version}.`}));
const dialogName=(pt,en)=>ajustes.ler(af()).idioma==='en'?en:pt;
const filtro=[{name:'Perfil Peaceful',extensions:['json']}];
rota('expPerfil',(_,id)=>copia(id,async(i,root)=>{
  const e=await dialog.showSaveDialog(win,{title:dialogName('Salvar perfil','Save profile'),defaultPath:'perfil-peaceful.json',filters:filtro});
  if(e.canceled)return'';manut.exportar(root,i.id,e.filePath);return'Perfil exportado'}));
rota('importMrpack',async()=>{
  if(game||copiando)return{error:'Feche o jogo antes de importar'};
  const e=await dialog.showOpenDialog(win,{title:dialogName('Escolha o modpack','Choose a modpack'),filters:[{name:'Modpack Modrinth',extensions:['mrpack']}],properties:['openFile']});
  if(e.canceled)return null;
  copiando=true;
  const id=require('crypto').randomUUID().replaceAll('-',''),dir=path.join(app.getPath('userData'),'game','instances',id);
  try{
    const mrpack=require('./mrpack'),p=mrpack.ler(e.filePaths[0],VERSIONS);
    const ok=await dialog.showMessageBox(win,{type:'warning',buttons:['Importar','Cancelar'],cancelId:1,message:p.name+' · '+p.version,detail:'Mods executam código no seu PC. Importe só pacotes em que você confia.'});
    if(ok.response!==0)return null;
    await mrpack.instalar(p,dir,pct=>emit({verificando:pct}));
    write([...list(),{id,name:p.name,version:p.version,ram:Math.min(maxRam,4),foto:''}]);
    return{...state(),selectedId:id};
  }catch(err){fs.rmSync(dir,{recursive:true,force:true});return{error:'Não consegui importar: '+err.message}}
  finally{copiando=false}
});
rota('impPerfil',(_,id)=>copia(id,async(i,root)=>{
  const e=await dialog.showOpenDialog(win,{title:dialogName('Escolha o perfil','Choose a profile'),filters:filtro,properties:['openFile']});
  if(e.canceled)return'';manut.receber(root,i.id,e.filePaths[0]);return'Perfil aplicado. Vale na próxima vez que abrir o jogo.'}));
rota('galeria',async()=>{try{return await central.gallery(config.repo)}catch{return require('./galeria.json')}});
rota('central',async(_,{id,action})=>{
  const inst=list().find(i=>i.id===id);
  if(!inst||!/^[a-zA-Z0-9_-]{1,80}$/.test(id))return 'Selecione uma instância';
  const root=path.join(app.getPath('userData'),'game'),dir=path.join(root,'instances',id);
  try{
    if(action==='stats')return central.stats(dir);
    if(action==='ram')return 'RAM sugerida · '+central.ram(dir,maxRam)+' GB';
    if(action==='scan')return await central.scan(dir,inst.version);
    if(action==='crash'){const log=manut.registro(dir);return log?core98.causa(log)+'\n\n'+log:'Ainda não há registro.'}
    if(action==='folder'){const f=path.join(root,'automaticos',id);fs.mkdirSync(f,{recursive:true});return await shell.openPath(f)}
    if(action==='disable')return copia(id,async(i,root)=>central.disableDuplicates(path.join(root,'instances',id)));
    return 'Ação inválida';
  }catch(e){return 'Erro · '+e.message}
});
rota('log',(_,id)=>idir(id)?manut.registro(idir(id)):'');
rota('perfil',()=>perfil.ler(pf()));
rota('cfg',(_,{k,v})=>{if(k=='java')return ajustes.ler(af());const c=ajustes.mudar(af(),k,v);discord.ligar(c.discord);return c});
rota('cfgPadrao',()=>{const c=ajustes.restaurar(af());discord.ligar(c.discord);return c});
const alvo=i=>({id:i.id,version:i.version});
rota('diag',(_,id)=>copia(id,(i,root)=>diag.diagnosticar(__dirname,root,alvo(i),pct=>emit({verificando:pct}))));
rota('fix',(_,id)=>copia(id,(i,root)=>diag.reparar(__dirname,root,alvo(i),pct=>emit({verificando:pct}))));
rota('verify',(_,id)=>copia(id,async(i,root)=>{
  const r=await verificar(root,i.version,pct=>emit({verificando:pct}));
  return r.defeito?`${r.defeito} com defeito apagado(s). Serão baixados de novo ao jogar.`:`Tudo certo: ${r.conferidos} arquivos conferidos.`}));
rota('novidades',()=>({versao:app.getVersion(),texto:fs.readFileSync(path.join(__dirname,'NOVIDADES.md'),'utf8')}));
rota('atualizacao',async()=>{try{return await atualizar()}catch(e){return{error:'Não consegui procurar: '+e.message}}});
let atualizando=false;
rota('baixar',async()=>{
  if(!nova)return null;
  // a versão portátil e o npm start não se instalam sozinhos: abre a página
  if(!nova.instalador||!app.isPackaged||process.env.PORTABLE_EXECUTABLE_DIR){await shell.openExternal(nova.url);return null}
  if(game||copiando)return{error:'Feche o jogo antes de atualizar'};
  if(atualizando)return null;
  atualizando=true;
  try{
    const exe=await require('./delta').baixar(nova.instalador,app.getPath('temp'),atualizacao.baixar);
    if(game||copiando)return{error:'Feche o jogo antes de atualizar'};
    require('child_process').spawn(exe,['--updated','/S','--force-run'],{detached:true,stdio:'ignore'}).unref();
    app.quit();return null;
  }catch(e){return{error:'Não consegui atualizar: '+e.message}}
  finally{atualizando=false}
});
// o caminho do Java só entra pela janela de escolher arquivo, nunca pela tela
rota('javaEscolher',async()=>{
  const e=await dialog.showOpenDialog(win,{title:dialogName('Escolha o javaw.exe','Select javaw.exe'),properties:['openFile'],filters:process.platform=='win32'?[{name:'Java',extensions:['exe']}]:[]});
  if(e.canceled)return{cfg:ajustes.ler(af())};
  const f=e.filePaths[0],v=/^javaw?(\.exe)?$/i.test(path.basename(f))?ajustes.versaoJava(f):0;
  return v>=17?{cfg:ajustes.mudar(af(),'java',f),msg:'Java '+v+' escolhido'}:{cfg:ajustes.ler(af()),msg:v?'Esse Java é o '+v+'. Precisa ser 17 ou mais novo.':'Esse arquivo não é um Java'}});
rota('javaAuto',()=>ajustes.mudar(af(),'java',''));
rota('pasta',async()=>{const d=path.join(app.getPath('userData'),'game');fs.mkdirSync(d,{recursive:true});return shell.openPath(d)});
rota('discord',()=>shell.openExternal('https://discord.gg/gKCuTuwNNN'));
app.whenReady().then(()=>{discord.estado('No launcher');discord.ligar(ajustes.ler(af()).discord);win=new BrowserWindow({width:1280,height:760,minWidth:900,minHeight:600,autoHideMenuBar:true,backgroundColor:'#050606',icon:__dirname+'/src/img/icone.ico',webPreferences:{preload:__dirname+'/preload.js'}});win.loadFile('src/index.html')});
app.on('window-all-closed',()=>app.quit());
const studio=require('./studio'),{pathToFileURL}=require('node:url');
const wallTypes=['png','jpg','jpeg','webp','gif','mp4','webm'];
const validWall=file=>typeof file==='string'&&wallTypes.includes(path.extname(file).slice(1).toLowerCase())&&fs.statSync(file).isFile();
const wallFile=()=>path.join(app.getPath('userData'),'wallpaper.json');
const plus=require('./toolsPlus');
rota('studio',async(_,{action,id,month,name})=>{
 if(action==='wall'||action==='choose'||action==='clear'){
  if(action==='choose'){
   const r=await dialog.showOpenDialog(win,{properties:['openFile'],filters:[{name:'Wallpaper',extensions:wallTypes}]});
   if(r.canceled)return null;
   if(!validWall(r.filePaths[0]))throw new Error('Invalid wallpaper');
   prep.atomic(wallFile(),JSON.stringify(r.filePaths[0]));
  }
  if(action==='clear')prep.atomic(wallFile(),'""');
  try{
   const file=JSON.parse(fs.readFileSync(wallFile(),'utf8'));
   if(validWall(file))return pathToFileURL(file).href;
  }catch{}
  return '';
 }
 if(action==='stats'&&/^\d{4}-\d{2}$/.test(month))return list().map(i=>({name:i.name,version:i.version,id:i.id,...studio.stats(idir(i.id),month)}));
 const d=idir(id);if(!d)return null;
 if(action==='bench')return plus.benchmarks(d);
 if(action==='crashInfo')return plus.crashes(d);
 if(action==='packs')return plus.packs(d);
 if(['on','off','up','down','packZip','photo'].includes(action))return copia(id,async()=>{
   if(action==='packZip'||action==='photo'){
     const photo=action==='photo';
     const r=await dialog.showOpenDialog(win,{properties:['openFile'],filters:[{name:photo?'PNG / JPEG':'ZIP',extensions:photo?['png','jpeg','jpg']:['zip']}]});
     if(r.canceled)return '';
     const f=r.filePaths[0];
     if(!photo)plus.install(d,f);
     else {
       if(fs.statSync(f).size>24000000)return '24 MB';
       const img=require('electron').nativeImage.createFromPath(f);
       if(img.isEmpty())return 'PNG / JPEG';
       const {width,height}=img.getSize();
       const small=Math.max(width,height)>2048?img.resize(width>height?{width:2048}:{height:2048}):img;
       const dest=plus.safe(d,'config','peaceful','inventory.png');
       if(fs.existsSync(dest))fs.copyFileSync(dest,plus.safe(d,'config','peaceful','inventory.previous.png'));
       prep.atomic(dest,small.toPNG());
     }
   }else plus.change(d,name,action);
   return 'OK'
 });
 if(action==='media')return studio.media(d);
 if(action==='clips'){const folder=path.join(d,'clips');fs.mkdirSync(folder,{recursive:true});return shell.openPath(folder)}
 if(action==='push'||action==='pull')return copia(id,async(i,root)=>{
   const r=await dialog.showOpenDialog(win,{title:'Peaceful • OneDrive / Dropbox / Drive',properties:['openDirectory']});
   if(r.canceled)return '';
   const f=path.join(r.filePaths[0],'Peaceful-'+i.version+'.json');
   if(action==='push'){
     if(fs.existsSync(f)){const a=await dialog.showMessageBox(win,{message:path.basename(f),buttons:['Cancel','Replace'],cancelId:0,defaultId:0});if(a.response!==1)return ''}
     manut.exportar(root,id,f)
   }else manut.receber(root,id,f);
   return 'OK • '+path.basename(f)
 });
});

const share=require('./shareProfile')
let pendingProfile
rota('shareProfile',async(_,req)=>{
 if(game||copiando)return {error:'busy'}
 copiando=true
 try{
  const dir=path.join(app.getPath('userData'),'game','instances')
  const filters=[{name:'Peaceful Profile',extensions:['txt']}]
  if(req.op==='clear'){pendingProfile=null;return {}}
  if(req.op==='new'||req.op==='read'||req.op==='file'){
   pendingProfile=null
   let code=req.code
   if(req.op==='new'){
    const i=list().find(i=>i.id===req.id)
    if(!i)throw Error('invalid')
    code=await share.create(path.join(dir,i.id),i,req.offline!==false)
   }
   if(req.op==='file'){
    const d=await dialog.showOpenDialog(win,{filters,properties:['openFile']})
    if(d.canceled)return {cancel:true}
    if(fs.statSync(d.filePaths[0]).size>=130*1024*1024)throw Error('large')
    code=await fs.promises.readFile(d.filePaths[0],'utf8')
   }
   const p=share.decode(code),key=require('crypto').randomUUID()
   pendingProfile={key,code,output:req.op==='new'}
   return {key,prefix:code.slice(0,47),name:p.name,version:p.version,ram:Math.min(maxRam,Math.max(2,Math.round(p.ram))),len:code.length,
    files:p.files.map(([k,n])=>share.dirs[k]+'/'+n),embedded:p.files.filter(a=>a[0]!==3&&a.length===5).length}
  }
  const entry=pendingProfile
  if(!entry||entry.key!==req.key)throw Error('invalid')
  if(req.op==='install'&&!entry.output){
   const selectedId=await share.install(dir,share.decode(entry.code),maxRam,i=>write([...list(),i]))
   pendingProfile=null
   return {state:state(),selectedId}
  }
  if(req.op==='copy'&&entry.output){
   require('electron').clipboard.writeText(entry.code)
   return {ok:true}
  }
  if(req.op==='save'&&entry.output){
   const d=await dialog.showSaveDialog(win,{filters,defaultPath:'Peaceful-Profile.txt'})
   if(d.canceled)return {cancel:true}
   await fs.promises.writeFile(d.filePath,entry.code)
   return {ok:true}
  }
  return {error:'invalid'}
 }catch(e){return {error:['network','large','invalid'].includes(e.message)?e.message:req.op==='install'?'network':'invalid'}}
 finally{copiando=false}
})
