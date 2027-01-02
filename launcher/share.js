'use strict';
const fs=require('node:fs/promises'),path=require('node:path'),crypto=require('node:crypto');
const MAX=80*1024**2,HEADER=256*1024;
const digest=data=>crypto.createHash('sha256').update(data).digest('hex');
const allow=(p)=>typeof p==='string'&&p.length<220&&!/[\u0000-\u001f<>:"\\|?*\u202a-\u202e]/.test(p)&&
 !/\/(?:aux|prn|con|nul|com\d|lpt\d)\./i.test(p)&&
 (/^mods\/(?!peaceful\.jar$)[^/]+\.jar$/i.test(p)||/^(resourcepacks|shaderpacks)\/[^/]+\.zip$/i.test(p)||/^config\/peaceful(-guarda)?\.txt$/.test(p));
async function bundle(dir,inst){
 const meta={v:2,name:inst.name,version:inst.version,ram:inst.ram,files:[]},parts=[];
 let total=4;
 for(const sub of ['mods','resourcepacks','shaderpacks','config']){
  const folder=path.join(dir,sub);
  const st=await fs.lstat(folder).catch(e=>{if(e.code!=='ENOENT')throw e});
  if(!st?.isDirectory())continue;
  for(const entry of await fs.readdir(folder,{withFileTypes:true})){
   const rel=sub+'/'+entry.name;
   if(!entry.isFile()||!allow(rel))continue;
   const file=path.join(dir,rel),before=await fs.lstat(file);
   if(!before.isFile()||!before.size)throw Error('Arquivo indisponível. Tente de novo. '+rel);
   if(total+before.size>MAX||parts.length>=1000)throw Error('Limite de 80 MiB ou 1000 arquivos por código.');
   const data=await fs.readFile(file),after=await fs.lstat(file);
   if(before.mtimeMs!==after.mtimeMs||before.size!==data.length||after.size!==data.length||before.ino!==after.ino)throw Error('O jogo alterou um arquivo. Gere o código novamente.');
   meta.files.push({path:rel,size:data.length,hash:digest(data)});parts.push(data);total+=data.length;
  }
 }
 if(!parts.length)throw Error('Não há mods ou pacotes para enviar.');
 const header=Buffer.from(JSON.stringify(meta)),len=Buffer.alloc(4);
 if(header.length>HEADER||total+header.length>MAX)throw Error('O perfil excede o limite de 80 MiB.');
 len.writeUInt32LE(header.length);return Buffer.concat([len,header,...parts]);
}
function unpack(data,versions){
 const invalid=()=>{throw Error('Pacote incompleto ou inválido.')};
 if(data.length<5||data.length>MAX)invalid();
 const n=data.readUInt32LE();if(n>HEADER||n+4>data.length)invalid();
 const m=JSON.parse(data.subarray(4,n+4).toString());
 if(m.v!==2||!versions.includes(m.version)||typeof m.name!=='string'||!Array.isArray(m.files)||!m.files.length||m.files.length>1000)invalid();
 let offset=n+4;const seen=new Set();
 const files=m.files.map(({path:p,size,hash})=>{
  if(!allow(p)||seen.has(p.toLowerCase())||!Number.isSafeInteger(size)||size<1||offset+size>data.length)invalid();
  seen.add(p.toLowerCase());const bytes=data.subarray(offset,offset+=size);
  if(digest(bytes)!==hash)invalid();
  return {path:p,bytes};
 });
 if(offset!==data.length)invalid();
 return {name:m.name.replace(/[\u0000-\u001f\u202a-\u202e]/g,'').trim().slice(0,32)||'Profile',ram:Math.floor(Number(m.ram)||4),version:m.version,files};
}
async function install(dir,pack){
 await fs.mkdir(dir);
 for(const f of pack.files){
  const dest=path.join(dir,f.path);
  await fs.mkdir(path.dirname(dest),{recursive:true});await fs.writeFile(dest,f.bytes,{flag:'wx'});
 }
}
const inactive='O servidor ainda não oferece códigos curtos. Publique o online 13d.105 com R2.';
async function request(url,options={}){
 const r=await fetch(url,{...options,redirect:'error',signal:AbortSignal.timeout(180000)});
 if(!r.ok)throw Error(({401:'Verifique a sessão Microsoft e tente novamente.',413:'Limite de 80 MiB.',429:'Limite de envios atingido. Tente amanhã.',404:'Código inválido ou expirado.',503:inactive})[r.status]||'Falha no serviço de perfis ('+r.status+').');
 return r;
}
async function server(){
 const url=require('./config.json').onlineUrl;
 if(!/^https:\/\/[a-z0-9.-]+$/i.test(url))throw Error(inactive);
 const r=await fetch(url+'/profiles/check',{redirect:'error',signal:AbortSignal.timeout(15000)}).catch(()=>null);
 if(!r)throw Error('Servidor de perfis indisponível. Confira sua conexão e tente novamente.');
 if(!r.ok||!(await r.json().catch(()=>null))?.p2)throw Error(inactive);
 return url;
}
async function upload(dir,inst,user){
 const url=await server(),body=await bundle(dir,inst);
 const {serverId}=await (await request(url+'/auth')).json();
 if(!/^[0-9a-f]{40}$/.test(serverId))throw Error(inactive);
 await request('https://sessionserver.mojang.com/session/minecraft/join',{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify({accessToken:user.access_token,selectedProfile:user.uuid.replaceAll('-',''),serverId})});
 const r=await request(url+'/profiles',{method:'POST',headers:{'x-player':user.name,'x-nonce':serverId},body});
 const {code}=await r.json();if(!/^[a-z]{10}$/.test(code||''))throw Error(inactive);
 return code;
}
async function download(input,versions){
 const code=String(input).trim().toLowerCase();
 if(!/^[a-z]{10}$/.test(code))throw Error('Digite as 10 letras do código.');
 const r=await request(await server()+'/profiles/'+code),parts=[];let total=0;
 for await(const bytes of r.body){total+=bytes.length;if(total>MAX)throw Error('Pacote muito grande.');parts.push(bytes)}
 return {...unpack(Buffer.concat(parts),versions),player:r.headers.get('x-player')};
}
module.exports={upload,download,install,bundle,unpack};
