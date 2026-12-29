// Nome e skin guardados no PC, para a entrada não esperar a internet.
const fs=require('fs');
const ler=f=>{try{return JSON.parse(fs.readFileSync(f))}catch{return null}};
const apagar=f=>fs.rmSync(f,{force:true});
async function salvar(f,{uuid,name},get=fetch){
  const antes=ler(f);let skin=antes?.uuid==uuid?antes.skin:'';
  try{
    const p=await(await get('https://sessionserver.mojang.com/session/minecraft/profile/'+uuid,{signal:AbortSignal.timeout(8000)})).json();
    const t=JSON.parse(Buffer.from(p.properties.find(x=>x.name=='textures').value,'base64'));
    const u=new URL(t.textures.SKIN.url);if(u.hostname!='textures.minecraft.net')throw 0;u.protocol='https:';
    const r=await get(u,{signal:AbortSignal.timeout(8000)}),b=Buffer.from(await r.arrayBuffer());
    if(r.ok&&b.length<200000)skin='data:image/png;base64,'+b.toString('base64');
  }catch{}  // sem rede ou sem skin própria: fica a última guardada
  fs.writeFileSync(f,JSON.stringify({uuid,name,skin}));
}
module.exports={ler,apagar,salvar};
