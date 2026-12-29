// "Jogando" no perfil do Discord pela conexão local do próprio Discord. Nunca envia servidor nem nick.
const net=require('net'),path=require('path'),os=require('os');
const pacote=(op,d)=>{const c=Buffer.from(JSON.stringify(d)),h=Buffer.alloc(8);h.writeInt32LE(op,0);h.writeInt32LE(c.length,4);return Buffer.concat([h,c])};
const canais=()=>Array.from({length:10},(_,i)=>process.platform=='win32'?'\\\\?\\pipe\\discord-ipc-'+i:path.join(process.env.XDG_RUNTIME_DIR||os.tmpdir(),'discord-ipc-'+i));
function presenca(clientId,espera=15000){
  let soc=null,pronto=false,ligado=false,texto='',desde=Date.now(),timer=null,n=0;
  const enviar=()=>{if(pronto)soc.write(pacote(1,{cmd:'SET_ACTIVITY',args:{pid:process.pid,activity:{details:texto,timestamps:{start:desde}}},nonce:String(++n)}))};
  function conectar(i=0){
    if(!ligado||soc)return;
    const lista=canais();if(i>=lista.length){timer=setTimeout(conectar,espera);return}
    const s=net.createConnection(lista[i]);let abriu=false,buf=Buffer.alloc(0);soc=s;
    s.on('connect',()=>{abriu=true;s.write(pacote(0,{v:1,client_id:clientId}))});
    s.on('data',d=>{buf=Buffer.concat([buf,d]);
      while(buf.length>=8){const len=buf.readInt32LE(4);if(len<0||len>65536)return s.destroy();if(buf.length<8+len)return;
        const op=buf.readInt32LE(0),corpo=buf.subarray(8,8+len).toString();buf=buf.subarray(8+len);
        if(op==3)s.write(pacote(4,JSON.parse(corpo||'{}')));else if(op==2)s.destroy();
        else if(!pronto&&corpo.includes('"READY"')){pronto=true;enviar()}}});
    s.on('error',()=>{});
    s.on('close',()=>{if(soc!==s)return;soc=null;pronto=false;if(!ligado)return;
      if(abriu)timer=setTimeout(conectar,espera);else conectar(i+1)});
  }
  return{
    ligar(v){if(v==ligado)return;ligado=v;clearTimeout(timer);if(v)conectar();else{soc?.destroy();soc=null;pronto=false}},
    estado(t){if(t==texto)return;texto=t;desde=Date.now();enviar()}
  };
}
module.exports=presenca;
