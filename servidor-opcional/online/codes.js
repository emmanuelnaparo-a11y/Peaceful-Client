const answer=(v,status=200)=>Response.json(v,{status,headers:{'cache-control':'no-store'}});
const max=80*1024*1024;
export async function codes(req,env,path,now){
 const db=env.DB,b=env.PROFILES;
 if(!b)return answer({},503);
 if(path==='/profiles/check')return answer({p2:true});
 const key=path.match(/^\/profiles\/([a-z]{10})$/)?.[1];
 if(key&&req.method==='GET'){
  const item=await b.get('profiles/'+key);
  if(!item||Number(item.customMetadata?.until||0)<=now)return answer({},404);
  return new Response(item.body,{headers:{'cache-control':'private, no-store','content-type':'application/octet-stream','content-length':String(item.size),'x-player':item.customMetadata.player}});
 }
 if(path!=='/profiles' || req.method!=='POST')return answer({},404);
 const bytes=Number(req.headers.get('content-length'));
 if(!Number.isSafeInteger(bytes)||bytes<5||bytes>max||!req.body)return answer({},413);
 const nick=req.headers.get('x-player'),id=req.headers.get('x-nonce');
 if(!/^\w{1,16}$/.test(nick||'')||!/^[0-9a-f]{40}$/.test(id||''))return answer({},401);
 const ok=await db.prepare('DELETE FROM nonces WHERE id = ? AND ate >= ? RETURNING id').bind(id,now).first();
 if(!ok)return answer({},401);
 const r=await fetch('https://sessionserver.mojang.com/session/minecraft/hasJoined?username='+nick+'&serverId='+id);
 if(r.status!==200)return answer({},401);
 const player=await r.json();
 if(!player.id||player.name?.toLowerCase()!==nick.toLowerCase())return answer({},401);
 const day=Math.floor(now/86400);
 const quota=await db.prepare('INSERT INTO share_counts VALUES(?,?,1) ON CONFLICT(uuid,day) DO UPDATE SET n=n+1 WHERE n<8 RETURNING n').bind(player.id,day).first();
 if(!quota)return answer({},429);
 const code=Array.from(crypto.getRandomValues(new Uint32Array(10)),n=>String.fromCharCode(97+n%26)).join('');
 const until=now+604800;
 const result=await b.put('profiles/'+code,req.body,{onlyIf:{etagDoesNotMatch:'*'},customMetadata:{until:String(until),player:player.name}});
 return result?answer({code,until}):answer({},409);
}
export async function cleanup(env,now){
 await env.DB.prepare('DELETE FROM share_counts WHERE day < ?').bind(Math.floor(now/86400)).run();
 let cursor;
 do{
  const page=await env.PROFILES.list({prefix:'profiles/',cursor,include:['customMetadata']});
  const keys=page.objects.filter(o=>Number(o.customMetadata?.until)>0&&Number(o.customMetadata.until)<=now).map(o=>o.key);
  if(keys.length)await env.PROFILES.delete(keys);
  cursor=page.truncated?page.cursor:null;
 }while(cursor);
}
