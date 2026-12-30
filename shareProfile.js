'use strict'
const fs=require('node:fs'),path=require('node:path'),crypto=require('node:crypto'),z=require('node:zlib')
const versions=require('./versions.json'),M=1024*1024
const hash=(data,algorithm='sha512')=>crypto.createHash(algorithm).update(data).digest('base64url')
const hex=value=>Buffer.from(value,'base64url').toString('hex')
function check(ok,why='invalid'){if(!ok)throw Error(why)}
const dirs=['mods','resourcepacks','shaderpacks','config']
function valid(k,n){
 if(!Number.isInteger(k)||!dirs[k]||typeof n!=='string'||n.length>180||/^[. ]|[<>:"/\\|?*\x00-\x1f]|^(con|prn|aux|nul|com\d|lpt\d)\./i.test(n))return false
 if(k===3)return ['peaceful.txt','peaceful-guarda.txt'].includes(n)
 return k===0?/\.jar(\.disabled)?$/i.test(n)&&!/^peaceful\.jar/i.test(n):/\.zip(\.disabled)?$/i.test(n)
}
async function lookup(items){
 const result=new Map()
 for(let i=0;i<items.length;i+=80){
  const batch=items.slice(i,i+80)
  const r=await fetch('https://api.modrinth.com/v2/version_files',{method:'POST',headers:{'User-Agent':'PeacefulClient/0.3.104','Content-Type':'application/json'},body:JSON.stringify({algorithm:'sha512',hashes:batch.map(a=>hex(a[2]))}),signal:AbortSignal.timeout(25000)})
  check(r.ok,'network')
  const data=await r.json()
  for(const a of batch){
   const id=hex(a[2]),v=data[id],f=v?.files?.find(f=>f.hashes.sha512===id)
   if(f&&/^https:\/\/cdn\.modrinth\.com\/data\//.test(f.url)&&/^[a-zA-Z0-9]+$/.test(v.project_id))result.set(a[2],{url:f.url,id:v.project_id})
  }
 }
 return result
}
function encode(profile){
 const body=z.deflateRawSync(JSON.stringify(profile),{level:5})
 return 'PF1.'+hash(body,'sha256')+'.'+body.toString('base64url')
}
function decode(code){
 check(typeof code==='string'&&code.length<130*M)
 const parts=code.trim().split('.')
 check(parts.length===3&&parts[0]==='PF1')
 const body=Buffer.from(parts[2],'base64url')
 check(hash(body,'sha256')===parts[1]&&body.toString('base64url')===parts[2])
 const p=JSON.parse(z.inflateRawSync(body,{maxOutputLength:165*M}))
 check(versions.includes(p.version)&&typeof p.name==='string'&&p.name.trim()&&p.name.length<=32&&!/[\x00-\x1f]/.test(p.name)&&Number.isFinite(p.ram))
 check(Array.isArray(p.files)&&p.files.length<=500)
 const seen=new Set()
 let bytes=0
 for(const row of p.files){
  check(Array.isArray(row)&&[4,5].includes(row.length))
  const [k,n,h,size,data]=row
  check(valid(k,n)&&typeof h==='string'&&/^[\w-]{86}$/.test(h)&&Number.isSafeInteger(size)&&size>=0&&size<=(k===3?M:300*M))
  const key=k+n.toLowerCase()
  check(!seen.has(key));seen.add(key)
  bytes+=size;check(bytes<=2*1024*M,'large')
  if(data!==undefined){
   check(typeof data==='string')
   const b=Buffer.from(data,'base64')
   check(b.length===size&&hash(b)===h)
  }else check(k!==3)
 }
 return p
}
async function create(dir,inst,offline=false){
 const files=[];let total=0
 for(const [k,d] of dirs.entries()){
  const root=path.join(dir,d)
  if(!fs.existsSync(root))continue
  check(!fs.lstatSync(root).isSymbolicLink())
  for(const n of fs.readdirSync(root)){
   if(!valid(k,n))continue
   const file=path.join(root,n),stat=fs.lstatSync(file)
   check(stat.isFile()&&!stat.isSymbolicLink())
   total+=stat.size;check(total<=2*1024*M,'large')
   check(stat.size<=(k===3?M:300*M)&&files.length<500,'large')
   const b=await fs.promises.readFile(file)
   files.push([k,n,hash(b),b.length])
  }
 }
 const remote=offline?new Map():await lookup(files.filter(a=>a[0]!==3)).catch(()=>new Map())
 let embedded=0
 for(const a of files)if(!remote.has(a[2])||a[0]===3){
  embedded+=a[3];check(embedded<=115*M,'large')
  const b=await fs.promises.readFile(path.join(dir,dirs[a[0]],a[1]))
  check(hash(b)===a[2]);a.push(b.toString('base64'))
 }
 const code=encode({name:inst.name,version:inst.version,ram:inst.ram,files})
 check(code.length<130*M,'large')
 return code
}
async function download(ref,size){
 const r=await fetch(ref.url,{redirect:'error',signal:AbortSignal.timeout(120000),headers:{'User-Agent':'PeacefulClient/0.3.104'}})
 check(r.ok,'network')
 const chunks=[];let total=0
 for await(const c of r.body){total+=c.length;check(total<=size);chunks.push(c)}
 return Buffer.concat(chunks)
}
async function install(base,p,maxRam,commit){
 const refs=await lookup(p.files.filter(a=>a.length===4))
 const id=crypto.randomUUID().replaceAll('-',''),root=path.join(base,id),record={}
 fs.mkdirSync(base,{recursive:true});fs.mkdirSync(root)
 try{
  for(const [k,n,h,size,data] of p.files){
   const ref=refs.get(h)
   check(data!==undefined||ref,'network')
   const b=data!==undefined?Buffer.from(data,'base64'):await download(ref,size)
   check(b.length===size&&hash(b)===h)
   if(k!==3)check(b[0]===80&&b[1]===75)
   const folder=path.join(root,dirs[k])
   fs.mkdirSync(folder,{recursive:true})
   await fs.promises.writeFile(path.join(folder,n),b,{flag:'wx'})
   if(ref&&data===undefined)record[ref.id]=path.join(dirs[k],n.replace(/\.disabled$/i,''))
  }
  fs.writeFileSync(path.join(root,'peaceful-mods.json'),JSON.stringify(record))
  commit({id,name:p.name.trim(),ram:Math.min(maxRam,Math.max(2,Math.round(p.ram))),version:p.version,foto:''})
  return id
 }catch(e){fs.rmSync(root,{recursive:true,force:true});throw e}
}
module.exports={create,decode,install,dirs}
