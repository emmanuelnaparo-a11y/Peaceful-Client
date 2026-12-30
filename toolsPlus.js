const fs=require('node:fs'),path=require('node:path'),Zip=require('adm-zip'),{atomic}=require('./preparar')
function safe(root,...parts){
 let p=root
 for(const key of parts){
  if(!key||key==='.'||key==='..'||/[\\/:*\x00-\x1f]/.test(key))throw Error('Invalid path')
  p=path.join(p,key)
  try{if(fs.lstatSync(p).isSymbolicLink())throw Error('Linked file')}catch(e){if(e.code!=='ENOENT')throw e}
 }
 return p
}
function tail(file,n=512*1024){
 const h=fs.openSync(file,'r')
 try{
  let size=fs.fstatSync(h).size,b=Buffer.alloc(Math.min(n,size))
  fs.readSync(h,b,0,b.length,size-b.length);return b.toString()
 }finally{fs.closeSync(h)}
}
function readPack(p,folder){
 const archive=folder?null:new Zip(p)
 function read(key,max){
  if(folder){let f=safe(p,key);return fs.existsSync(f)&&fs.statSync(f).size<=max?fs.readFileSync(f):null}
  const e=archive.getEntry(key)
  if(!e||e.header.size>max||e.header.compressedSize>max)return null
  if(e.header.method===0)return e.getCompressedData().subarray(0,max)
  if(e.header.method===8)return require('node:zlib').inflateRawSync(e.getCompressedData(),{maxOutputLength:max})
  return null
 }
 let m=JSON.parse(read('pack.mcmeta',256*1024)?.toString().replace(/^\uFEFF/,'')||'{}').pack
 if(!m||(!Number.isFinite(m.pack_format)&&m.min_format==null))throw Error('pack.mcmeta')
 let img=read('pack.png',512*1024)
 const icon=img&&img.length>24&&img.readUInt32BE(0)===0x89504e47&&img.readUInt32BE(16)<=2048&&img.readUInt32BE(20)<=2048?'data:image/png;base64,'+img.toString('base64'):''
 return {icon,format:String(m.pack_format??m.min_format).slice(0,15),desc:String(m.description?.text??(typeof m.description==='string'?m.description:'')).replace(/§./g,'').slice(0,140)}
}
function options(dir){
 const f=safe(dir,'options.txt'),text=fs.existsSync(f)?fs.readFileSync(f,'utf8'):''
 const line=text.match(/^resourcePacks:([^\r\n]*)/m)
 const active=JSON.parse(line?line[1]:'["vanilla"]')
 if(!Array.isArray(active)||active.some(n=>typeof n!=='string'))throw Error('options.txt')
 return {f,text,active}
}
function packs(dir){
 const folder=safe(dir,'resourcepacks'),{active}=options(dir)
 fs.mkdirSync(folder,{recursive:true})
 const list=[]
 for(const e of fs.readdirSync(folder,{withFileTypes:true})){
  if(!e.isDirectory()&&(!e.isFile()||!e.name.toLowerCase().endsWith('.zip')))continue
  const name=e.name,rank=active.indexOf('file/'+name)
  try{list.push({name,rank,...readPack(safe(folder,name),e.isDirectory())})}
  catch{list.push({name,rank,broken:true})}
 }
 return list.sort((a,b)=>b.rank-a.rank||a.name.localeCompare(b.name))
}
function install(dir,input){
 const folder=safe(dir,'resourcepacks'),name=path.basename(input)
 if(!/\.zip$/i.test(name)||fs.statSync(input).size>512*1024*1024)throw Error('ZIP ≤ 512 MB')
 fs.mkdirSync(folder,{recursive:true})
 readPack(input,false)
 fs.copyFileSync(input,safe(folder,name),fs.constants.COPYFILE_EXCL)
}
function change(dir,name,action){
 const {f,text,active}=options(dir)
 const item=packs(dir).find(x=>x.name===name)
 if(!item||item.broken&&action!=='off')throw Error('pack.mcmeta')
 const id='file/'+name,i=active.indexOf(id)
 if(action==='on'&&i<0)active.push(id)
 else if(action==='off'&&i>=0)active.splice(i,1)
 else if((action==='up'||action==='down')&&i>=0){
  const step=action==='up'?1:-1
  let j=i+step
  while(active[j]!=null&&!active[j].startsWith('file/'))j+=step
  if(active[j]==null)return
  ;[active[i],active[j]]=[active[j],active[i]]
 }else return
 const line='resourcePacks:'+JSON.stringify(active)
 if(text&&!fs.existsSync(safe(dir,'options.before-peaceful.txt')))fs.copyFileSync(f,safe(dir,'options.before-peaceful.txt'),fs.constants.COPYFILE_EXCL)
 atomic(f,/^resourcePacks:/m.test(text)?text.replace(/^resourcePacks:[^\r\n]*/m,()=>line):text+(text&&!text.endsWith('\n')?'\n':'')+line+'\n')
}
function benchmarks(dir){
 try{return tail(safe(dir,'config','peaceful-bench.tsv'),65536).split(/\r?\n/).filter(l=>/^\d{13}\t\d+\t\d+\t\d+\t\d+x\d+$/.test(l)).slice(-30).reverse().map(l=>l.split('\t'))}catch{return []}
}
function diagnose(text){
 const rules=[
 [/OutOfMemoryError|Java heap space|GC overhead limit/i,'Memória insuficiente','Revise a RAM da instância e reduza as texturas.'],
 [/UnsupportedClassVersionError|compiled by a more recent version|requires (?:a )?java/i,'Java incompatível','Selecione Java automático e verifique a versão do jogo.'],
 [/Incompatible mod set|incompatible mods|requires .* (?:which is missing|not installed)|ModResolutionException/i,'Mods incompatíveis','Confira dependências, Fabric API e versões dos mods.'],
 [/DuplicateMods|duplicate mod|duplicate versions/i,'Mods duplicados','Abra o diagnóstico e confira os arquivos repetidos.'],
 [/MixinApplyError|Mixin transformation|InvalidInjectionException|MixinTransformerError/i,'Falha de mixin','Confira o mod indicado e teste uma versão compatível.'],
 [/GLFW error|OpenGL error|WGL:|Pixel format not accelerated/i,'Erro gráfico','Atualize o driver de vídeo e teste sem shaders.'],
 [/NoSuchMethodError|NoClassDefFoundError|ClassNotFoundException/i,'Dependência incompatível','Confira dependências, Fabric API e versões dos mods.'],
 [/ZipException|invalid LOC header|Invalid or corrupt jarfile/i,'Arquivo corrompido','Verifique os arquivos e reinstale o pacote afetado.']]
 for(const [re,title,tip] of rules){
  const evidence=text.split(/\r?\n/).find(l=>re.test(l))
  if(evidence)return {title,tip,evidence:evidence.replace(/(?:accessToken|token|session|authorization)[=: ]+\S+/gi,'***').slice(0,230)}
 }
 return {title:'Causa não identificada',tip:'Abra o diagnóstico para conferir os arquivos.',evidence:''}
}
function crashes(dir){
 const folder=safe(dir,'crash-reports'),list=[]
 if(fs.existsSync(folder))for(const f of fs.readdirSync(folder,{withFileTypes:true}))if(f.isFile()&&/^crash-.*\.txt$/i.test(f.name))list.push(safe(folder,f.name))
 const log=safe(dir,'logs','latest.log')
 if(fs.existsSync(log))list.push(log)
 return list.map(f=>({f,time:fs.statSync(f).mtimeMs})).sort((a,b)=>b.time-a.time).slice(0,5).map(({f,time})=>({name:path.basename(f),time,...diagnose(tail(f,2*1024*1024))}))
}
module.exports={safe,packs,install,change,benchmarks,diagnose,crashes}
