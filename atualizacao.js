// Compara a versão instalada com o último release do GitHub configurado em config.json ("repo": "usuario/nome").
const REPO=/^[\w-]+\/[\w.-]+$/;
const partes=v=>/^v?(\d+)\.(\d+)(?:\.(\d+))?$/.exec(v)?.slice(1).map(x=>+(x||0));
const maisNova=(a,b)=>{const x=partes(a),y=partes(b);if(!x||!y)return false;for(let i=0;i<3;i++)if(x[i]!=y[i])return x[i]>y[i];return false};
const ua={'user-agent':'Peaceful-Client-Updater','cache-control':'no-cache'};
const validHash=s=>typeof s==='string'&&/^sha256:[0-9a-f]{64}$/.test(s);
const validSize=n=>Number.isSafeInteger(n)&&n>0&&n<=536870912;
function release(repo,atual,tag){
  if(typeof tag!=='string'||!partes(tag))throw Error('Versão inválida');
  if(!maisNova(tag,atual))return {nova:null};
  return {nova:tag.replace(/^v/,''),url:'https://github.com/'+repo+'/releases/tag/'+tag};
}
function asset(repo,tag,nome){
  return 'https://github.com/'+repo+'/releases/download/'+tag+'/'+nome;
}
// A página pública funciona sem consumir a cota REST. Aceita só uma tag do próprio projeto.
async function pagina(repo,atual,get){
  const base='https://github.com/'+repo+'/releases/';
  const r=await get(base+'latest',{method:'HEAD',redirect:'manual',headers:ua,signal:AbortSignal.timeout(6000)});
  const loc=r.headers?.get('location');
  if(![301,302,303,307,308].includes(r.status)||!loc)throw Error('Release indisponível');
  const dest=new URL(loc,base+'latest');
  if(!dest.href.toLowerCase().startsWith((base+'tag/').toLowerCase()))throw Error('Tag externa');
  const tag=dest.href.slice((base+'tag/').length);
  const out=release(repo,atual,tag);
  if(!out.nova)return out;
  const nome='PeacefulClient-Instalador-'+out.nova+'.exe',url=asset(repo,tag,nome);
  // Releases antigas podem não ter mapa. Nesse caso o botão abre a página oficial.
  try{
    const res=await get(url+'.delta.json',{headers:ua,signal:AbortSignal.timeout(6000)});
    if(!res.ok||Number(res.headers?.get('content-length'))>2000000)return out;
    const data=await res.json();
    if(validSize(data.size)&&validHash('sha256:'+data.sha)&&Array.isArray(data.parts))
      out.instalador={nome,url,mapa:true,tamanho:data.size,digest:'sha256:'+data.sha};
  }catch{}
  return out;
}
let bloqueadoAte=0;
async function consultar(repo,atual,get){
  let status;
  if(Date.now()>=bloqueadoAte||get!==fetch){
    try{
      const r=await get('https://api.github.com/repos/'+repo+'/releases/latest',{
        headers:{...ua,accept:'application/vnd.github+json'},signal:AbortSignal.timeout(7000)});
      status=r.status;
      if(r.ok){
        const d=await r.json(),tag=d.tag_name,out=release(repo,atual,tag);
        if(!out.nova)return out;
        const nome='PeacefulClient-Instalador-'+out.nova+'.exe';
        const assets=Array.isArray(d.assets)?d.assets:[];
        const a=assets.find(x=>x.name===nome);
        if(a&&validSize(a.size)&&validHash(a.digest)){
          out.instalador={mapa:assets.some(x=>x.name===nome+'.delta.json'),nome,url:asset(repo,tag,nome),tamanho:a.size,digest:a.digest};
          return out;
        }
        if(!a)return out;
        try{return await pagina(repo,atual,get)}catch{return out}
      }
      if((status===403||status===429)&&get===fetch){
        const now=Date.now(),after=Number(r.headers?.get('retry-after'))*1000;
        const reset=r.headers?.get('x-ratelimit-remaining')==='0'?Number(r.headers.get('x-ratelimit-reset'))*1000-now:0;
        bloqueadoAte=now+Math.min(3600000,Math.max(60000,after||0,reset||0));
      }
    }catch{}
  }
  try{return await pagina(repo,atual,get)}catch{
    if(status===404)throw Error('Nenhuma versão pública encontrada.');
    if(status===403||status===429||Date.now()<bloqueadoAte)throw Error('Consulta limitada pelo GitHub. Tente novamente mais tarde.');
    throw Error('Não foi possível consultar as versões. Confira a conexão.');
  }
}
let cache;
async function procurar(repo,atual,get=fetch){
  if(!REPO.test(repo||'')||repo.endsWith('/..')||repo.endsWith('/.'))return {sem:true};
  if(get!==fetch)return consultar(repo,atual,get);
  const key=repo+'@'+atual;
  if(cache?.key===key&&Date.now()<cache.ate)return cache.promise;
  const entry={key,ate:Infinity,promise:consultar(repo,atual,get)};
  cache=entry;
  try{return await entry.promise}
  finally{entry.ate=Date.now()+30000}
}

// baixa o instalador e só devolve o caminho se o arquivo chegou inteiro
async function baixar(inst,pasta,get=fetch){
  const r=await get(inst.url,{headers:{'user-agent':'peaceful-client'},signal:AbortSignal.timeout(600000)});
  if(!r.ok)throw new Error('GitHub respondeu '+r.status);
  const dados=Buffer.from(await r.arrayBuffer());
  const sha='sha256:'+require('crypto').createHash('sha256').update(dados).digest('hex');
  if(dados.length!==inst.tamanho||(inst.digest&&inst.digest!==sha))throw new Error('download incompleto ou alterado');
  const destino=require('path').join(pasta,inst.nome);require('fs').writeFileSync(destino,dados);return destino;
}
module.exports={procurar,maisNova,baixar};
