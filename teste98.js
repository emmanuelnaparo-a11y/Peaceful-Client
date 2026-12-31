'use strict';
const fs=require('fs'),path=require('path'),os=require('os'),assert=require('node:assert/strict');
const core=require('./core98'),app=require('./central'),delta=require('./delta'),Zip=require('adm-zip');
async function test(root){
 const prefs=require('./ajustes'),settings=path.join(root,'gpu-settings.json');
 assert.equal(prefs.ler(settings).gpuTarget,0);
 assert.equal(prefs.ler(settings).fpsCap,0);
 for(const [k,lo,hi] of [['gpuTarget',20,95],['fpsCap',30,240]]){
  for(const n of [lo,hi])assert.equal(prefs.mudar(settings,k,n)[k],n);
  for(const bad of [lo-1,hi+1,lo+0.5,'60',null])assert.equal(prefs.mudar(settings,k,bad)[k],hi);
  assert.equal(prefs.ler(settings)[k],hi);
  assert.equal(prefs.mudar(settings,k,0)[k],0);
 }
 const dir=path.join(root,'instances','teste'),mods=path.join(dir,'mods');
 for(const f of ['mods','saves/mundo','config'])fs.mkdirSync(path.join(dir,f),{recursive:true});
 fs.writeFileSync(path.join(dir,'saves/mundo/level.dat'),'world');
 fs.writeFileSync(path.join(dir,'config/peaceful-tempo.tsv'),'local\t7200000\n');
 assert.match(app.stats(dir),/2h 00min/);
 const dest=path.join(root,'automaticos','teste');
 for(let i=0;i<3;i++)fs.mkdirSync(path.join(dest,String(1100000000000+i)),{recursive:true});
 assert.equal(await app.backup(root,'teste'),true);
 assert.equal(await app.backup(root,'teste'),false);
 const copies=fs.readdirSync(dest).sort();
 assert.equal(copies.length,3);assert.equal(fs.readFileSync(path.join(dest,copies.at(-1),'saves/mundo/level.dat'),'utf8'),'world');
 await assert.rejects(()=>app.backup(root,'../'));
 assert.equal(core.memoria(16,10,8),4);
 assert.match(core.causa('UnsupportedClassVersionError'),/Java/);
 assert.equal(app.profile('PAZ1-???'),false);
 for(const row of require('./galeria.json'))assert.ok(app.profile(row.code));
 const zip=new Zip();zip.addFile('fabric.mod.json',Buffer.from(JSON.stringify({id:'teste',version:'1.0.0',depends:{minecraft:'>=1.21'}})));
 zip.writeZip(path.join(mods,'a.jar'));fs.copyFileSync(path.join(mods,'a.jar'),path.join(mods,'peaceful.jar'));
 const report=await app.scan(dir,'1.19.2');assert.match(report,/duplicado/);assert.match(report,/requer minecraft/);
 await app.disableDuplicates(dir);assert.ok(fs.existsSync(path.join(mods,'a.jar.disabled')));assert.ok(fs.existsSync(path.join(mods,'peaceful.jar')));
 const old=require('crypto').randomBytes(4*1024*1024),now=Buffer.from(old);now[1700000]^=1;
 const map=delta.index(now);let n=0;
 assert.deepEqual(await delta.reconstruct(old,map,async(a,b)=>{n+=b-a+1;return now.subarray(a,b+1)}),now);
 assert.ok(n>0&&n<now.length);
 await assert.rejects(()=>delta.reconstruct(old,map,async(a,b)=>old.subarray(a,b+1)),/divergente/);
 fs.writeFileSync(path.join(root,'peaceful-base.bin'),old);
 const result=await delta.baixar({nome:'a.exe',url:'https://example.org/a.exe',mapa:true,digest:'sha256:'+map.sha,tamanho:now.length},root,async()=>{const p=path.join(root,'full');fs.writeFileSync(p,now);return p},async()=>({ok:false}));
 assert.equal(path.basename(result),'full');
 console.log('OK: backups, tempo, RAM, falhas, galeria, conflitos, duplicatas e delta.');
}
const root=fs.mkdtempSync(path.join(os.tmpdir(),'paz-test-'));
test(root).catch(e=>{console.error(e);process.exitCode=1}).finally(()=>fs.rmSync(root,{recursive:true,force:true}));
