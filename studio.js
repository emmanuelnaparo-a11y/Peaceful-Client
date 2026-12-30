const fs=require('node:fs'),path=require('node:path'),{pathToFileURL}=require('node:url')
function stats(dir,month){
 const f=path.join(dir,'config','peaceful-stats.tsv')
 let lines=[]
 try{const h=fs.openSync(f,'r');try{const size=fs.fstatSync(h).size,n=Math.min(size,4*1024*1024),b=Buffer.alloc(n);fs.readSync(h,b,0,n,size-n);lines=b.toString().split(/\r?\n/)}finally{fs.closeSync(h)}}catch{}
 const result={ms:0,kills:0,deaths:0,best:0,fps:0,ram:0,days:new Set(),samples:[],crashes:0}
 for(const line of lines){
  const [day,...values]=line.split('\t')
  if(!/^\d{4}-\d\d-\d\d$/.test(day)||values.length!==6||!values.every(x=>/^\d{1,10}$/.test(x)))continue
  const [ms,k,d,s,f,r]=values.map(Number)
  if(!day.startsWith(month))continue
  result.ms+=ms;result.kills+=k;result.deaths+=d;result.best=Math.max(result.best,s);result.fps+=f*ms;result.ram=Math.max(result.ram,r)
  result.days.add(day);result.samples.push([f,r])
 }
 try{result.crashes=fs.readdirSync(path.join(dir,'crash-reports')).filter(n=>n.startsWith('crash-'+month)&&n.endsWith('.txt')).length}catch{}
 result.fps=Math.round(result.fps/Math.max(1,result.ms));result.days=result.days.size;result.samples=result.samples.slice(-48)
 return result
}
function media(dir){
 let out=[]
 for(const sub of ['screenshots','clips','replays']){
  const folder=path.join(dir,sub)
  try{
   if(fs.lstatSync(folder).isSymbolicLink())continue
   for(const f of fs.readdirSync(folder,{withFileTypes:true})){
    if(!f.isFile()||!/[.](png|jpg|jpeg|webm|mp4)$/i.test(f.name))continue
    const file=path.join(folder,f.name)
    out.push({name:f.name,url:pathToFileURL(file).href,time:fs.statSync(file).mtimeMs,video:/[.](webm|mp4)$/i.test(f.name)})
   }
  }catch{}
 }
 return out.sort((a,b)=>b.time-a.time).slice(0,100)
}
module.exports={stats,media}
