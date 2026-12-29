// Confere o SHA-1 dos arquivos baixados e apaga os com defeito; o launcher baixa de novo ao jogar.
const fs=require('fs'),path=require('path'),crypto=require('crypto');
const sha1=f=>new Promise((ok,erro)=>{const h=crypto.createHash('sha1');fs.createReadStream(f).on('error',erro).on('data',d=>h.update(d)).on('end',()=>ok(h.digest('hex')))});
async function verificar(root,v,andamento=()=>{},soLer=false){
  if(!/^\d+\.\d+(\.\d+)?$/.test(v))throw new Error('Versão inválida');
  const custom=path.join(root,'versions','fabric-'+v),r={conferidos:0,defeito:0};
  const ruins=new Set(),apagar=f=>{if(!soLer)fs.rmSync(f,{force:true});if(!ruins.has(f)){ruins.add(f);r.defeito++}};
  // um JSON cortado trava a abertura do jogo: sai na hora
  const ler=f=>{if(!fs.existsSync(f))return null;try{return JSON.parse(fs.readFileSync(f,'utf8'))}catch{apagar(f);return null}};
  const jar=path.join(custom,'fabric-'+v+'.jar'),vf=path.join(custom,v+'.json'),jogo=ler(vf),fabric=ler(path.join(custom,'fabric-'+v+'.json'));
  if(!jogo){if(!r.defeito)throw new Error('Abra o jogo uma vez antes de verificar.');if(!soLer)fs.rmSync(jar,{force:true});return r}
  const lista=new Map(),por=(base,rel,hash)=>{const f=path.resolve(base,rel);if(hash&&f.startsWith(path.resolve(base)+path.sep))lista.set(f,hash)};
  por(custom,'fabric-'+v+'.jar',jogo.downloads?.client?.sha1);
  const libs=path.join(root,'libraries');
  for(const l of [...(jogo.libraries||[]),...(fabric?.libraries||[])]){
    const a=l.downloads?.artifact,[g,n,ver,c]=String(l.name).split(':');
    if(a?.path)por(libs,a.path,a.sha1);else if(l.sha1&&ver)por(libs,path.join(...g.split('.'),n,ver,`${n}-${ver}${c?'-'+c:''}.jar`),l.sha1);
  }
  const assets=path.join(root,'assets'),idx=path.join(assets,'indexes','fabric-'+v+'.json');
  if(fs.existsSync(idx)&&jogo.assetIndex?.sha1&&await sha1(idx)!=jogo.assetIndex.sha1)apagar(idx);
  for(const{hash}of Object.values(ler(idx)?.objects||{}))if(/^[0-9a-f]{40}$/.test(hash))por(path.join(assets,'objects'),path.join(hash.slice(0,2),hash),hash);
  // arquivo que falta não conta: o launcher já baixa sozinho
  const todos=[...lista].filter(([f])=>fs.existsSync(f));let i=0,feitos=0,pct=-1;
  await Promise.all(Array.from({length:8},async()=>{while(i<todos.length){const[f,hash]=todos[i++];
    if(await sha1(f)!=hash)apagar(f);r.conferidos++;const p=Math.floor(++feitos*100/todos.length);if(p>pct)andamento(pct=p)}}));
  return r;
}
module.exports=verificar;
