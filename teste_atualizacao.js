'use strict';
const assert=require('node:assert/strict'),{procurar,baixar}=require('./atualizacao');
const repo='usuario/projeto',base='https://github.com/'+repo+'/releases/';
const reply=(status,body,headers)=>new Response(body?JSON.stringify(body):null,{status,headers});
const redirect=tag=>reply(302,null,{location:base+'tag/'+tag});
const sha='a'.repeat(64),nome='PeacefulClient-Instalador-0.3.4.exe';
async function run(){
 for(const status of [403,429,500,404,0]){
   const calls=[];
   const r=await procurar(repo,'0.3.3',async(url,opt)=>{
     calls.push(url);
     if(calls.length===1){if(!status)throw Error('timeout');return reply(status)}
     if(calls.length===2){assert.equal(opt.redirect,'manual');return redirect('v0.3.4')}
     return reply(200,{sha,size:1234,parts:[[1234,sha]]});
   });
   assert.equal(calls[1],base+'latest');assert.equal(r.instalador.url,base+'download/v0.3.4/'+nome);
   assert.equal(r.instalador.digest,'sha256:'+sha);
 }
 const via=fn=>procurar(repo,'0.3.3',async url=>url.startsWith('https://api.')?reply(403):fn(url));
 assert.deepEqual(await via(()=>redirect('v0.3.3')),{nova:null});
 assert.deepEqual(await via(()=>redirect('v0.3.1')),{nova:null});
 for(const loc of ['https://example.org/releases/tag/v0.3.9',base+'tag/v0.4.0?x=1',base+'tag/abc'])
   await assert.rejects(via(()=>reply(302,null,{location:loc})),/limitada/);
 const manual=await via(url=>url.endsWith('latest')?redirect('v0.3.4'):reply(404));
 assert.deepEqual(manual,{nova:'0.3.4',url:base+'tag/v0.3.4'});
 const normal=await procurar(repo,'0.3.3',async()=>reply(200,{tag_name:'v0.3.4',assets:[{name:nome,size:3,digest:'sha256:'+sha}]}));
 assert.equal(normal.instalador.tamanho,3);
 await assert.rejects(baixar(normal.instalador,'.',async()=>new Response('abc')),/alterado/);
 const real=global.fetch,now=Date.now;
 let api=0,web=0,t=now();
 try{
   Date.now=()=>t;
   global.fetch=async url=>{if(url.startsWith('https://api.')){api++;return reply(403,null,{'retry-after':'120'})}web++;return redirect('v0.3.3')};
   await Promise.all(Array.from({length:10},()=>procurar(repo,'0.3.3')));
   await procurar(repo,'0.3.3');assert.equal(api,1);assert.equal(web,1);
   t+=31000;await procurar(repo,'0.3.3');assert.equal(api,1);assert.equal(web,2);
   t+=121000;await procurar(repo,'0.3.3');assert.equal(api,2);
 }finally{global.fetch=real;Date.now=now}
 console.log('OK: 403, 429, 404, 500, timeout, redirect, mapa, download adulterado, cache e consultas simultâneas.');
}
run().catch(e=>{console.error(e);process.exitCode=1});
