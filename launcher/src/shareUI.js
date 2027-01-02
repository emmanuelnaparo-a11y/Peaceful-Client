(()=>{
const holder=document.getElementById('profileDialog');
holder.outerHTML=`<dialog id="shortProfile" style="width:min(420px,95vw)"><h2 id="shortTitle"></h2><p id="shortInfo" style="line-height:1.55;font-size:13px"></p><input id="shortField" style="width:100%;text-align:center;font:22px monospace;letter-spacing:4px;user-select:text" autocomplete="off" spellcheck="false" placeholder="abcdefghij"><div class="acts"><button class="btn" id="shortSend"></button><button class="btn" id="shortClose">Fechar</button></div></dialog>`;
const button=document.createElement('button');
button.id='shortExport';button.className='btn';
document.getElementById('fmods').before(button);
window.profileLabels=()=>{
 const lang=S.cfg?.idioma||'pt';
 button.textContent=({en:'Share profile',es:'Compartir perfil'})[lang]||'Compartilhar perfil';
 document.getElementById('importCode').textContent=({en:'Import code',es:'Importar código'})[lang]||'Importar código';
};
window.profileLabels();
window.profileCode106=profileCode;
function profileCode(id){
 const dlg=$('#shortProfile'),field=$('#shortField'),send=$('#shortSend'),info=$('#shortInfo'),close=$('#shortClose');
 const lang=(pt,en,es)=>({en,es,pt})[S.cfg?.idioma]||pt;
 $('#shortTitle').textContent=id?lang('Compartilhar perfil','Share profile','Compartir perfil'):lang('Importar perfil','Import profile','Importar perfil');
 field.value='';field.readOnly=!!id;field.hidden=!!id;send.disabled=false;
 info.textContent=id?lang('Envia mods ativos, pacotes ZIP, shaders e ajustes Peaceful para o servidor. Quem tiver o código pode baixar por 7 dias. Até 80 MiB. Compartilhe apenas arquivos autorizados.','Uploads enabled mods, ZIP packs, shaders and Peaceful settings. Anyone with the code can download for 7 days. Up to 80 MiB. Only share authorized files.','Sube mods activos, paquetes ZIP, shaders y ajustes. Quien tenga el código puede descargar por 7 días. Hasta 80 MiB. Comparte solo archivos autorizados.'):lang('Cole as 10 letras para conferir os arquivos.','Paste the 10 letters to review the files.','Pega las 10 letras para revisar los archivos.');
 const action=id?lang('Gerar e copiar','Generate & copy','Generar y copiar'):lang('Conferir','Review','Revisar');
 send.textContent=action;close.onclick=()=>dlg.close();dlg.oncancel=e=>{if(send.disabled)e.preventDefault()};
 field.onkeydown=e=>{if(e.key==='Enter')send.click()};
 send.onclick=async()=>{
  if(field.readOnly&&field.value){field.select();try{await navigator.clipboard.writeText(field.value)}catch{}return}
  send.disabled=close.disabled=true;
  info.textContent=id?lang('Enviando…','Uploading…','Enviando…'):lang('Baixando…','Downloading…','Descargando…');
  try{
   const r=await api.shareProfile(id?{id}:{code:field.value});
   if(!r||r.cancelled){dlg.close();return}
   if(r.error){info.textContent=r.error;return}
   if(id){
    field.hidden=false;field.value=r.code;field.select();
    info.textContent=r.copied?lang('Copiado. Válido por 7 dias.','Copied. Valid for 7 days.','Copiado. Válido por 7 días.'):lang('Use Ctrl+C para copiar.','Use Ctrl+C to copy.','Usa Ctrl+C para copiar.');
    send.textContent=lang('Copiar','Copy','Copiar');return
   }
   dlg.close();if(!busy){sel=r.selectedId;try{localStorage.sel=sel}catch{}}
   $('#find').value='';render(r);toast(lang('Perfil importado','Profile imported','Perfil importado'));
  }catch(e){info.textContent=e.message}finally{send.disabled=close.disabled=false}
 };
 dlg.showModal();if(!id)field.focus();
}
$('#shortExport').onclick=()=>profileCode(openMods);
$('#importCode').onclick=()=>profileCode();

})();
