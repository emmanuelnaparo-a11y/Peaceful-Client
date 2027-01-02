const fs=require('fs'),path=require('path'),os=require('os'),assert=require('node:assert/strict'),Zip=require('adm-zip');
const gpu=require('./grafico'),mr=require('./mrpack'),core=require('./core98');
async function run(){
 const root=fs.mkdtempSync(path.join(os.tmpdir(),'teste-pf-')),p=f=>path.join(root,f),read=f=>fs.readFileSync(p(f),'utf8');
 try{
  const log='[Ixeris Event Polling Thread/INFO]: Using GlfwEventHandler\n# EXCEPTION_ACCESS_VIOLATION (0xc0000005)\r\n# Problematic frame:\r\n# C  [atio6axx.dll+0x1759f0]';
  assert.match(core.causa(log),/AMD/);
  assert(!gpu.amd(log.replace('atio6axx','other')));
  assert(!gpu.amd('Ixeris atio6axx.dll'));
  const zip=new Zip(),put=(n,v)=>zip.addFile(n,Buffer.from(v));
  const jar=Buffer.from('test'),sha512=require('crypto').createHash('sha512').update(jar).digest('hex');
  put('modrinth.index.json',JSON.stringify({formatVersion:1,game:'minecraft',dependencies:{minecraft:'1.21.1','fabric-loader':'0.16.10'},files:[{path:'mods/ixeris-1.0.jar',downloads:['https://cdn.modrinth.com/test'],hashes:{sha512}}]}));
  put('overrides/options.txt','fullscreen:true\r\nfoo:true');
  put('overrides/config/iris.properties','enableShaders=false');
  put('client-overrides/config/iris.properties','enableShaders=true\r\nother=true');
  zip.writeZip(p('test.mrpack'));
  const pack=mr.ler(p('test.mrpack'),require('./versions.json'));
  await mr.instalar(pack,root,()=>{},async()=>new Response(jar));
  assert.throws(()=>mr.seguro(root,'../x'));
  assert.equal(read('config/iris.properties'),'enableShaders=true\r\nother=true');
  const name='mods/ixeris-1.0.jar';
  fs.writeFileSync(p(name+'.disabled'),'older');
  assert.throws(()=>gpu.aplicar(root));
  assert.equal(read('options.txt'),'fullscreen:true\r\nfoo:true');
  assert.equal(read(name+'.disabled'),'older');
  fs.unlinkSync(p(name+'.disabled'));
  assert.deepEqual(gpu.aplicar(root),['ixeris-1.0.jar']);
  assert.equal(read(name+'.disabled'),'test');
  assert.equal(read('options.txt'),'fullscreen:false\r\nfoo:true');
  assert.equal(read('config/iris.properties'),'enableShaders=false\r\nother=true');
  assert.deepEqual(gpu.aplicar(root),[]);
  assert.equal(read('options.txt.antes-peaceful'),'fullscreen:true\r\nfoo:true');
  require('./mods').change(root,'ixeris-1.0.jar.disabled','toggle');
  assert.equal(read(name),'test');
  console.log('OK importação, AMD, cópias, reversão e reativação');
 }finally{fs.rmSync(root,{recursive:true,force:true})}
}
run().catch(e=>{console.error(e);process.exitCode=1});
