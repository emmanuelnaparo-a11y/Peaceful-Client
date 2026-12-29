// Server List Ping: MOTD, jogadores, latência e ícone
const net=require('net'),dns=require('dns').promises;
const vi=n=>{const b=[];do{let x=n&127;n>>>=7;if(n)x|=128;b.push(x)}while(n);return Buffer.from(b)};
const rd=(b,o)=>{let n=0,s=0,x;do{if(o>=b.length||s>28)return null;x=b[o++];n|=(x&127)<<s;s+=7}while(x&128);return[n,o]};
const pkt=(...p)=>{const d=Buffer.concat(p);return Buffer.concat([vi(d.length),d])};
const text=c=>typeof c=='string'?c:Array.isArray(c)?c.map(text).join(''):c?(c.text||'')+text(c.extra||[]):'';
module.exports=async function ping(addr,timeout=4000){
  let[host,port]=addr.split(':');
  if(!port){port=25565;try{const[r]=await dns.resolveSrv('_minecraft._tcp.'+host);if(r){host=r.name;port=r.port}}catch{}}
  return new Promise(done=>{
    const t0=Date.now(),s=net.connect(+port,host);let buf=Buffer.alloc(0);
    const end=r=>{clearTimeout(tm);s.destroy();done(r)},tm=setTimeout(()=>end({ok:false}),timeout);
    s.on('error',()=>end({ok:false}));s.on('close',()=>end({ok:false}));
    s.on('connect',()=>{const h=Buffer.from(host),p=Buffer.alloc(2);p.writeUInt16BE(+port);
      s.write(pkt(vi(0),vi(767),vi(h.length),h,p,vi(1)));s.write(pkt(vi(0)))});
    s.on('data',d=>{buf=Buffer.concat([buf,d]);if(buf.length>1<<20)return end({ok:false});
      const len=rd(buf,0);if(!len||buf.length<len[1]+len[0])return;
      try{const id=rd(buf,len[1]),n=rd(buf,id[1]),j=JSON.parse(buf.slice(n[1],n[1]+n[0]));
        end({ok:true,ms:Date.now()-t0,motd:text(j.description).replace(/§./g,'').replace(/\s+/g,' ').trim().slice(0,80),
          online:j.players?.online|0,max:j.players?.max|0,icon:/^data:image\/png;base64,[A-Za-z0-9+/=\n]+$/.test(j.favicon)?j.favicon:null})}catch{end({ok:false})}});
  });
};
