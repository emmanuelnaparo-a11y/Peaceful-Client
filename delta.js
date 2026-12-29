'use strict';
const fs=require('fs'),path=require('path'),crypto=require('crypto');
const {atomic}=require('./preparar');
const hash=b=>crypto.createHash('sha256').update(b).digest('hex');
// Limites definidos pelo conteúdo para ressincronizar depois de inserções.
const gear=Array.from({length:256},(_,i)=>crypto.createHash('sha256').update(String(i)).digest().readUInt32LE());
function index(bytes){
 const parts=[];
 let a=0,h=0;
 for(let i=0;i<bytes.length;i++){
  h=((h<<1)+gear[bytes[i]])>>>0;
  if(i+1===bytes.length||i-a>=1048575||(i-a>=65535&&(h&262143)===0)){
   parts.push([i+1-a,hash(bytes.subarray(a,i+1))]);a=i+1;h=0;
  }
 }
 return {size:bytes.length,sha:hash(bytes),parts};
}
async function reconstruct(old,meta,range){
 if(!Number.isSafeInteger(meta.size)||meta.size<1||meta.size>536870912||!Array.isArray(meta.parts)||meta.parts.length>8192)throw Error('Mapa inválido');
 const known=new Map();let pos=0;
 for(const [size,key]of index(old).parts){known.set(key,old.subarray(pos,pos+size));pos+=size}
 const bytes=Buffer.alloc(meta.size);let a=0,start=-1,calls=0,reused=0;
 async function flush(){
  if(start<0)return;
  if(++calls>48)throw Error('Muitos intervalos');
  const b=await range(start,a-1);if(b.length!==a-start)throw Error('Intervalo incompleto');
  b.copy(bytes,start);start=-1;
 }
 for(const [len,key]of meta.parts){
  if(!Number.isSafeInteger(len)||len<=0||len>1048576||a+len>bytes.length)throw Error('Tamanho inválido');
  const b=known.get(key);
  if(b&&b.length===len){await flush();b.copy(bytes,a);reused+=len}
  else if(start<0)start=a;
  a+=len;
 }
 if(a!==bytes.length||!reused)throw Error('Sem base compatível');
 await flush();
 if(hash(bytes)!==meta.sha)throw Error('Conteúdo divergente');
 return bytes;
}
async function baixar(inst,dir,full,get=fetch){
 const base=path.join(dir,'peaceful-base.bin'),dest=path.join(dir,inst.nome);
 const headers={'user-agent':'peaceful-client','accept-encoding':'identity'};
 if(inst.mapa&&/^sha256:[0-9a-f]{64}$/.test(inst.digest)&&fs.existsSync(base)){
  try{
   const r=await get(inst.url+'.delta.json',{headers,signal:AbortSignal.timeout(15000)});
   if(!r.ok||Number(r.headers.get('content-length'))>2000000)throw Error('Mapa ausente');
   const meta=await r.json();
   if(meta.size!==inst.tamanho||'sha256:'+meta.sha!==inst.digest)throw Error('Digest diferente');
   const bytes=await reconstruct(fs.readFileSync(base),meta,async(a,b)=>{
    const part=await get(inst.url,{headers:{...headers,Range:'bytes='+a+'-'+b},signal:AbortSignal.timeout(45000)});
    if(part.status!==206||part.headers.get('content-range')!=='bytes '+a+'-'+b+'/'+meta.size)throw Error('Range indisponível');
    return Buffer.from(await part.arrayBuffer());
   });
   atomic(dest,bytes);atomic(base,bytes);return dest;
  }catch{ /* GitHub sem Range ou sem mapa utilizável: baixar instalador completo. */ }
 }
 const result=await full(inst,dir,get);
 try{atomic(base,fs.readFileSync(result))}catch{}
 return result;
}
if(require.main===module){
 const file=process.argv[2];fs.writeFileSync(file+'.delta.json',JSON.stringify(index(fs.readFileSync(file))));
}
module.exports={index,reconstruct,baixar};
