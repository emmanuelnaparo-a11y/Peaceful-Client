const a=require('node:assert/strict'),os=require('os'),fs=require('fs'),path=require('path'),vm=require('vm'),crypto=require('crypto');
const base=path.join(__dirname,'launcher'),m=require(base+'/extras'),Zip=require(require.resolve('adm-zip',{paths:[base]}));
const html=fs.readFileSync(base+'/src/index.html','utf8');
for(const id of ['rst','vlog','ver1','imp','pexp','pimp'])a(!html.includes('id="'+id+'"'));
for(const id of ['modsJar','editJar','shareCode'])a(html.includes('id="'+id+'"'));
for(const [,code] of html.matchAll(/<script>([\s\S]*?)<\/script>/g))new vm.Script(code);
const j={running:true,ready:true},warn='[Render thread/WARN]: Missing metadata in pack\n[Render thread/INFO]: Reloading ResourceManager';
a.equal(m.exitState(j,1,warn,''),'unknown');
a.equal(m.exitState(j,0,null,''),'ok');
a.equal(m.exitState(j,1,warn,'[Render thread/INFO]: Stopping!'),'ok');
a.equal(m.exitState(j,1,warn,'EXCEPTION_ACCESS_VIOLATION\n[Render thread/INFO]: Stopping!'),'crash');
a.equal(m.exitState({},1,'Java não abriu',''),'crash');
const dir=fs.mkdtempSync(path.join(os.tmpdir(),'pf106-')),v='1.21.1';
function jar(id,opts={}){const z=new Zip();z.addFile('fabric.mod.json',Buffer.from(JSON.stringify({schemaVersion:1,id,version:'1.0',...opts})));return z.toBuffer()}
(async()=>{
 try{
  const f=path.join(dir,'test.jar');
  fs.writeFileSync(f,jar('clienttest',{depends:{minecraft:'>=1.21'}}));await m.local(dir,f,v);
  const y=path.join(dir,'other.jar');fs.copyFileSync(f,y);
  await a.rejects(m.local(dir,y,v),/presente/);
  fs.writeFileSync(y,jar('serveronly',{environment:'server'}));await a.rejects(m.local(dir,y,v));
  fs.writeFileSync(y,jar('wrongversion',{depends:{minecraft:'>=1.22'}}));await a.rejects(m.local(dir,y,v),/incompatível/);
  fs.writeFileSync(y,'broken');await a.rejects(m.local(dir,y,v));
  a.deepEqual([...html.matchAll(/data-p="(.*?)"/g)].map(x=>x[1]),['home','inst','explore','cfg']);
  console.log('OK 109: menu, saída e JAR local');
 }finally{fs.rmSync(dir,{recursive:true,force:true})}
})();
