'use strict';
const fs=require('fs'),path=require('path'),os=require('os'),zlib=require('zlib'),core=require('./core98');
const readList=dir=>{try{return fs.readdirSync(path.join(dir,'mods')).filter(n=>/\.jar$/i.test(n))}catch{return[]}};
function ram(dir,max){
 return core.memoria(os.totalmem()/2**30,os.freemem()/2**30,max,readList(dir).length);
}
function stats(dir){
 const file=path.join(dir,'config','peaceful-tempo.tsv');
 if(!fs.existsSync(file))return 'Entre em um mundo para começar. O tempo é salvo a cada minuto e ao sair.';
 if(fs.statSync(file).size>1048576)throw Error('Arquivo de tempo muito grande');
 const rows=fs.readFileSync(file,'utf8').split(/\r?\n/).map(v=>v.split('\t')).filter(r=>r.length===2&&/^\d+$/.test(r[1])).sort((a,b)=>b[1]-a[1]);
 return rows.map(([name,ms])=>name+'   ·   '+core.tempo(Number(ms))+'   ('+Math.floor(ms/1000)+' s)').join('\n')||'Sem partidas registradas.';
}
function satisfies(ver,rule){
 const semver=require('semver');
 if(Array.isArray(rule)){
  const values=rule.map(r=>satisfies(ver,r));return values.includes(true)?true:values.includes(null)?null:false;
 }
 if(rule==='*')return true;
 if(typeof rule!=='string'||rule.length>200||typeof ver!=='string')return null;
 const normalized=semver.valid(ver)||(/^\d+(\.\d+)?$/.test(ver)?semver.coerce(ver)?.version:null);
 return normalized&&semver.validRange(rule)?semver.satisfies(normalized,rule,{includePrerelease:true}):null;
}
async function scan(dir,version){
 const Zip=require('adm-zip'),mods=[{id:'minecraft',version,file:'Minecraft'}],warnings=[];
 for(const file of readList(dir)){
  await new Promise(resolve=>setImmediate(resolve));
  try{
   const f=path.join(dir,'mods',file),st=fs.lstatSync(f);
   if(!st.isFile()||st.size>134217728)throw Error();
   const jar=new Zip(f),entry=jar.getEntry('fabric.mod.json');
   if(!entry){warnings.push(file+' · sem fabric.mod.json');continue}
   if(entry.header.size>524288)throw Error();
   const data=JSON.parse(entry.getData().toString('utf8'));
   if(!data.id)throw Error();mods.push({...data,file});
  }catch{warnings.push(file+' · não analisado')}
 }
 const rows=core.conflitos(mods,satisfies);
 return [...rows,...warnings].join('\n')||'Nenhuma duplicata ou incompatibilidade declarada entre os mods identificados.';
}
function profile(code){
 if(!core.perfil(code))return false;
 try{
  const text=zlib.inflateSync(Buffer.from(code.slice(5),'base64url'),{maxOutputLength:32768}).toString('utf8');
  return text.trim().length>0&&text.trim().split('\n').every(l=>/^(?:@[a-z]+ |[A-Z0-9_]+ (?:true|false) )/.test(l));
 }catch{return false}
}
async function gallery(repo,get=fetch){
 if(!/^[\w.-]+\/[\w.-]+$/.test(repo))throw Error('Repositório indisponível');
 const res=await get('https://raw.githubusercontent.com/'+repo+'/HEAD/galeria.json',{signal:AbortSignal.timeout(10000)});
 if(!res.ok)throw Error('Galeria indisponível');
 const text=await res.text();if(text.length>500000)throw Error('Galeria muito grande');
 return JSON.parse(text).filter(r=>typeof r?.name==='string'&&r.name.length<=48&&profile(r.code)).slice(0,40).map(({name,code})=>({name,code}));
}
module.exports={scan,ram,stats,gallery,profile,satisfies};

async function backup(root,id,signal){
 if(!/^[a-zA-Z0-9_-]{1,80}$/.test(id))throw Error('ID inválido');
 const src=path.join(root,'instances',id),dir=path.join(root,'automaticos',id);
 if(!fs.existsSync(src))return false;
 await fs.promises.mkdir(dir,{recursive:true});
 const old=(await fs.promises.readdir(dir)).filter(n=>/^\d{13}$/.test(n)).sort();
 if(Date.now()-Number(old.at(-1)||0)<86400000)return false;
 const temp=await fs.promises.mkdtemp(path.join(dir,'parcial-'));
 let copied=false;
 try{
  for(const f of ['saves','config','options.txt','servers.dat']){
   const file=path.join(src,f);if(!fs.existsSync(file))continue;
   await fs.promises.cp(file,path.join(temp,f),{recursive:true,filter:async entry=>{
    signal?.throwIfAborted();return !(await fs.promises.lstat(entry)).isSymbolicLink();
   }});
   copied=true;
  }
  signal?.throwIfAborted();
  if(!copied)return false;
  await fs.promises.rename(temp,path.join(dir,String(Date.now())));
  for(const name of old.slice(0,-2))await fs.promises.rm(path.join(dir,name),{recursive:true,force:true});
  return true;
 }finally{if(fs.existsSync(temp))await fs.promises.rm(temp,{recursive:true,force:true})}
}
async function disableDuplicates(dir){
 const crypto=require('crypto'),seen=new Map(),changes=[];
 for(const file of readList(dir).sort((a,b)=>Number(b==='peaceful.jar')-Number(a==='peaceful.jar')||a.localeCompare(b))){
  const f=path.join(dir,'mods',file);
  const st=await fs.promises.lstat(f);if(!st.isFile()||!st.size)continue;
  const hash=crypto.createHash('sha256');
  for await(const chunk of fs.createReadStream(f))hash.update(chunk);
  const key=hash.digest('hex');
  if(!seen.has(key)){seen.set(key,file);continue}
  if(fs.existsSync(f+'.disabled'))continue;
  await fs.promises.rename(f,f+'.disabled');changes.push(file+' → .disabled · '+seen.get(key)+' mantido');
 }
 return changes.join('\n')||'Nenhuma cópia idêntica para desativar.';
}
module.exports.backup=backup;
module.exports.disableDuplicates=disableDuplicates;
