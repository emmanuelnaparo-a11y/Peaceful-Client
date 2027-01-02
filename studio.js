'use strict';
const fs=require('fs'),fsp=fs.promises,path=require('path'),{pathToFileURL}=require('url');
const sections={
 screens:['screenshots',/\.(png|jpe?g|webp)$/i],
 replay:['replay_recordings',/\.(mcpr|mp4|webm)$/i],
 videos:['videos',/\.(mp4|webm)$/i],
 shader:['shaderpacks',/\.zip(\.disabled)?$/i],
 resourcepack:['resourcepacks',/\.zip(\.disabled)?$/i],
 wallpaper:['wallpapers',/\.(gif|mp4|webm|png|jpe?g|webp)$/i]
};
async function folder(root,name){
 const p=path.join(root,name);
 await fsp.mkdir(p,{recursive:true});
 if((await fsp.lstat(p)).isSymbolicLink())throw Error('Pasta vinculada');
 return p;
}
async function gallery(root,kind){
 const [name,ext]=sections[kind],dir=await folder(root,name);
 const rows=(await fsp.readdir(dir,{withFileTypes:true})).filter(e=>e.isFile()&&ext.test(e.name));
 return rows.map(e=>({name:e.name,url:pathToFileURL(path.join(dir,e.name)).href})).sort((a,b)=>b.name.localeCompare(a.name));
}
async function studio({root,list,busy,dialog,shell,win},{kind,id,action='list',name}){
 const inst=list.find(i=>i.id===id);
 if(kind==='benchmark'&&action==='history'){
  const data=[];
  for(const i of list){
   if(!/^[\w-]+$/.test(i.id))continue;
   const file=path.join(root,'instances',i.id,'config','peaceful-bench.tsv');
   if(!fs.existsSync(file)||(await fsp.stat(file)).size>1048576)continue;
   for(const row of (await fsp.readFile(file,'utf8')).split(/\r?\n/).slice(-31)){
    if(!/^\d{13}\t\d+\t\d+$/.test(row))continue;
    const [at,fps,peak]=row.split('\t').map(Number);
    data.push({at,fps,peak,name:i.name,version:i.version});
   }
  }
  return data.sort((a,b)=>b.at-a.at);
 }
 if(kind!=='wallpaper'&&(!inst||!/^[\w-]+$/.test(id)))throw Error('Selecione uma instância');
 const base=kind==='wallpaper'?root:path.join(root,'instances',id);
 if(kind==='cape'&&action==='save'){
  if(busy())throw Error('Feche o jogo primeiro');
  if(!Array.isArray(name)||name.length!==8)throw Error('PNG inválido');
  const frames=Array.from(name,v=>{
   if(typeof v!=='string'||v.length>87000||!v.startsWith('data:image/png;base64,'))throw Error('PNG inválido');
   const b=Buffer.from(v.slice(22),'base64');
   if(b.length<33||b.subarray(0,8).toString('hex')!=='89504e470d0a1a0a'||b.readUInt32BE(16)!==64||b.readUInt32BE(20)!==32)throw Error('PNG inválido');
   return b;
  });
  const dir=await folder(await folder(await folder(base,'config'),'peaceful-capas'),'studio');
  const tmp=await fsp.mkdtemp(path.join(dir,'saving-'));
  try{
   for(const [i,b] of frames.entries())await fsp.writeFile(path.join(tmp,i+'.png'),b);
   for(let i=0;i<8;i++)await fsp.rename(path.join(tmp,i+'.png'),path.join(dir,'frame'+i+'.png'));
  }finally{await fsp.rm(tmp,{recursive:true,force:true})}
  return true;
 }
 if(kind==='benchmark'&&action==='arm'){
  if(busy())throw Error('Feche o jogo primeiro');
  const f=path.join(await folder(base,'config'),'peaceful-bench.request');
  await fsp.writeFile(f,'1',{flag:'wx'}).catch(e=>{if(e.code!=='EEXIST')throw e});return true;
 }
 if(!Object.hasOwn(sections,kind))throw Error('Categoria inválida');
 const [group,ext]=sections[kind],dir=await folder(base,group);
 if(action==='folder')return shell.openPath(dir);
 if(action==='import'&&['replay','videos','wallpaper'].includes(kind)){
  const result=await dialog.showOpenDialog(win,{properties:['openFile','multiSelections'],filters:[{name:'Peaceful',extensions:kind==='wallpaper'?['png','jpg','jpeg','gif','webp','webm','mp4']:kind==='videos'?['mp4','webm']:['mcpr','mp4','webm']}]});
  for(const f of result.filePaths||[]){
   if(!ext.test(f)||!(await fsp.lstat(f)).isFile())continue;
   await fsp.copyFile(f,path.join(dir,path.basename(f)),fs.constants.COPYFILE_EXCL);
  }
 }
 if(action==='toggle'&&['shader','resourcepack'].includes(kind)){
  if(!(await gallery(base,kind)).some(r=>r.name===name)||busy())throw Error('Feche o jogo antes de mudar o pacote');
  const f=path.join(dir,name),to=/\.disabled$/i.test(f)?f.slice(0,-9):f+'.disabled';
  if(fs.existsSync(to))throw Error('Já existe uma cópia');
  await fsp.rename(f,to);
 }
 return gallery(base,kind);
}
module.exports={studio,gallery};

