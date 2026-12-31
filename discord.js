// "Jogando" no perfil do Discord pela conexão local do próprio Discord. Nunca envia servidor nem nick.
const net=require('net'),path=require('path'),os=require('os');
const pacote=(op,d)=>{const c=Buffer.from(JSON.stringify(d)),h=Buffer.alloc(8);h.writeInt32LE(op,0);h.writeInt32LE(c.length,4);return Buffer.concat([h,c])};
const canais=()=>Array.from({length:10},(_,i)=>process.platform=='win32'?'\\\\?\\pipe\\discord-ipc-'+i:path.join(process.env.XDG_RUNTIME_DIR||os.tmpdir(),'discord-ipc-'+i));
function presenca(clientId,espera=15000){
  let soc=null,pronto=false,ligado=false,texto='',desde=Date.now(),timer=null,n=0;
  const iconUrl=hash=>'https://cdn.discordapp.com/app-icons/'+clientId+'/'+hash+'.png?size=512'
  let name='Peaceful Client',mode=0,refreshTimer
  let icon=clientId==='1577072032557043753'?iconUrl('121a1645cd40ca3e743efde2a4c7eec4'):''
  function enviar(){
    if(!pronto||!soc||soc.destroyed)return
    const activity={details:texto,timestamps:{start:desde}}
    if(mode===0)activity.name=name
    if(mode<2&&icon)activity.assets={large_image:icon,large_text:name}
    soc.write(pacote(1,{cmd:'SET_ACTIVITY',args:{pid:process.pid,activity},nonce:String(++n)}))
  }
  async function refresh(socket){
    if(!/^\d{17,20}$/.test(clientId))return
    try{
      const response=await fetch('https://discord.com/api/v10/oauth2/applications/'+clientId+'/rpc',{cache:'no-store',signal:AbortSignal.timeout(6000)})
      if(!response.ok)return
      const app=await response.json()
      if(socket!==soc||!ligado||app.id!==clientId||typeof app.name!=='string')return
      const prev=icon,old=name
      name=app.name.slice(0,128)
      icon=/^(a_)?[a-f0-9]{32}$/.test(app.icon)?iconUrl(app.icon):''
      if(icon!==prev||name!==old){mode=0;enviar()}
    }catch{ /* A presença básica funciona mesmo sem a consulta ao ícone. */ }
  }
  function conectar(i=0){
    if(!ligado||soc)return;
    const lista=canais();if(i>=lista.length){timer=setTimeout(conectar,espera);return}
    const s=net.createConnection(lista[i]);let abriu=false,buf=Buffer.alloc(0);soc=s;
    s.on('connect',()=>{abriu=true;s.write(pacote(0,{v:1,client_id:clientId}))});
    s.on('data',d=>{buf=Buffer.concat([buf,d]);
      while(buf.length>=8){const len=buf.readInt32LE(4);if(len<0||len>65536)return s.destroy();if(buf.length<8+len)return;
        const op=buf.readInt32LE(0),corpo=buf.subarray(8,8+len).toString();buf=buf.subarray(8+len);
        if(soc!==s)return
        let event
        try{event=JSON.parse(corpo||'{}')}catch{return s.destroy()}
        if(op==3)s.write(pacote(4,event));else if(op==2)s.destroy();
        else if(!pronto&&event?.evt==='READY'){pronto=true;mode=0;enviar();refresh(s);refreshTimer=setInterval(()=>refresh(s),600000);refreshTimer.unref()}
        else if(event?.evt==='ERROR'&&event.nonce===String(n)&&mode<2){mode++;enviar()}}});
    s.on('error',()=>{});
    s.on('close',()=>{if(soc!==s)return;clearInterval(refreshTimer);soc=null;pronto=false;if(!ligado)return;
      if(abriu)timer=setTimeout(conectar,espera);else conectar(i+1)});
  }
  return{
    ligar(v){if(v==ligado)return;ligado=v;clearTimeout(timer);if(v)conectar();else{clearInterval(refreshTimer);soc?.destroy();soc=null;pronto=false}},
    estado(t){if(t==texto)return;texto=t;desde=Date.now();enviar()}
  };
}
module.exports=presenca;
