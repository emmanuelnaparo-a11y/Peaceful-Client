// Lista, liga/desliga e remove os .jar de uma instância
const fs=require('fs'),path=require('path');
const RE=/\.jar(\.disabled)?$/i;
// lê o ícone declarado no fabric.mod.json, direto do .jar (que é um zip)
function icone(jar){
  try{
    const b=fs.readFileSync(jar);let e=b.length-22;while(e>=0&&b.readUInt32LE(e)!==0x06054b50)e--;
    if(e<0)return;
    const itens={};let p=b.readUInt32LE(e+16);
    for(let i=b.readUInt16LE(e+10);i>0;i--){
      const n=b.readUInt16LE(p+28);
      itens[b.toString('utf8',p+46,p+46+n)]={metodo:b.readUInt16LE(p+10),tam:b.readUInt32LE(p+20),pos:b.readUInt32LE(p+42)};
      p+=46+n+b.readUInt16LE(p+30)+b.readUInt16LE(p+32);
    }
    const abrir=nome=>{const x=itens[nome];if(!x||x.tam>2e6)return;const ini=x.pos+30+b.readUInt16LE(x.pos+26)+b.readUInt16LE(x.pos+28),d=b.subarray(ini,ini+x.tam);return x.metodo?require('zlib').inflateRawSync(d,{maxOutputLength:4e6}):d};
    let ic=JSON.parse(String(abrir('fabric.mod.json')).replace(/[\x00-\x1f]/g,' ')).icon;
    if(ic&&typeof ic=='object')ic=Object.values(ic).pop();
    const png=abrir(String(ic).replace(/^\//,''));
    if(png)return'data:image/png;base64,'+png.toString('base64');
  }catch{}
}
const list=dir=>{try{return fs.readdirSync(path.join(dir,'mods')).filter(f=>RE.test(f)&&f!='peaceful.jar').sort().map(file=>{const m={file,name:file.replace(RE,''),on:!file.endsWith('.disabled')},i=icone(path.join(dir,'mods',file));if(i)m.icon=i;return m})}catch{return[]}};
function change(dir,file,action){
  if(!list(dir).some(m=>m.file===file))return list(dir); // só aceita nomes que existem na pasta
  const p=path.join(dir,'mods',file);
  if(action=='remove')fs.rmSync(p);
  else if(action=='toggle'){const to=p.endsWith('.disabled')?p.slice(0,-9):p+'.disabled';if(!fs.existsSync(to))fs.renameSync(p,to)}
  return list(dir);
}
module.exports={list,change};
