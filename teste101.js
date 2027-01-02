'use strict';
const assert=require('node:assert/strict'),fs=require('node:fs'),os=require('node:os'),path=require('node:path'),vm=require('node:vm');
const {studio}=require('./studio'),prefs=require('./ajustes');
const read=p=>fs.readFileSync(p,'utf8');
async function test(root){
 const models=read('src/atelier.js'),assets='mod/src/main/resources/assets/peaceful/';
 const mesh=JSON.parse(read(assets+'atelier.json'));
 assert.equal(vm.runInNewContext(models+'JSON.stringify(MESH)'),JSON.stringify(mesh));
 assert.equal(Object.keys(mesh).length,8);
 for(const rows of Object.values(mesh)){assert.equal(rows.length,10);assert.equal(new Set(rows.map(x=>JSON.stringify(x))).size,10)}
 for(const [cat,styles] of Object.entries(mesh))for(const rows of styles){
  if(cat==='cape'){
   assert.equal(rows.length,8);assert.equal(new Set(rows.map(x=>JSON.stringify(x))).size,8);
   assert(rows.every(frame=>frame.length===160 && frame.every(v=>Number.isInteger(v)&&v>=0&&v<=0xffffff)));
  }else{
   assert(rows.length>0 && rows.length<=1024);
   for(const face of rows){
    assert.equal(face.length,13);
    assert(Number.isInteger(face[0])&&face[0]>=0&&face[0]<=0xffffff);
    assert(face.slice(1).every(x=>Number.isFinite(x)&&Math.abs(x)<3));
   }
  }
 }
 new vm.Script([models,read('src/studio.js'),read('src/i18n.js'),read('src/index.html').split('<script>')[1].split('</script>')[0]].join('\n'));
 const id='a',list=[{id,name:'X',version:'1.19.2'}],dir=path.join(root,'instances',id),file=path.join(root,'prefs.json');
 let playing=false;
 const src=path.join(root,'test.webm');fs.writeFileSync(src,'stub');
 const ctx={root,list,busy:()=>playing,dialog:{showOpenDialog:async()=>({filePaths:[src]})}};
 const call=(kind,action,name)=>studio(ctx,{id,kind,action,name});
 assert.equal((await call('wallpaper','import'))[0].name,'test.webm');
 const wall={name:'test.webm',speed:125,blur:2,light:65};
 prefs.mudar(file,'wall',wall);prefs.mudar(file,'wall',{...wall,speed:3000});assert.deepEqual(prefs.ler(file).wall,wall);
 for(const kind of ['shader','resourcepack']){
  await call(kind);const p=path.join(dir,kind==='shader'?'shaderpacks':'resourcepacks','X.zip');fs.writeFileSync(p,'A');
  assert.equal((await call(kind,'toggle','X.zip'))[0].name,'X.zip.disabled');
  fs.writeFileSync(p,'B');await assert.rejects(call(kind,'toggle','X.zip.disabled'));fs.unlinkSync(p);
  await call(kind,'toggle','X.zip.disabled');assert.equal(read(p),'A');
  await assert.rejects(call(kind,'toggle','../X.zip'));
 }
 await assert.rejects(studio(ctx,{id:'../x',kind:'screens'}));
 const frames=Array.from({length:8},(_,i)=>'data:image/png;base64,'+fs.readFileSync(assets+'textures/capes/s0_'+i+'.png').toString('base64'));
 await assert.rejects(call('cape','save',frames.slice(1)));await call('cape','save',frames);
 for(let i=0;i<8;i++)assert.equal(fs.readFileSync(path.join(dir,'config/peaceful-capas/studio/frame'+i+'.png')).toString('base64'),frames[i].slice(22));
 playing=true;await assert.rejects(call('cape','save',frames));await assert.rejects(call('benchmark','arm'));playing=false;
 await call('benchmark','arm');assert.equal(read(path.join(dir,'config/peaceful-bench.request')),'1');
 fs.writeFileSync(path.join(dir,'config/peaceful-bench.tsv'),'invalid\n1700000000000\t215\t17\n');
 const rows=await call('benchmark','history');assert.equal(rows.length,1);assert.equal(rows[0].fps,215);
 console.log('OK 101: modelos, interface, pacotes, wallpaper, capa e histórico de medição');
}
const root=fs.mkdtempSync(path.join(os.tmpdir(),'peaceful101-'));
test(root).catch(e=>{console.error(e);process.exitCode=1}).finally(()=>fs.rmSync(root,{recursive:true,force:true}));
