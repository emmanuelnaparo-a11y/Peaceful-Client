// Login Microsoft por código de dispositivo -> Xbox -> XSTS -> Minecraft
const {app,safeStorage,shell,clipboard}=require('electron'),fs=require('fs'),path=require('path');
const {azureClientId:id}=require('./config.json');
const file=()=>path.join(app.getPath('userData'),'session.bin');
const MS='https://login.microsoftonline.com/consumers/oauth2/v2.0/';
const form=o=>({method:'POST',body:new URLSearchParams(o)});
const body=o=>({method:'POST',headers:{'Content-Type':'application/json',Accept:'application/json'},body:JSON.stringify(o)});
async function json(url,opt){const r=await fetch(url,{...opt,signal:AbortSignal.timeout(30000)}),j=await r.json().catch(()=>({}));if(!r.ok)throw Object.assign(new Error(j.error_description||j.errorMessage||(j.XErr?'Erro Xbox '+j.XErr:`HTTP ${r.status} em ${new URL(url).host}`)),{code:j.error});return j}
async function minecraft(ms){
  if(safeStorage.isEncryptionAvailable())fs.writeFileSync(file(),safeStorage.encryptString(ms.refresh_token));
  const x=await json('https://user.auth.xboxlive.com/user/authenticate',body({Properties:{AuthMethod:'RPS',SiteName:'user.auth.xboxlive.com',RpsTicket:'d='+ms.access_token},RelyingParty:'http://auth.xboxlive.com',TokenType:'JWT'}));
  const s=await json('https://xsts.auth.xboxlive.com/xsts/authorize',body({Properties:{SandboxId:'RETAIL',UserTokens:[x.Token]},RelyingParty:'rp://api.minecraftservices.com/',TokenType:'JWT'}));
  const m=await json('https://api.minecraftservices.com/authentication/login_with_xbox',body({identityToken:`XBL3.0 x=${s.DisplayClaims.xui[0].uhs};${s.Token}`}));
  const p=await json('https://api.minecraftservices.com/minecraft/profile',{headers:{Authorization:'Bearer '+m.access_token}});
  return{expiresAt:Date.now()+Number(m.expires_in||0)*1000,access_token:m.access_token,client_token:p.id,uuid:p.id,name:p.name,user_properties:'{}'};
}
exports.restore=async()=>{if(!fs.existsSync(file()))return null;
  const t=safeStorage.decryptString(fs.readFileSync(file()));
  return minecraft(await json(MS+'token',form({client_id:id,grant_type:'refresh_token',refresh_token:t,scope:'XboxLive.signin offline_access'})))};
exports.login=async onCode=>{
  const d=await json(MS+'devicecode',form({client_id:id,scope:'XboxLive.signin offline_access'}));
  clipboard.writeText(d.user_code);shell.openExternal(d.verification_uri);onCode(d.user_code,d.verification_uri);
  const end=Date.now()+d.expires_in*1000;let wait=d.interval||5;
  while(Date.now()<end){
    await new Promise(r=>setTimeout(r,wait*1000));
    try{return await minecraft(await json(MS+'token',form({client_id:id,grant_type:'urn:ietf:params:oauth:grant-type:device_code',device_code:d.device_code})))}
    catch(e){if(e.code=='slow_down')wait+=5;else if(e.code!='authorization_pending')throw e}
  }
  throw new Error('O código expirou. Tente entrar de novo.');
};
exports.logout=()=>fs.rmSync(file(),{force:true});
