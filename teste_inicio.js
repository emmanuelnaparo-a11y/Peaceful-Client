// Testes sem rede, sem conta real e sem tocar nas instâncias do usuário.
const assert=require('node:assert/strict'),fs=require('fs'),os=require('os'),path=require('path'),vm=require('vm'),crypto=require('crypto'),{EventEmitter}=require('events');
const p=require('./preparar'),api=require('./modrinth'),versions=require('./versions.json');
const base=fs.mkdtempSync(path.join(os.tmpdir(),'peaceful-check-'));
const file=(...a)=>path.join(base,...a);
async function test(){
  for(const [,code] of fs.readFileSync('src/index.html','utf8').matchAll(/<script>([\s\S]*?)<\/script>/g))new vm.Script(code);
  const hashes={};
  assert.equal(new Set(versions).size,22);
  for(const v of versions){
    const data=Buffer.from('fixture-'+v);
    hashes[v]=crypto.createHash('sha256').update(data).digest('hex');
    p.atomic(file('peaceful-'+v+'.jar'),data);
  }
  p.atomic(file('peaceful-jars.json'),JSON.stringify(hashes));
  for(const v of versions){
    const dir=file(v),jar=p.checkJar(base,v);
    assert.equal(p.javaFor(v),/^1\.19\.|^1\.20(\.[1-4])?$/.test(v)?17:21);
    assert.equal(p.installJar(dir,jar),true);assert.equal(p.installJar(dir,jar),false);
    assert.equal(fs.readFileSync(file(v,'mods','peaceful.jar'),'utf8'),'fixture-'+v);
    const cache=file('versions','fabric-'+v,'fabric-'+v+'.json');
    p.atomic(cache,'{}');
    const request=async url=>({ok:true,json:async()=>url.endsWith('/stable/profile/json')?
      {inheritsFrom:v,mainClass:'test.KnotClient',libraries:[{name:'net.fabricmc:fabric-loader:stable'}]}:
      [{loader:{version:'beta',stable:false}},{loader:{version:'stable',stable:true}}]});
    assert.equal(await p.fabric(base,v,request),'fabric-'+v);
    await p.fabric(base,v,()=>assert.fail('cache ignorado'));
  }
  const a=file('peaceful-1.21.jar');
  fs.copyFileSync(file('peaceful-1.21.1.jar'),a);
  assert.throws(()=>p.checkJar(base,'1.21'),/danificado/);
  fs.unlinkSync(a);assert.throws(()=>p.checkJar(base,'1.21'),/Falta/);
  const inst={id:'a',ram:99,version:'1.21.1'};
  assert.equal(p.select([inst],'a',8,'localhost:25565').ram,8);
  assert.throws(()=>p.select([inst],'a',8,'x:65536'));
  assert.throws(()=>p.select([inst,inst],'a',8));assert.throws(()=>p.select([],'../a',8));
  const rel=path.join('mods','fabric-api-test.jar');
  p.atomic(file('peaceful-mods.json'),JSON.stringify({P7dR8mSH:rel}));
  p.atomic(file(rel+'.disabled'),'abc');
  await assert.rejects(api.ensureFabric(base,'1.21.1'),/desativada/);
  fs.renameSync(file(rel+'.disabled'),file(rel));await api.ensureFabric(base,'1.21.1');
  const events=[],routes={},children=[],perf=[];
  let wait=true;
  const mocks={
    electron:{app:{getPath:()=>base,getVersion:()=>'test',whenReady:()=>Promise.resolve(),on(){}},
      BrowserWindow:class {webContents={send:(_,m)=>events.push(m)};loadFile(){} isDestroyed(){return false} isMinimized(){return false}},
      ipcMain:{handle:(k,f)=>routes[k]=arg=>f(null,arg)},
      utilityProcess:{fork(){const child=Object.assign(new EventEmitter(),{postMessage(m){this.data=m},kill(){this.emit('exit',1)}});
        children.push(child);return child}}},
    './auth':{restore:async()=>({name:'test',expiresAt:Date.now()+3600000})},
    './discord':()=>({estado(){},ligar(){}}),'./perfil':{salvar:async()=>{}},
    './modrinth':{ensureFabric:async(d,v,signal)=>{if(wait)await new Promise((_,reject)=>signal.addEventListener('abort',()=>reject(signal.reason))) },ensurePerf:async(d,v)=>{perf.push(v)}},
    './ping':{},'./atualizacao':{},'./mods':{},'./verificar':{}
  };
  vm.runInNewContext(fs.readFileSync('main.js','utf8'),{__dirname:base,require:k=>mocks[k]??require(k),AbortController,console,Buffer});
  await routes.state();
  const id=routes.save({name:'Teste',version:'1.21.1',ram:4}).selectedId;
  assert.ok(id);
  await routes.play({id:'missing'});assert.match(events.at(-1).error,/Instância/);
  const pending=routes.play({id});assert.ok((await routes.play({id})).error);
  routes.cancel();await pending;assert.equal(children.length,0);assert.equal(events.at(-1).error,null);
  assert.ok(!fs.existsSync(file('game','instances',id,'mods','peaceful.jar')));
  wait=false;await routes.play({id,server:'localhost:25565'});
  assert.deepEqual(perf,['1.21.1'],JSON.stringify(events.at(-1)));
  const child=children[0];assert.equal(child.data.inst.version,'1.21.1');assert.equal(child.data.server,'localhost:25565');
  assert.equal(fs.readFileSync(file('game','instances',id,'mods','peaceful.jar'),'utf8'),'fixture-1.21.1');
  child.emit('message',{running:true});routes.cancel();assert.ok((await routes.play({id})).error);
  child.emit('message',{done:true,error:'falha simulada'});child.emit('exit',0);
  assert.match(events.at(-1).error,/Causa não identificada[\s\S]*falha simulada$/);assert.equal(events.filter(e=>e.done).length,3);
  await routes.play({id});children[1].emit('exit',1);assert.match(events.at(-1).error,/inesperadamente/);
  console.log('OK: 22 versões simuladas, cache, integridade, seleção, cancelamento, servidor e falhas de abertura.');
}
test().catch(e=>{console.error(e);process.exitCode=1}).finally(()=>fs.rmSync(base,{recursive:true,force:true}));
