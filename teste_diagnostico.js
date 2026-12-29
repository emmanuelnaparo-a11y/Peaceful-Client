const assert=require('node:assert/strict'),fs=require('fs'),os=require('os'),path=require('path'),crypto=require('crypto');
const d=require('./diagnostico'),versions=require('./versions.json');
(async()=>{for(const v of versions){
  const tmp=fs.mkdtempSync(path.join(os.tmpdir(),'diag-')),base=path.join(tmp,'app'),root=path.join(tmp,'game'),dir=path.join(root,'instances','a');
  const put=(f,c='x')=>{fs.mkdirSync(path.dirname(f),{recursive:true});fs.writeFileSync(f,c)},mod=f=>path.join(dir,'mods',f);
  put(path.join(base,`peaceful-${v}.jar`),'jar');put(path.join(base,'peaceful-jars.json'),JSON.stringify({[v]:crypto.createHash('sha256').update('jar').digest('hex')}));
  const outra=v.startsWith('1.21')?'1.20.1':'1.21.1';
  for(const f of [`fabric-api-1.0+${v}.jar`,`fabric-api-0.9+${v}.jar`,`fabric-api-1.0+${outra}.jar`,'peaceful-velho.jar','meu-mod.jar'])put(mod(f));
  put(path.join(dir,'saves','mundo','level.dat'));put(path.join(dir,'config','meu.json'));
  const perfil=path.join(root,'versions','fabric-'+v,'fabric-'+v+'.json');put(perfil,'{cortado');
  const inst={id:'a',version:v},antes=fs.readdirSync(path.join(dir,'mods')).sort();
  const r=await d.diagnosticar(base,root,inst);
  assert.deepEqual(fs.readdirSync(path.join(dir,'mods')).sort(),antes,'diagnóstico não altera');assert(fs.existsSync(perfil));
  assert.equal(r.filter(i=>i.nivel==='reparar').length,5,v);
  const depois=await d.reparar(base,root,inst);
  assert.equal(depois.filter(i=>i.nivel==='reparar').length,0,v);
  assert.equal(fs.readdirSync(path.join(dir,'mods')).filter(f=>/^fabric-api.*\.jar$/.test(f)).length,1);
  for(const f of [mod('meu-mod.jar'),path.join(dir,'saves','mundo','level.dat'),path.join(dir,'config','meu.json')])assert.equal(fs.readFileSync(f,'utf8'),'x');
  assert(d.apiAtiva(dir,v));fs.rmSync(tmp,{recursive:true,force:true});
}
console.log('diagnóstico: '+versions.length+' versões ok')})().catch(e=>{console.error(e);process.exit(1)});
