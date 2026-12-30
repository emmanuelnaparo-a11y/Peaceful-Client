// Compara a versão instalada com o último release do GitHub configurado em config.json ("repo": "usuario/nome").
const REPO=/^[\w-]+\/[\w.-]+$/;
const partes=v=>/^v?(\d+)\.(\d+)(?:\.(\d+))?$/.exec(v)?.slice(1).map(x=>+(x||0));
const maisNova=(a,b)=>{const x=partes(a),y=partes(b);if(!x||!y)return false;for(let i=0;i<3;i++)if(x[i]!=y[i])return x[i]>y[i];return false};
let retryApiAt=0
// A página pública e o mapa de integridade da release não dependem da API REST.
async function publicRelease(repo,atual,get){
  const root='https://github.com/'+repo+'/releases/'
  const headers={'user-agent':'peaceful-client'}
  const r=await get(root+'latest',{method:'HEAD',redirect:'manual',headers,signal:AbortSignal.timeout(8000)})
  const location=r.headers.get('location')||''
  const url=new URL(location,root).href
  const tag=url.slice((root+'tag/').length)
  if(![301,302,303,307,308].includes(r.status)||!url.startsWith(root+'tag/')||!partes(tag))
    throw Error('GitHub respondeu '+r.status)
  if(!maisNova(tag,atual))return {nova:null}
  const nova=tag.replace(/^v/,''),nome='PeacefulClient-Instalador-'+nova+'.exe'
  const download=root+'download/'+tag+'/'+nome
  try{
    const m=await get(download+'.delta.json',{headers,signal:AbortSignal.timeout(12000)})
    if(m.ok&&Number(m.headers.get('content-length'))<=2000000){
      const {size,sha}=await m.json()
      if(Number.isSafeInteger(size)&&size>0&&size<=536870912&&typeof sha==='string'&&/^[a-f0-9]{64}$/.test(sha))
        return {nova,url,instalador:{nome,url:download,tamanho:size,digest:'sha256:'+sha,mapa:true}}
    }
  }catch{ /* Sem mapa verificado, oferecer apenas a página da versão. */ }
  return {nova,url}
}
async function procurar(repo,atual,get=fetch){
  if(!REPO.test(repo||''))return{sem:true};
  if(get===fetch&&Date.now()<retryApiAt)return publicRelease(repo,atual,get)
  const r=await get(`https://api.github.com/repos/${repo}/releases/latest`,{headers:{accept:'application/vnd.github+json','user-agent':'peaceful-client'},signal:AbortSignal.timeout(8000)});
  if(r.status===403||r.status===429){
    const now=Date.now(),reset=Number(r.headers?.get('x-ratelimit-reset'))*1000
    if(get===fetch)retryApiAt=reset>now?Math.min(reset,now+3600000):now+60000
    return publicRelease(repo,atual,get)
  }
  if(r.status==404)return{nova:null};
  if(!r.ok)throw new Error('GitHub respondeu '+r.status);
  const d=await r.json(),tag=String(d.tag_name||'');
  // o endereço é montado aqui; nada que venha da resposta é aberto direto
  if(!maisNova(tag,atual))return{nova:null};
  const nova=tag.replace(/^v/,''),res={nova,url:`https://github.com/${repo}/releases/tag/${encodeURIComponent(tag)}`};
  const nome=`PeacefulClient-Instalador-${nova}.exe`,a=(d.assets||[]).find(x=>x.name===nome);
  if(a)res.instalador={mapa:(d.assets||[]).some(x=>x.name===nome+'.delta.json'),nome,url:`https://github.com/${repo}/releases/download/${encodeURIComponent(tag)}/${nome}`,tamanho:a.size,digest:a.digest||''};
  return res;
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
