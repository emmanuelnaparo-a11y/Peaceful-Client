// Lista, liga/desliga e remove os .jar de uma instância
const fs=require('fs'),path=require('path');
const RE=/\.jar(\.disabled)?$/i;
const list=dir=>{try{return fs.readdirSync(path.join(dir,'mods')).filter(f=>RE.test(f)&&f!='peaceful.jar').sort().map(file=>({file,name:file.replace(RE,''),on:!file.endsWith('.disabled')}))}catch{return[]}};
function change(dir,file,action){
  if(!list(dir).some(m=>m.file===file))return list(dir); // só aceita nomes que existem na pasta
  const p=path.join(dir,'mods',file);
  if(action=='remove')fs.rmSync(p);
  else if(action=='toggle'){const to=p.endsWith('.disabled')?p.slice(0,-9):p+'.disabled';if(!fs.existsSync(to))fs.renameSync(p,to)}
  return list(dir);
}
module.exports={list,change};
