const assert=require('node:assert/strict'),fs=require('fs'),path=require('path'),os=require('os')
const {create,decode,install}=require('./shareProfile')
const root=fs.mkdtempSync(path.join(os.tmpdir(),'pf-test-')),src=path.join(root,'original')
const put=(n,b)=>{const f=path.join(src,n);fs.mkdirSync(path.dirname(f),{recursive:true});fs.writeFileSync(f,b)}
const inst={name:'PvP Azul',version:'1.19.2',ram:12,token:'SECRET'}
const jar=Buffer.from('PK-test')
async function test(){
 put('mods/luz.jar.disabled',jar);put('mods/peaceful.jar','secret');put('resourcepacks/pack.zip','PK-pack')
 put('shaderpacks/Sun.zip','PK-shader');put('config/peaceful.txt','CPS true');put('config/peaceful-online.txt','secret')
 put('options.txt','secret');put('saves/private/level.dat','secret')
 let code=await create(src,inst)
 assert.throws(()=>decode(code+'a'))
 const p=decode(code)
 assert(p.files.every(row=>row.length===5));assert.equal(p.files.length,4);assert(!JSON.stringify(p).includes('SECRET'))
 const id=await install(root,p,6,x=>assert.equal(x.ram,6))
 assert.deepEqual(fs.readFileSync(path.join(root,id,'mods/luz.jar.disabled')),jar)
 assert(!fs.existsSync(path.join(root,id,'config/peaceful-online.txt')))
 const initial=fs.readdirSync(root)
 await assert.rejects(install(root,p,6,()=>{throw Error('db')}))
 assert.deepEqual(initial,fs.readdirSync(root))
 let broken=false
 global.fetch=async(url,opt)=>{
  if(url.endsWith('/version_files')){
   const h=JSON.parse(opt.body).hashes[0]
   return {ok:true,json:async()=>({[h]:{project_id:'Luz',files:[{url:'https://cdn.modrinth.com/data/z',hashes:{sha512:h}}]}})}
  }
  return {ok:true,body:[broken?Buffer.from('PK-evil'):jar]}
 }
 const compact=decode(await create(src,inst,false))
 assert.equal(compact.files[0].length,4)
 broken=true
 await assert.rejects(install(root,compact,8,()=>assert.fail()))
 assert.deepEqual(initial,fs.readdirSync(root))
 broken=false
 const copy=await install(root,compact,8,()=>{})
 assert.deepEqual(fs.readFileSync(path.join(root,copy,'mods/luz.jar.disabled')),jar)
 for(const v of require('./versions.json'))assert.equal(decode(await create(src,{...inst,version:v},true)).version,v)
 console.log('OK 22 versions, offline, compact, disabled, packs, config, hash, rollback')
}
test().finally(()=>fs.rmSync(root,{recursive:true,force:true})).catch(e=>{console.error(e);process.exitCode=1})
