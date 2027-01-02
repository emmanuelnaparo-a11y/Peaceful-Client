const words106=(pt,en,es)=>({pt,en,es})[S.cfg?.idioma]||pt;
const profileLabels106=window.profileLabels;
window.profileLabels=()=>{
 profileLabels106();
 $('#shareCode').textContent=words106('Compartilhar perfil','Share profile','Compartir perfil');
 for(const id of ['editJar','modsJar'])$('#'+id).textContent=words106('Adicionar .jar','Add .jar','Añadir .jar');
};
window.profileLabels();
$('#shareCode').onclick=()=>profileCode106(editing.id);
async function local106(id){
 if(!id)return toast('Selecione uma instância');
 const r=await api.externalMods({action:'local',id});
 if(r?.error){window.alert(r.error);return}
 if(r?.ok&&openMods===id)await showMods();
}
$('#editJar').onclick=()=>local106(editing.id);
$('#modsJar').onclick=()=>local106(openMods);
