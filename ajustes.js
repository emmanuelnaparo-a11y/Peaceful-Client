// Ajustes do launcher. Só valores conhecidos entram no arquivo.
const fs=require('fs'),{spawnSync}=require('child_process');
const PADRAO={compact:false,autoFix:false,presence:'version',wall:null,tema:'original',autoRam:false,autoBackup:false,aoAbrir:'manter',intro:true,ram:4,tela:'janela',tamanho:'854x480',java:'',discord:false,idioma:'en'};
const VALE={compact:v=>typeof v==='boolean',autoFix:v=>typeof v==='boolean',presence:v=>['private','instance','version'].includes(v),
 wall:v=>v===null||(typeof v?.name==='string'&&v.name.length<256&&(v.fit===undefined||['contain','cover'].includes(v.fit))&&Number.isFinite(v.light)&&v.light>=20&&v.light<=130&&Number.isFinite(v.blur)&&v.blur>=0&&v.blur<=18&&Number.isFinite(v.speed)&&v.speed>=25&&v.speed<=200),tema:v=>['original','aurora','brasa','noite'].includes(v),autoRam:v=>typeof v==='boolean',autoBackup:v=>typeof v==='boolean',aoAbrir:v=>['manter','minimizar'].includes(v),intro:v=>typeof v=='boolean',ram:v=>Number.isInteger(v)&&v>=2&&v<=16,
  tela:v=>['janela','cheia'].includes(v),tamanho:v=>['854x480','1280x720','1600x900','1920x1080'].includes(v),java:v=>typeof v=='string'&&v.length<500,discord:v=>typeof v=='boolean',idioma:v=>['en','es','pt'].includes(v)};
function ler(f){
  let d={};try{d=JSON.parse(fs.readFileSync(f,'utf8'))}catch{}
  return Object.fromEntries(Object.keys(PADRAO).map(k=>[k,VALE[k](d?.[k])?d[k]:PADRAO[k]]));
}
function mudar(f,k,v){
  const a=ler(f);if(Object.hasOwn(VALE,k)&&VALE[k](v)){a[k]=v;fs.writeFileSync(f,JSON.stringify(a))}return a;
}
const restaurar=f=>{fs.rmSync(f,{force:true});return ler(f)};
// opção "window" do minecraft-launcher-core
const janela=a=>{if(a.tela=='cheia')return{fullscreen:true};const[width,height]=a.tamanho.split('x').map(Number);return{width,height}};
// versão principal do Java (8, 17, 21...) ou 0 se o arquivo não for um Java
function versaoJava(exe){
  const r=spawnSync(exe,['-version'],{encoding:'utf8',timeout:8000}),m=/version "(\d+)(?:\.(\d+))?/.exec((r.stderr||'')+(r.stdout||''));
  return m?+(m[1]=='1'?m[2]:m[1]):0;
}
module.exports={PADRAO,ler,mudar,restaurar,janela,versaoJava};
