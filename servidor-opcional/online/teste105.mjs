import {DatabaseSync} from 'node:sqlite';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import assert from 'node:assert/strict';
import worker from './worker.js';
import share from '../share.js';
const db=new DatabaseSync(':memory:');db.exec(fs.readFileSync(new URL('schema.sql',import.meta.url),'utf8'));
const DB={prepare:q=>({bind:(...v)=>({first:async()=>db.prepare(q).get(...v),run:async()=>db.prepare(q).run(...v)})})};
const items=new Map();
const PROFILES={
 async put(key,stream,opts){if(items.has(key))return null;const body=await new Response(stream).arrayBuffer();items.set(key,{body,key,size:body.byteLength,customMetadata:opts.customMetadata});return {}},
 async get(k){return items.get(k)},
 async list(){return {objects:[...items.values()]}},
 async delete(keys){for(const k of keys)items.delete(k)}
};
const env={DB,PROFILES},root=fs.mkdtempSync(path.join(os.tmpdir(),'pf105-'));
const native=global.fetch,live=fs.openSync(path.join(root,'running.lock'),'w');
global.fetch=async (url,init={})=>{
 const u=new URL(url);
 if(u.hostname==='sessionserver.mojang.com')return u.pathname.endsWith('/join')?new Response(null,{status:204}):Response.json({id:'123',name:'Manel'});
 assert(!JSON.stringify(init.headers||{}).includes('secret'));
 const req=new Request(url,init);if(init.body)req.headers.set('Content-Length',String(init.body.length));
 return worker.fetch(req,env);
};
try{
 for(const f of ['mods/peaceful.jar','mods/old.jar.disabled','config/peaceful.txt','config/peaceful-guarda.txt','config/waypoints.txt','saves/private','shaderpacks/night.zip','resourcepacks/pack.zip','accounts.json',...Array.from({length:23},(_,i)=>'mods/test'+i+'.jar')]){
  const p=path.join(root,f);fs.mkdirSync(path.dirname(p),{recursive:true});fs.writeFileSync(p,f.endsWith('jar')?Buffer.alloc(850000,12):f);
 }
 const code=await share.upload(root,{version:'1.21.1',name:'Boxpvp',ram:4},{name:'Manel',uuid:'123',access_token:'secret'});
 assert.match(code,/^[a-z]{10}$/);
 const pack=await share.download(' '+code.toUpperCase()+' ',['1.21.1']);
 assert.equal(pack.files.length,27);assert.equal(pack.player,'Manel');
 const dest=path.join(root,'copy');await share.install(dest,pack);
 for(const f of pack.files)assert.deepEqual(fs.readFileSync(path.join(dest,f.path)),fs.readFileSync(path.join(root,f.path)));
 assert.equal(fs.readdirSync(path.join(dest,'mods')).length,23);
 assert(!fs.existsSync(path.join(dest,'accounts.json'))&&!fs.existsSync(path.join(dest,'saves')));
 await assert.rejects(share.download('PF1.no',['1.21.1']));
 const item=[...items.values()][0],data=Buffer.from(item.body);
 data[data.length-1]^=1;await assert.rejects(share.download(code,['1.21.1']));
 data[data.length-1]^=1;
 data.write('../x/',data.indexOf('mods/'));assert.throws(()=>share.unpack(data,['1.21.1']));
 item.customMetadata.until='1';await assert.rejects(share.download(code,['1.21.1']),/expirado/);
 await worker.scheduled({scheduledTime:Date.now()},env);assert.equal(items.size,0);
 console.log('OK 105: 23 mods, 2 pacotes, 2 configurações, importação, integridade e expiração');
}finally{global.fetch=native;fs.closeSync(live);fs.rmSync(root,{recursive:true,force:true})}
