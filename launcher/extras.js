'use strict';
const fs=require('node:fs/promises'),path=require('node:path');
const limit=128*1024**2;
function exitState(job,code,error,log){
 if(!error)return 'ok';
 const text=error+'\n'+log;
 if(/EXCEPTION_ACCESS_VIOLATION|fatal error has been detected|Problematic frame:|Minecraft Crash Report|Crash report saved|Crash report has been saved|OutOfMemoryError|Uncaught exception in thread|Exception in thread "main"|Incompatible mods found|Game crashed!|Encountered an unexpected exception|Failed to start the minecraft server|\/FATAL\]|0xc0000005|-1073741819/i.test(text))return 'crash';
 if(!job.running)return 'crash';
 if(/\[(?:Render thread|Client thread)\/INFO\][^\n]*\bStopping!?\s*$/mi.test(text)||/^(?:0|130|143|-1073741510|3221225786)$/.test(String(code)))return 'ok';
 if(!job.ready&&!/Sound engine started|Reloading ResourceManager|Joined the game/i.test(text))return 'crash';
 // Saída não confirmada. Não descarte o registro nem classifique um aviso como crash.
 return 'unknown';
}
function metadata(data){
 const Zip=require('adm-zip'),entry=new Zip(data).getEntry('fabric.mod.json');
 if(!entry||entry.header.size>1024*1024)throw Error('Não encontrei fabric.mod.json. Escolha um mod Fabric.');
 const m=JSON.parse(entry.getData().toString('utf8').replace(/^\uFEFF/,''));
 if(!/^[a-z][a-z0-9_-]{1,63}$/.test(m.id)||m.environment==='server'||m.id==='peaceful')throw Error('Este JAR não é um mod de cliente Fabric externo válido.');
 return m;
}
async function add(dir,name,data,version){
 if(!/^[^<>:"/\\|?*\x00-\x1f]+\.jar$/i.test(name)||/^(peaceful|(?:con|prn|aux|nul|com\d|lpt\d)\.)/i.test(name)||data.length>limit)throw Error('Arquivo inválido ou acima de 128 MiB.');
 const m=metadata(data),rules=[m.depends?.minecraft].flat().filter(Boolean);
 if(rules.length){
  let semver;try{semver=require('semver')}catch{}
  if(semver&&semver.valid(version)&&rules.every(r=>typeof r==='string'&&semver.validRange(r))&&!rules.some(r=>semver.satisfies(version,r)))throw Error('Minecraft incompatível. Requer '+rules.join(' ou '));
 }
 const folder=path.join(dir,'mods');await fs.mkdir(folder,{recursive:true});
 for(const f of await fs.readdir(folder)){
  if(!/\.jar(?:\.disabled)?$/i.test(f))continue;
  if(f.replace(/\.disabled$/i,'').toLowerCase()===name.toLowerCase())throw Error('Já existe '+f);
  let other;try{other=metadata(path.join(folder,f))}catch{}
  if(other?.id===m.id)throw Error('Mod já presente em '+f);
 }
 const to=path.join(folder,name),h=await fs.open(to,'wx');
 try{await h.writeFile(data)}catch(e){await h.close();await fs.unlink(to);throw e}finally{await h.close()}
 return name;
}
async function local(dir,file,version){
 const st=await fs.lstat(file);
 if(!st.isFile()||st.size>limit)throw Error('Escolha um JAR de até 128 MiB.');
 return add(dir,path.basename(file),await fs.readFile(file),version);
}
module.exports={exitState,local};
