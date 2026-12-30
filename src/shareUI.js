;(()=>{
 const dialog=$('#profileDialog'),button=$('#shareCode'),entry=$('#importCode')
 const t=(pt,en,es)=>({pt,es,en}[S.cfg?.idioma||localStorage.getItem('idioma')]||en)
 const errors={
  busy:()=>t('Feche o jogo e aguarde as cópias.','Close the game and wait for copies to finish.','Cierra el juego y espera las copias.'),
  large:()=>t('Perfil muito grande. Limite de 115 MB incorporados e 500 arquivos.','Profile too large. Limit of 115 MB embedded and 500 files.','Perfil demasiado grande. Máximo 115 MB incluidos y 500 archivos.'),
  invalid:()=>t('Código inválido, incompleto ou incompatível.','Invalid, incomplete or incompatible code.','Código inválido, incompleto o incompatible.'),
  network:()=>t('Falha na instalação. Confira a conexão e tente novamente ou peça o arquivo offline.','Installation failed. Check your connection and retry or ask for the offline file.','Error de instalación. Comprueba la conexión o pide el archivo sin conexión.')
 }
 let waiting=false,feedback,actions
 function labels(){
  entry.textContent=t('Importar perfil','Import Profile','Importar perfil')
  button.textContent=t('Copiar código do perfil','Copy Profile Code','Copiar código del perfil')
  $('#pexp').textContent=t('Exportar JSON','Export JSON','Exportar JSON')
  $('#pimp').textContent=t('Importar JSON','Import JSON','Importar JSON')
 }
 window.profileLabels=labels
 labels()
 function page(title,info){
  feedback=el('p','feedback');actions=el('div','actions')
  dialog.replaceChildren(el('h2','',title),el('p','',info),feedback,actions)
  if(!dialog.open)dialog.showModal()
 }
 function action(label,fn){
  const b=el('button','btn',label)
  b.onclick=()=>{if(!waiting)fn()};actions.append(b)
 }
 function closeButton(){action(t('Fechar','Close','Cerrar'),()=>dialog.close())}
 dialog.oncancel=e=>{if(waiting)e.preventDefault()}
 dialog.onclose=()=>{api.shareProfile({op:'clear'});dialog.replaceChildren()}
 async function run(req,done){
  waiting=true
  actions.querySelectorAll('button').forEach(b=>b.disabled=true)
  feedback.textContent=req.op==='install'?t('Instalando arquivos…','Installing files…','Instalando archivos…'):t('Preparando…','Preparing…','Preparando…')
  try{
   const r=await api.shareProfile(req)
   if(!r||r.error)feedback.textContent=(errors[r?.error]||errors.invalid)()
   else if(r.cancel)feedback.textContent=''
   else await done(r)
  }catch{feedback.textContent=errors.invalid()}
  finally{waiting=false;actions.querySelectorAll('button').forEach(b=>b.disabled=false)}
 }
 async function preview(r,output){
  const count=r.files.length+' '+t('arquivos','files','archivos')
  const note=output?t('Envie o código ao seu amigo. Se o chat cortar a mensagem, envie o arquivo TXT.','Send the code to your friend. If chat cuts it short, send the TXT file.','Envía el código a tu amigo. Si se corta, envía el TXT.'):
   t('Cria uma nova instância. Mods executam código. Instale apenas de pessoas de confiança.','Creates a new instance. Mods run code. Install only from people you trust.','Crea una nueva instancia. Los mods ejecutan código. Usa solo fuentes de confianza.')
  page(r.name,'Minecraft '+r.version+'   ·   '+r.ram+' GB   ·   '+count+'\n'+note)
  const list=el('pre','',r.files.join('\n')||'Peaceful')
  if(output){
   list.style.userSelect='none'
   const prefix=el('code','',r.prefix+'…')
   prefix.style.cssText='font-size:11px;overflow-wrap:anywhere;color:#99e8bc;user-select:none'
   feedback.before(prefix,el('p','',t('Arquivos incluídos','Included files','Archivos incluidos')))
  }
  feedback.before(list,el('p','',r.len.toLocaleString()+' '+t('caracteres','characters','caracteres')+'   ·   '+r.embedded+' '+t('mods/pacotes incorporados','embedded mods/packs','mods/paquetes incluidos')))
  if(output){
   const copy=()=>run({op:'copy',key:r.key},()=>feedback.textContent=r.len>2000?
    t('PF1 copiado. Para enviar pelo Discord, salve o TXT.','PF1 copied. To share on Discord, save the TXT.','PF1 copiado. Para Discord, guarda el TXT.'):
    t('Código copiado!','Code copied!','¡Código copiado!'))
   action(t('Copiar código','Copy code','Copiar código'),copy)
   action(t('Salvar TXT','Save TXT','Guardar TXT'),()=>run({op:'save',key:r.key},()=>feedback.textContent=t('Arquivo salvo','File saved','Archivo guardado')))
   await copy()
  }else{
   action(t('Criar instância','Create instance','Crear instancia'),()=>run({op:'install',key:r.key},v=>{
    sel=v.selectedId;try{localStorage.sel=sel}catch{}
    $('#find').value='';render(v.state);dialog.close();go('inst')
    toast(t('Perfil importado','Profile imported','Perfil importado'))
   }))
  }
  closeButton()
 }
 entry.onclick=()=>{
  page(entry.textContent,t('Cole o código PF1 ou abra o TXT enviado pelo seu amigo.','Paste the PF1 code or open the TXT from your friend.','Pega el código PF1 o abre el TXT de tu amigo.'))
  const input=el('textarea');input.spellcheck=false;input.placeholder='PF1.…'
  feedback.before(input);input.focus()
  const read=code=>run({op:'read',code},r=>preview(r,false))
  input.onpaste=e=>{
   if(waiting){e.preventDefault();return}
   const code=e.clipboardData.getData('text/plain').trim()
   if(code.startsWith('PF1.')){
    e.preventDefault()
    input.value=''
    read(code)
   }
  }
  action(t('Conferir','Review','Revisar'),()=>read(input.value.trim()))
  action(t('Abrir TXT','Open TXT','Abrir TXT'),()=>run({op:'file'},r=>preview(r,false)))
  closeButton()
 }
 button.onclick=()=>{
  const id=editing.id;$('#dlg').close()
  page(button.textContent,t('Inclui mods, pacotes ZIP, shaders e ajustes do Peaceful. Não inclui conta, mundos ou fotos. O modo compacto consulta as assinaturas dos arquivos no Modrinth.','Includes mods, ZIP packs, shaders and Peaceful settings. Excludes accounts, worlds and photos. Compact mode checks file hashes with Modrinth.','Incluye mods, paquetes ZIP, shaders y ajustes de Peaceful. Excluye cuenta, mundos y fotos. El modo compacto consulta los hashes en Modrinth.'))
  const send=offline=>run({op:'new',id,offline},r=>preview(r,true))
  action(t('Gerar e copiar • Todos os mods','Generate & copy • All mods','Generar y copiar • Todos los mods'),()=>send(true))
  action(t('Compacto • Modrinth','Compact • Modrinth','Compacto • Modrinth'),()=>send(false))
  closeButton()
 }
})()
