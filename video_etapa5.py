import base64,pathlib,subprocess,os
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent;A=S/'mod/src/main/resources/assets/peaceful'
u=lambda p,m:f'data:{m};base64,'+base64.b64encode(p.read_bytes()).decode()
img={p.stem:u(p,'image/png') for p in (A/'textures/gui').glob('*.png')}
img['bg']=u(S/'src/img/fundo.png','image/png')
import json
html='''<canvas id=c width=1280 height=720></canvas><style>body{margin:0;background:#000}@font-face{font-family:m;src:url(%s)}@font-face{font-family:s;src:url(%s)}</style><script>
const I=%s,c=document.getElementById('c').getContext('2d'),P={};
window.ready=Promise.all([...Object.entries(I).map(([k,v])=>new Promise(r=>{const i=new Image;i.onload=r;i.src=v;P[k]=i})),document.fonts.load('8px m'),document.fonts.load('8px s')]);
const M=[['fps','FPS','HUD','Quadros por segundo',1],['ping','Ping','HUD','Latência do servidor',1],['coords','Coordenadas','HUD','Sua posição X Y Z',0],['clock','Relógio','HUD','Hora do computador',0],['sprint','Auto Sprint','Jogo','Corre sem segurar a tecla',0]];
const TABS=['Todos','HUD','Jogo'],x=96,w=448;let y=37,h=238,on,k,tab,q,tabY,focus,last;
const reset=()=>{on=M.map(m=>m[4]);k=[...on];tab='Todos';q='';tabY=y+52;focus=0;last=0};reset();
const col=a=>`rgba(${a>>16&255},${a>>8&255},${a&255},${(a>>>24)/255})`;
function rr(a,b,W,H,r,color,line){c.beginPath();c.roundRect(a+(line?.25:0),b+(line?.25:0),W-(line?.5:0),H-(line?.5:0),r);if(line){c.strokeStyle=col(color);c.lineWidth=.5;c.stroke()}else{c.fillStyle=col(color);c.fill()}}
function tx(s,a,b,color,f='m',size=8){c.font=size+'px '+f;c.fillStyle=col(color);c.fillText(s,a,b+7)}
const ctr=(s,a,b,color)=>{c.font='8px m';tx(s,a-c.measureText(s).width/2,b,color)};
const t2=document.createElement('canvas');t2.width=t2.height=128;const tc=t2.getContext('2d');
function icon(n,a,b,s,color){tc.clearRect(0,0,128,128);tc.globalCompositeOperation='source-over';tc.drawImage(P[n],0,0,128,128);if(n!='logo'){tc.globalCompositeOperation='source-in';tc.fillStyle=col(color);tc.fillRect(0,0,128,128)}c.drawImage(t2,a,b,s,s)}
const mix=(a,b,t)=>{let o=0;for(let s=0;s<32;s+=8){const p=a>>>s&255,r=b>>>s&255;o+=Math.round(p+(r-p)*t)*2**s}return o};
const hud={fps:'FPS  144',ping:'Ping  32 ms',coords:'XYZ  128 64 -512',clock:'21:40'};let pos,size,pick,edit,opt;
const rs=()=>{reset();y=37;h=238;tabY=x+92;pos={fps:[10,8],ping:[10,26],coords:[10,44],clock:[596,8]};size=100;pick=-1;edit=0;opt=[1,1,1]};
const items=['Todos','HUD','Jogo','Editar HUD','Discord'],ic=['todos','hud','jogo','edit','discord'];
const ix=i=>x+(w-276)/2+4+i*53+(i>2?6:0);
const vis=()=>M.map((m,i)=>i).filter(i=>tab=='Todos'||M[i][2]==tab);
function drawHud(){M.forEach((m,i)=>{if(!on[i]||!hud[m[0]])return;const z=m[0]=='fps'?size/100:1,[a,b]=pos[m[0]];let s=hud[m[0]];if(i==0&&!opt[2])s='144';c.font='8px m';const W=c.measureText(s).width+12;c.save();c.translate(a,b);c.scale(z,z);if(i||opt[1])rr(0,0,W,15,2,0x8008090B);tx(s,6,3,0xFFF4F6F5);c.restore();if(edit){c.strokeStyle='#fff9';c.lineWidth=.5;c.strokeRect(a-1,b-1,W*z+2,15*z+2)}})}
window.frame=(t,mx,my)=>{const st=1-Math.exp(-(t-last)/.045);last=t;const f=1;
c.setTransform(2,0,0,2,0,0);c.filter=edit?'none':'blur(6px)';c.drawImage(P.bg,0,0,640,360);c.filter='none';c.fillStyle=col(edit?0x60000000:0x40000000);c.fillRect(0,0,640,360);
if(edit){if(pos.clock[0]==308){c.fillStyle='#fff8';c.fillRect(320,0,1,360)}drawHud();ctr('Arraste para mover, role para mudar o tamanho, Ctrl+Z desfaz',320,316,0xFFF4F6F5);[[236,'Restaurar'],[324,'Concluir']].forEach(([a,n])=>{rr(a,330,80,20,4,0xCC08090B);rr(a,330,80,20,4,0x66FFFFFF,1);ctr(n,a+40,336,0xFFF4F6F5)})}else{
drawHud();rr(x,y,w,h,14,0x9E08090B);rr(x,y,w,h,14,0x2EFFFFFF,1);icon('logo',x+12,y+11,22,0xFFFFFFFF);tx(tab,x+42,y+15,0xFFF4F6F5,'s',12.75);
rr(x+w-158,y+12,118,20,10,0x14FFFFFF);icon('search',x+w-152,y+17,10,0xFFA9AFAD);tx('Buscar',x+w-138,y+18,0xFF7C8280);rr(x+w-32,y+12,20,20,10,0x14FFFFFF);icon('close',x+w-27,y+17,10,0xFFF4F6F5);
const dy=y+h+6;rr(x+(w-276)/2,dy,276,42,14,0xB008090B);rr(x+(w-276)/2,dy,276,42,14,0x2EFFFFFF,1);tabY+=(ix(TABS.indexOf(tab))-tabY)*st;rr(tabY,dy+4,50,34,10,0xFFF4F6F5);c.fillStyle='#fff3';c.fillRect(ix(3)-5,dy+10,1,22);
items.forEach((n,i)=>{const cl=n==tab?0xFF0A0B0C:0xFFC3C8C6;icon(ic[i],ix(i)+19,dy+8,12,cl);ctr(n,ix(i)+25,dy+24,cl)});
const gw=w-24-(pick<0?0:136),n3=gw>=330?3:2,cw=(gw-8*(n3-1))/n3;c.save();c.beginPath();c.rect(x,y+42,w,h-66);c.clip();
vis().forEach((i,n)=>{const m=M[i],a=x+12+(n%%n3)*(cw+8),b=y+44+Math.floor(n/n3)*88,o=on[i];k[i]+=(o-k[i])*st;const v=k[i];
rr(a,b,cw,80,10,o?0x1AFFFFFF:0x0DFFFFFF);rr(a,b,cw,80,10,o?0xB3FFFFFF:0x1FFFFFFF,1);icon(m[0],a+9,b+9,18,o?0xFFFFFFFF:0xFF7C8280);rr(a+cw-35,b+11,26,14,7,mix(0x33FFFFFF,0xFFF4F6F5,v));rr(a+cw-33+v*12,b+13,10,10,5,mix(0xFFC3C8C6,0xFF0A0B0C,v));tx(m[1],a+9,b+38,o?0xFFFFFFFF:0xFFC3C8C6,'s',8.5);tx(m[3],a+9,b+52,0xFF969C9A,'m',7.5)});c.restore();
if(pick>=0){const sx=x+w-136;rr(sx,y+44,128,h-52,10,0x14FFFFFF);tx('FPS',sx+10,y+54,0xFFF4F6F5,'s');['Tamanho: '+size+'%%','Fundo: '+(opt[1]?'sim':'não'),'Rótulo: '+(opt[2]?'sim':'não')].forEach((s,i)=>{rr(sx+6,y+70+i*22,116,18,7,0x14FFFFFF);tx(s,sx+13,y+75+i*22,0xFFF4F6F5)})}
tx(on.filter(Boolean).length+' de 5 ligados  |  botão direito: ajustes',x+12,y+h-16,0xFF7C8280)}
c.globalAlpha=.7;tx('Simulação no navegador, não é o jogo',6,348,0xFFFFFFFF,'m',7);c.globalAlpha=1;
c.beginPath();[[0,0],[0,11],[3,8.5],[5,13],[7,12],[5,8],[8.5,8]].forEach(p=>c.lineTo(mx+p[0],my+p[1]));c.closePath();c.fillStyle='#fff';c.strokeStyle='#000';c.lineWidth=.8;c.fill();c.stroke()};
</script>'''%(u(A/'font/medium.ttf','font/ttf'),u(A/'font/semi.ttf','font/ttf'),json.dumps(img))
K=[(0,520,340,''),(1.2,230,120,'on[2]^=1'),(2.3,162,120,'pick=0'),(3.4,510,116,'size=125'),(4.3,510,138,'opt[1]=0'),(5,510,138,'opt[1]=1'),(6,217,295,"tab='HUD';pick=-1"),(7,270,295,"tab='Jogo'"),(8,164,295,"tab='Todos'"),(9,339,295,'edit=1'),(10,620,14,''),(11.6,320,14,''),(12.6,40,50,''),(14,220,150,''),(15,364,340,'edit=0'),(16.5,480,330,'')]
drag={11:'clock',13:'coords'}
js='''const K=%s,D=%s;let n=0;window.step=t=>{while(n<K.length-1&&t>=K[n+1][0]){n++;eval(K[n][3])}const p=K[n],q=K[Math.min(n+1,K.length-1)],d=q[0]-p[0]||1,m=Math.min(d,.8),e=Math.min(1,Math.max(0,(t-p[0]-(d-m))/m)),s=e*e*(3-2*e),X=p[1]+(q[1]-p[1])*s,Y=p[2]+(q[2]-p[2])*s,g=D[n];if(g)pos[g]=g=='clock'?[X-12,Y-6]:[X-30,Y-6];frame(t,X,Y)};ready.then(()=>{rs();window.ok=1})'''%(json.dumps(K),json.dumps(drag))
html='<!doctype html><meta charset=utf-8><title>Peaceful · Etapa 5</title>'+html+'<style>canvas{width:100vw;height:100vh;object-fit:contain}</style><script>'+js+'</script>'
out=pathlib.Path('saida');out.mkdir(exist_ok=True)
play="<script>ready.then(()=>{let t0;(function go(now){t0??=now;let t=(now-t0)/1000;if(t>17){t0=now;t=0;n=0;rs()}step(t);requestAnimationFrame(go)})(performance.now())})</script>"
(out/'etapa5-video.html').write_text(html+play)
os.makedirs('saida/fr',exist_ok=True)
with sync_playwright() as p:
    b=p.chromium.launch();g=b.new_page(viewport={'width':1280,'height':720});g.set_content(html);g.wait_for_function('window.ok')
    for i in range(510):
        g.evaluate('t=>step(t)',i/30);g.screenshot(path=f'saida/fr/{i:04}.jpg',quality=92,type='jpeg')
    b.close()
subprocess.run('ffmpeg -v error -y -framerate 30 -i saida/fr/%04d.jpg -c:v libx264 -crf 21 -pix_fmt yuv420p -movflags +faststart saida/etapa5-video.mp4',shell=True,check=True)
