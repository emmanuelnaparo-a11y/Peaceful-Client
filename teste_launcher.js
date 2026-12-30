// node teste_launcher.js  (ping contra servidor local falso e arquivos em pasta temporária)
const net=require('net'),fs=require('fs'),os=require('os'),path=require('path'),assert=require('assert'),ping=require('./ping'),mods=require('./mods'),modrinth=require('./modrinth');
const vi=n=>{const b=[];do{let x=n&127;n>>>=7;if(n)x|=128;b.push(x)}while(n);return Buffer.from(b)};
const srv=net.createServer(s=>s.once('data',()=>{const j=Buffer.from(JSON.stringify({description:{text:'§aOlá ',extra:[{text:'mundo'}]},players:{online:7,max:20},favicon:'data:image/png;base64,AAAA'}));
  const d=Buffer.concat([vi(0),vi(j.length),j]),p=Buffer.concat([vi(d.length),d]);s.write(p.subarray(0,9));setTimeout(()=>s.write(p.subarray(9)),30)}));
srv.listen(0,'127.0.0.1',async()=>{
  const r=await ping('127.0.0.1:'+srv.address().port);assert(r.ok&&r.motd=='Olá mundo'&&r.online==7&&r.max==20&&r.icon);srv.close();
  assert(!(await ping('127.0.0.1:1',1000)).ok);
  const d=fs.mkdtempSync(path.join(os.tmpdir(),'p-'));fs.mkdirSync(d+'/mods');fs.writeFileSync(d+'/mods/a.jar','');fs.writeFileSync(d+'/mods/peaceful.jar','');
  fs.writeFileSync(d+'/peaceful-mods.json','{"A":"mods/a.jar"}');
  assert.equal(mods.list(d).length,1);assert.equal(mods.change(d,'a.jar','toggle')[0].on,false);assert.deepEqual(modrinth.installed(d),['A']);
  mods.change(d,'../peaceful-mods.json','remove');assert(fs.existsSync(d+'/peaceful-mods.json'));
  assert.equal(mods.change(d,'a.jar.disabled','remove').length,0);const manut=require('./manut');for(const p of ['versions/1.21.1','libraries','instances/x/saves','instances/x/logs'])fs.mkdirSync(path.join(d,p),{recursive:true});
  manut.reparar(d,'1.21.1');assert(!fs.existsSync(d+'/libraries')&&!fs.existsSync(d+'/versions/1.21.1')&&fs.existsSync(d+'/instances/x/saves'));
  assert.throws(()=>manut.reparar(d,'../x'));fs.writeFileSync(d+'/instances/x/logs/latest.log','--accessToken abc123 fim');
  const r2=manut.registro(d+'/instances/x');assert(r2.includes('***')&&!r2.includes('abc123'));const perfil=require('./perfil'),pf=d+'/perfil.json';
  const tex=Buffer.from(JSON.stringify({textures:{SKIN:{url:'http://textures.minecraft.net/texture/x'}}})).toString('base64');
  const get=async u=>String(u).includes('sessionserver')?{json:async()=>({properties:[{name:'textures',value:tex}]})}:{ok:true,arrayBuffer:async()=>new Uint8Array([1,2,3]).buffer};
  perfil.salvar(pf,{uuid:'u',name:'Ana'},get).then(async()=>{assert(perfil.ler(pf).skin.endsWith('AQID'));
    await perfil.salvar(pf,{uuid:'u',name:'Ana'},async()=>{throw 0});assert(perfil.ler(pf).skin.endsWith('AQID'));
    perfil.apagar(pf);assert.equal(perfil.ler(pf),null);
    const w=d+'/instances/x/saves/mundo.txt';fs.writeFileSync(w,'um');
    await assert.rejects(manut.restaurar(d,'x'));await assert.rejects(manut.backup(d,'../x'));await assert.rejects(manut.backup(d,'vazia'));
    await manut.duplicar(d,'x','y');assert.equal(fs.readFileSync(d+'/instances/y/saves/mundo.txt','utf8'),'um');await assert.rejects(manut.duplicar(d,'x','y'));
    await manut.backup(d,'x');fs.writeFileSync(w,'dois');await manut.restaurar(d,'x');assert.equal(fs.readFileSync(w,'utf8'),'um');
    for(let n=0;n<4;n++){await new Promise(r=>setTimeout(r,5));await manut.backup(d,'x')}assert.equal(manut.backups(d,'x').length,3);
    const pj=d+'/p.json',cz=d+'/instances/z/config';assert.throws(()=>manut.exportar(d,'z',pj));
    fs.mkdirSync(d+'/instances/w/config',{recursive:true});fs.writeFileSync(d+'/instances/w/config/peaceful.txt','FPS true');fs.writeFileSync(d+'/instances/w/config/peaceful-waypoints.txt','base');
    manut.exportar(d,'w',pj);assert(!fs.readFileSync(pj,'utf8').includes('base'));
    manut.receber(d,'z',pj);assert.equal(fs.readFileSync(cz+'/peaceful.txt','utf8'),'FPS true');
    manut.receber(d,'z',pj);assert(fs.existsSync(cz+'/peaceful.txt.antes'));
    fs.writeFileSync(pj,'{"peaceful":1,"arquivos":{"../x":"mal"}}');assert.throws(()=>manut.receber(d,'z',pj));assert(!fs.existsSync(d+'/instances/z/x'));
    fs.writeFileSync(pj,'lixo');assert.throws(()=>manut.receber(d,'z',pj));
    const o=d+'/origem',x=d+'/instances/x';for(const p of ['mods','config'])fs.mkdirSync(o+'/'+p,{recursive:true});
    fs.writeFileSync(o+'/mods/bom.jar','..fabric.mod.json..');fs.writeFileSync(o+'/mods/forge.jar','mods.toml');fs.writeFileSync(o+'/mods/fabric-api-1.jar','fabric.mod.json');
    fs.writeFileSync(o+'/config/a.txt','novo');fs.writeFileSync(o+'/options.txt','fov:90');fs.mkdirSync(x+'/config',{recursive:true});fs.writeFileSync(x+'/config/a.txt','meu');fs.writeFileSync(x+'/options.txt','fov:70');
    const r=await manut.importar(d,'x',o);assert.equal(r.mods,1);assert.equal(r.pulados,2);assert(fs.existsSync(x+'/mods/bom.jar')&&!fs.existsSync(x+'/mods/forge.jar'));
    assert.equal(fs.readFileSync(x+'/config/a.txt','utf8'),'meu');assert.equal(fs.readFileSync(x+'/options.txt','utf8'),'fov:90');assert.equal(fs.readFileSync(x+'/options.txt.antes','utf8'),'fov:70');
    assert.equal((await manut.importar(d,'x',o)).mods,0);await assert.rejects(manut.importar(d,'x',x));await assert.rejects(manut.importar(d,'x',d));await assert.rejects(manut.importar(d,'x',o+'/config'));const aj=require('./ajustes'),af=d+'/ajustes.json';assert.deepEqual(aj.ler(af),aj.PADRAO);
    assert.equal(aj.mudar(af,'ram',8).ram,8);assert.equal(aj.mudar(af,'ram',99).ram,8);assert.equal(aj.mudar(af,'intro','não').intro,true);
    aj.mudar(af,'__proto__',1);aj.mudar(af,'outra',1);assert(!fs.readFileSync(af,'utf8').includes('outra'));
    assert.deepEqual(aj.janela(aj.mudar(af,'tamanho','1600x900')),{width:1600,height:900});assert.deepEqual(aj.janela(aj.mudar(af,'tela','cheia')),{fullscreen:true});
    fs.writeFileSync(af,'lixo');assert.deepEqual(aj.ler(af),aj.PADRAO);aj.mudar(af,'ram',6);assert.equal(aj.restaurar(af).ram,4);
    assert.equal(aj.versaoJava(d+'/nao-existe'),0);await novos(d);console.log('OK')});
});

async function novos(d){
  const verificar=require('./verificar'),sha=s=>require('crypto').createHash('sha1').update(s).digest('hex');
  const r=d+'/g',v=r+'/versions/fabric-1.21.1',grava=(f,s)=>{fs.mkdirSync(path.dirname(f),{recursive:true});fs.writeFileSync(f,s)};
  await assert.rejects(verificar(r,'1.21.1'));await assert.rejects(verificar(r,'../x'));
  const obj=sha('som'),indice=JSON.stringify({objects:{a:{hash:obj},b:{hash:sha('falta')}}});
  grava(v+'/1.21.1.json',JSON.stringify({downloads:{client:{sha1:sha('jar')}},assetIndex:{sha1:sha(indice)},libraries:[{name:'a:b:1',downloads:{artifact:{path:'a/b/1/b-1.jar',sha1:sha('lib')}}},{name:'x:y:1',downloads:{artifact:{path:'../../fora',sha1:sha('z')}}}]}));
  grava(v+'/fabric-1.21.1.json',JSON.stringify({libraries:[{name:'net.f:loader:2',sha1:sha('loader')}]}));
  grava(v+'/fabric-1.21.1.jar','jar');grava(r+'/libraries/a/b/1/b-1.jar','cortado');grava(r+'/libraries/net/f/loader/2/loader-2.jar','loader');
  grava(r+'/assets/indexes/fabric-1.21.1.json',indice);grava(r+'/assets/objects/'+obj.slice(0,2)+'/'+obj,'so');grava(d+'/fora','não mexer');
  let ultimo=0;assert.deepEqual(await verificar(r,'1.21.1',p=>ultimo=p),{conferidos:4,defeito:2});assert.equal(ultimo,100);
  assert(!fs.existsSync(r+'/libraries/a/b/1/b-1.jar')&&fs.existsSync(v+'/fabric-1.21.1.jar')&&fs.existsSync(d+'/fora'));
  grava(v+'/1.21.1.json','{cortad');assert.equal((await verificar(r,'1.21.1')).defeito,1);assert(!fs.existsSync(v+'/fabric-1.21.1.jar'));

  const {procurar,maisNova}=require('./atualizacao'),resp=(tag,status=200)=>async()=>({status,ok:status==200,json:async()=>({tag_name:tag,html_url:'http://mal'})});
  assert(maisNova('v0.10.0','0.3.0')&&!maisNova('0.3.0','0.3.0')&&!maisNova('lixo','0.3.0'));
  assert.deepEqual(await procurar('','0.3.0'),{sem:true});assert.deepEqual(await procurar('a/b','0.3.0',resp('',404)),{nova:null});
  assert.deepEqual(await procurar('a/b','0.3.0',resp('v0.4.0')),{nova:'0.4.0',url:'https://github.com/a/b/releases/tag/v0.4.0'});
  for(const status of [403,429]){
    const fallback=(location,sha)=>async url=>{
      if(url.startsWith('https://api.github.com/'))return {status}
      if(url.endsWith('/latest'))return {status:302,headers:{get:()=>location}}
      assert.equal(url,'https://github.com/a/b/releases/download/v0.3.7/PeacefulClient-Instalador-0.3.7.exe.delta.json')
      return {ok:true,headers:{get:()=>null},json:async()=>({size:123,sha})}
    }
    const url='https://github.com/a/b/releases/tag/v0.3.7',sha='a'.repeat(64)
    const found=await procurar('a/b','0.3.5',fallback(url,sha))
    assert.equal(found.instalador.digest,'sha256:'+sha)
    assert.deepStrictEqual(await procurar('a/b','0.3.7',fallback(url,sha)),{nova:null})
    assert.deepStrictEqual(await procurar('a/b','0.3.5',fallback(url,'bad')),{nova:'0.3.7',url})
    await assert.rejects(procurar('a/b','0.3.5',fallback('https://example.com/releases/tag/v0.3.7',sha)))
  }
  await assert.rejects(procurar('a/b','0.3.0',resp('v1.0.0',500)));
  {const {baixar}=require('./atualizacao'),corpo=Buffer.from('exe'),ok=async()=>({ok:true,arrayBuffer:async()=>corpo});
   const com=await procurar('a/b','0.3.0',async()=>({status:200,ok:true,json:async()=>({tag_name:'v0.3.9',assets:[{name:'PeacefulClient-Instalador-0.3.9.exe',size:3,browser_download_url:'http://mal'}]})}));
   assert.equal(com.instalador.url,'https://github.com/a/b/releases/download/v0.3.9/PeacefulClient-Instalador-0.3.9.exe');
   assert.ok((await baixar(com.instalador,require('os').tmpdir(),ok)).endsWith('.exe'));
   await assert.rejects(baixar({...com.instalador,tamanho:4},require('os').tmpdir(),ok));}

  if(process.platform=='win32')return;
  // Discord imitado num canal local
  process.env.XDG_RUNTIME_DIR=d;const net=require('net'),vistos=[];let chegou;const esperar=n=>new Promise(ok=>chegou=()=>vistos.length>=n&&ok());
  const pacote=(op,o)=>{const c=Buffer.from(JSON.stringify(o)),h=Buffer.alloc(8);h.writeInt32LE(op,0);h.writeInt32LE(c.length,4);return Buffer.concat([h,c])};
  const clientes=[],srv=net.createServer(s=>{clientes.push(s);s.on('error',()=>{});s.on('data',b=>{while(b.length>=8){const n=b.readInt32LE(4),m={op:b.readInt32LE(0),...JSON.parse(b.subarray(8,8+n))};b=b.subarray(8+n);
    vistos.push(m);if(m.op==0)s.write(pacote(1,{evt:'READY'}));chegou?.()}})});
  await new Promise(ok=>srv.listen(d+'/discord-ipc-2',ok));
  const p=require('./discord')('123',20);p.estado('No launcher');let w=esperar(2);p.ligar(true);await w;
  assert.equal(vistos[0].client_id,'123');assert.equal(vistos[1].args.activity.details,'No launcher');
  w=esperar(3);p.estado('Jogando Minecraft 1.21.1');await w;assert.equal(vistos[2].args.activity.details,'Jogando Minecraft 1.21.1');
  // Discord reiniciado: reconecta sozinho
  w=esperar(5);clientes[0].destroy();await w;assert.equal(vistos[4].args.activity.details,'Jogando Minecraft 1.21.1');
  p.ligar(false);await new Promise(ok=>srv.close(ok));
}
