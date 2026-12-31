let wallRequest=0
function wallStyle(){
 const bg=$('#bg')
 bg.style.setProperty('--wall-light',localStorage.wallLight||'55%')
 bg.style.setProperty('--wall-fit',localStorage.wallFit==='contain'?'contain':'cover')
}
async function wallpaper(action){
 const ticket=++wallRequest,bg=$('#bg')
 try{
  const url=await api.studio({action})
  if(ticket!==wallRequest||url===null)return
  if(!url){bg.replaceChildren();return}
  const video=/[.](mp4|webm)$/i.test(url),media=el(video?'video':'img','personalWall')
  if(video){media.muted=true;media.loop=true;media.playsInline=true}
  media.onerror=()=>{if(ticket===wallRequest){bg.replaceChildren();toast('Fundo indisponível')}}
  media[video?'onloadeddata':'onload']=()=>{
   if(ticket!==wallRequest)return
   wallStyle();bg.replaceChildren(media)
   if(video)syncWallpaper()
  }
  media.src=url
 }catch{toast('Fundo indisponível')}
}
function syncWallpaper(){
 const video=document.querySelector('#bg video')
 if(video){
  if(document.hidden||!document.hasFocus())video.pause()
  else video.play().catch(()=>{})
 }
}
document.addEventListener('visibilitychange',syncWallpaper)
window.addEventListener('focus',syncWallpaper)
window.addEventListener('blur',syncWallpaper)
function wallControls(){
 const row=linha('Enquadramento','', ['cover','contain'].map((fit,i)=>[i?'Ajustar':'Preencher',(localStorage.wallFit||'cover')===fit,()=>{
  localStorage.wallFit=fit;wallStyle();telaCfg()
 }]))
 const brightness=linha('Brilho do fundo','',[]),slider=el('input'),label=el('output')
 slider.type='range';slider.min=20;slider.max=100;slider.value=parseInt(localStorage.wallLight||'55',10)
 label.textContent=slider.value+'%'
 slider.oninput=()=>{localStorage.wallLight=label.textContent=slider.value+'%';wallStyle()}
 brightness.lastChild.append(slider,label)
 return [row,brightness]
}
function studioButton(text,fn){const b=el('button','btn',text);b.onclick=fn;return b}
function studioPanel(title){const box=mostrar98(title);box.classList.add('studio');return box}
async function wrapped(charts){
 const body=studioPanel(charts?'Performance Center':'Peaceful Wrapped'),date=new Date()
 const month=el('input'),content=el('div');month.type='month';month.value=date.getFullYear()+'-'+String(date.getMonth()+1).padStart(2,'0')
 content.style.cssText='position:relative;display:grid;gap:12px;inset:auto;opacity:1;transform:none;height:auto;width:auto;pointer-events:auto'
 body.append(month,content)
 month.onchange=async()=>{
  const key=month.value;if(!key)return
  const rows=await api.studio({action:'stats',month:key})
  if(month.value!==key)return
  content.replaceChildren()
  for(const r of rows){
   const tile=el('div','statCard');tile.append(el('b','',r.name+'   ·   '+r.version))
   const grid=el('div','metrics')
   const items=charts?[[r.fps,'FPS'],[r.ram+' MB','Pico de RAM'],[r.crashes,'Falhas']]:[[Math.floor(r.ms/3600000)+'h '+Math.floor(r.ms/60000)%60+'m','Tempo'],[r.days,'Dias ativos'],[r.kills,'Abates estimados'],[r.deaths,'Mortes'],[r.best,'Streak'],[(r.kills/Math.max(1,r.deaths)).toFixed(2),'K/D']]
   for(const [v,k] of items){const cell=el('div');cell.append(el('strong','',String(v)),el('small','',k));grid.append(cell)}
   tile.append(grid)
   if(!r.samples.length)tile.append(el('small','','Sem dados'))
   else if(charts)for(const [n,label] of ['FPS','RAM'].entries()){
    const bars=el('div','perfBars'),max=Math.max(1,...r.samples.map(a=>a[n]))
    for(const a of r.samples){const line=el('i');line.style.height=Math.max(2,a[n]/max*100)+'%';line.title=a[n]+' '+label;bars.append(line)}
    tile.append(el('small','',label),bars)
   }
   content.append(tile)
  }
  if(!rows.length)content.append(el('small','','Sem instância'))
 };await month.onchange()
}
async function galleryClips(){
 const id=sel;if(!id)return toast('Selecione uma instância')
 const b=studioPanel('Replay Gallery'),grid=el('div','clipGrid')
 b.append(studioButton('Pasta de clipes',()=>api.studio({id,action:'clips'})),el('small','','Screenshots · MP4 · WebM'),grid)
 const clips=await api.studio({action:'media',id})
 for(const file of clips){
  const card=el('div'),m=el(file.video?'video':'img');if(file.video){m.controls=true;m.preload='none'}else{m.loading='lazy';m.onclick=()=>card.classList.toggle('wide')}
  m.src=file.url;card.append(m,el('small','',file.name));grid.append(card)
 }
 if(!clips.length)grid.append(el('small','','Sem dados'))
}
function updates(){
 const b=studioPanel('Update Center')
 for(const [icon,title,desc] of [['target','PvP','Rival Counter · Combat Recap · Hit Marker · Revenge'],['themes','HUD Studio','Midnight · Glass · Sakura · Samurai · Minimal'],['capestudio','Visual','Custom Elytra · Aura · Custom Weather · Sword Trails']]){
  const tile=el('div','statCard'),img=el('img');img.src='img/studio-'+icon+'.png';img.width=44;img.style.float='right';tile.append(img,el('b','',title),el('p','',desc));b.append(tile)
 }
 if(S.temRepo)b.append(studioButton('Procurar atualização',async()=>{const r=await api.atualizacao();if(!r?.nova)return toast(r?.error||'Nenhuma atualização');avisar(r);$('#painel98').close()}))
}
async function cloud(action){
 if(!sel)return toast('Selecione uma instância')
 const r=await api.studio({id:sel,action});if(r)toast(r)
}
function studioRows(){
 return [
 linha('Resource Pack Manager','ZIP · PNG · JPEG',[['Pacotes',false,()=>plusPanel('packs')],['Foto do inventário',false,()=>plusPanel('photo')]]),
 linha('FPS Benchmark','Crash Assistant',[['Resultados',false,()=>plusPanel('bench')],['Crash Assistant',false,()=>plusPanel('crashInfo')]]),
 linha('Peaceful Wrapped','Estatísticas mensais',[['Abrir',false,()=>wrapped(false)],['Performance Center',false,()=>wrapped(true)]]),
 linha('Replay Gallery','Screenshots · MP4 · WebM',[['Abrir',false,galleryClips]]),
 linha('Wallpaper Engine','PNG · JPG · WebP · GIF · MP4 · WebM',[['Escolher arquivo',false,()=>wallpaper('choose')],['Original',false,()=>wallpaper('clear')]]),
 ...wallControls(),
 linha('Cloud Sync','Perfil via pasta sincronizada',[['Exportar',false,()=>cloud('push')],['Importar',false,()=>cloud('pull')]]),
 linha('Smart Repair','Diagnóstico da instância',[['Analisar',false,()=>{const i=S.instances.find(a=>a.id===sel);if(!i)return toast('Selecione uma instância');editar(i);$('#ver1').click()}]]),
 linha('Update Center','Peaceful · '+S.versao,[['Abrir',false,updates]])]
}
function editServerCard(ip,servers){
 const body=studioPanel('Cartão do servidor'),field=el('input'),palette=el('div','esc')
 const key='peace.server.'+ip,style=serverStyle(ip)
 field.maxLength=36;field.placeholder=ip;field.value=style.name||''
 for(const color of ['#eeeeee','#b1d6ff','#c8f7d2','#f4b4d5','#f4c484','#beafff']){
  const b=studioButton('●',()=>{style.color=color;for(const s of palette.children)s.style.borderColor=s===b?color:'transparent'})
  b.style.color=color;b.style.fontSize='20px';b.style.borderColor=color===style.color?color:'transparent';palette.append(b)
 }
 const finish=()=>{$('#painel98').close();drawServers(servers)}
 body.append(el('small','',ip),field,palette,studioButton('Salvar',()=>{style.name=field.value.trim();localStorage.setItem(key,JSON.stringify(style));finish()}),studioButton('Restaurar',()=>{localStorage.removeItem(key);finish()}))
}
function serverStyle(ip){
 try{const x=JSON.parse(localStorage.getItem('peace.server.'+ip));if(typeof x?.name==='string')return x}catch{}
 return {name:'',color:'#eeeeee'}
}

async function plusPanel(action){
 const id=sel,instance=S.instances.find(i=>i.id===id)
 if(!instance)return toast('Selecione uma instância')
 const title={packs:'Resource Pack Manager',photo:'Custom Inventory',bench:'FPS Benchmark',crashInfo:'Crash Assistant'}[action]
 const body=studioPanel(title),content=el('div','plusList')
 body.append(el('b','',instance.name+' · '+instance.version))
 const request=async(op,name)=>api.studio({id,action:op,name})
 async function change(op,name){
  if(body.classList.contains('pending'))return
  body.classList.add('pending')
  try{
   const result=await request(op,name)
   if(result)toast(result)
   if(result==='OK'&&action==='packs')await load()
  }catch{toast('Não foi possível alterar os arquivos')}
  finally{body.classList.remove('pending')}
 }
 if(action==='photo'){
  body.append(el('small','','A foto será centralizada e recortada automaticamente. Ative Custom Inventory no jogo.'),studioButton('Escolher foto',()=>change('photo')))
  return
 }
 if(action==='packs')body.append(el('small','','O primeiro pacote ativo tem prioridade. Feche o jogo para alterar.'),studioButton('Instalar ZIP',()=>change('packZip')))
 if(action==='bench')body.append(el('small','','No jogo, clique com o botão direito em FPS Benchmark e inicie o teste. Compare com a mesma resolução e duração.'))
 if(action==='crashInfo')body.append(el('small','','Análise local dos relatórios recentes. As causas são estimativas.'),studioButton('Diagnóstico',()=>{$('#painel98').close();editar(instance);$('#ver1').click()}))
 body.append(content)
 async function load(){
  const rows=await request(action)
  content.replaceChildren()
  if(!rows?.length)return content.append(el('small','','Sem dados'))
  const max=action==='bench'?Math.max(1,...rows.map(r=>+r[1])):1
  for(const [i,r] of rows.entries()){
   const card=el('div','statCard')
   if(action==='packs'){
    if(r.icon){const img=el('img');img.src=r.icon;img.alt='';card.append(img)}
    card.append(el('b','',r.name),el('small','',r.broken?'Pacote inválido':'Format '+r.format+' · '+r.desc))
    const b=el('div','packButtons')
    if(r.rank>=0){
     b.append(studioButton('Desativar',()=>change('off',r.name)))
     if(i>0)b.append(studioButton('↑',()=>change('up',r.name)))
     if(rows[i+1]?.rank>=0)b.append(studioButton('↓',()=>change('down',r.name)))
    }else if(!r.broken)b.append(studioButton('Ativar',()=>change('on',r.name)))
    card.append(b)
   }else if(action==='bench'){
    const [time,avg,low,duration,res]=r
    card.append(el('b','',avg+' FPS  ·  1% low '+low),el('small','',new Date(+time).toLocaleString()+' · '+duration+'s · '+res))
    for(const n of [avg,low]){const bar=el('div','benchBar');bar.style.width=Math.min(100,100*n/max)+'%';card.append(bar)}
   }else{
    card.append(el('b','',r.title),el('small','',r.name+' · '+new Date(r.time).toLocaleString()),el('p','',r.tip))
    if(r.evidence)card.append(el('code','',r.evidence))
   }
   content.append(card)
  }
 }
 try{await load()}catch{toast('Não foi possível ler os arquivos')}
}
