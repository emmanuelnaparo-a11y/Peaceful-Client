'use strict';
const fs=require('fs'),path=require('path'),{atomic}=require('./preparar');
function amd(log){
  return /Problematic frame:\s*(?:#\s*)?C\s+\[atio6axx\.dll(?:\+|\])/i.test(log);
}
function ixeris(dir){
  const mods=path.join(dir,'mods');
  return fs.existsSync(mods)?fs.readdirSync(mods,{withFileTypes:true}).filter(e=>e.isFile()&&/^ixeris(?:[-_.+].*)?\.jar$/i.test(e.name)).map(e=>e.name):[];
}
function aplicar(dir){
  const files=ixeris(dir),mods=path.join(dir,'mods');
  const changes=[];
  for(const [name,re,value] of [
    ['options.txt',/^fullscreen:true(?=\r?$)/mi,'fullscreen:false'],
    ['config/iris.properties',/^enableShaders\s*=\s*true(?=\r?$)/mi,'enableShaders=false']
  ]){
    const file=path.join(dir,name);
    if(!fs.existsSync(file))continue;
    const old=fs.readFileSync(file,'utf8'),next=old.replace(re,value);
    if(old!==next)changes.push({file,old,next});
  }
  const undo=[];
  try{
    for(const {file,old,next} of changes){
      const backup=file+'.antes-peaceful';
      if(!fs.existsSync(backup))fs.copyFileSync(file,backup,fs.constants.COPYFILE_EXCL);
      atomic(file,next);undo.push(()=>atomic(file,old));
    }
    for(const name of files){
      const from=path.join(mods,name),to=from+'.disabled';
      if(fs.existsSync(to))throw Error('Já existe uma cópia desativada de '+name);
      fs.renameSync(from,to);undo.push(()=>fs.renameSync(to,from));
    }
  }catch(e){for(const f of undo.reverse())f();throw e}
  return files;
}
module.exports={amd,ixeris,aplicar};
