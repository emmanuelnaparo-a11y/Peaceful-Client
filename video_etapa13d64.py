"""Simulação em GUI 2 (não é o jogo): os 5 módulos da 13d.64. Uso: python3 video_etapa13d64.py SAIDA"""
import base64,pathlib,subprocess,json,sys,math,shutil,tempfile
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True)
u=lambda p,m:f'data:{m};base64,'+base64.b64encode(p.read_bytes()).decode()
img={p.stem:u(p,'image/png') for p in (A/'textures/gui').glob('*.png')}; img['bg']=u(S/'src/img/fundo.png','image/png')
JS=r'''const P={},c=document.getElementById('c').getContext('2d');
Promise.all([...Object.entries(I).map(([k,v])=>new Promise(r=>{const i=new Image;i.onload=r;i.src=v;P[k]=i})),document.fonts.load('9px m')]).then(()=>window.ok=1);
const box=(x,y,w,h,f,r=6)=>{c.fillStyle=f;c.beginPath();c.roundRect(x,y,w,h,Math.min(r,h/2));c.fill()};
const tx=(s,x,y,col='#f4f6f5',sz=9,al='left')=>{c.font=sz+'px m';c.fillStyle=col;c.textAlign=al;c.fillText(s,x,y)};
const T=document.createElement('canvas');T.width=T.height=96;const q=T.getContext('2d');
const ic=(n,x,y,s,col)=>{q.globalCompositeOperation='source-over';q.clearRect(0,0,96,96);q.drawImage(P[n],0,0,96,96);q.globalCompositeOperation='source-in';q.fillStyle=col;q.fillRect(0,0,96,96);c.drawImage(T,x,y,s,s)};
const X=282,Y=130;
const ease=t=>{t=Math.max(0,Math.min(1,t));return 1-(1-t)**3};
const CARDS=[['speed','Velocidade'],['gametime','Hora no jogo'],['items','Contador de itens'],['combo','Combo'],['poptweaks','Pop Tweaks'],['fps','FPS',1],['ping','Ping',1],['cps','CPS',1],['coords','Coordenadas'],['target','Target HUD'],['keys','Teclas'],['armor','Armadura']];
function gui(t){const o=ease(t/.6);c.save();c.globalAlpha=o;c.translate(480,250);c.scale(.9+.1*o,.9+.1*o);c.translate(-480,-250);
box(X,Y,396,240,'#0b0c0ed8',14);c.drawImage(P.logo,X+12,Y+10,20,20);tx('Todos',X+40,Y+19,'#fff',10);tx('68 módulos',X+40,Y+31,'#9aa09e');box(X+238,Y+10,118,20,'#fff1',10);ic('search',X+244,Y+15,10,'#a9afad');tx('Buscar',X+258,Y+23,'#7c8280');box(X+364,Y+10,20,20,'#fff1',10);ic('close',X+369,Y+15,10,'#fff');
CARDS.forEach(([n,l,was],j)=>{const k=was||(j<5&&t>1.4+j*.45),a=ease((t-.15-(j%4+Math.floor(j/4))*.07)/.4),x=X+12+j%4*95,y=Y+46+Math.floor(j/4)*64+(1-a)*14;c.globalAlpha=o*a;
box(x,y,87,58,k?'#ffffff1e':'#ffffff0c',10);box(x+31,y+4,24,24,k?'#f4f6f5':'#fff2',12);ic(n,x+35,y+8,16,k?'#0a0b0c':'#9aa09e');tx(l,x+43,y+39,k?'#fff':'#b4bab8',8,'center');box(x+7,y+44,20,10,k?'#f4f6f5':'#fff3',5);box(x+(k?18:8),y+45,8,8,k?'#0a0b0c':'#ccc',4);tx(k?'Ligado':'Desligado',x+31,y+52,k?'#fff':'#7c8280',7.5);ic('gear',x+71,y+44,10,'#9aa09e')});c.globalAlpha=o;
const D=Y+246+(1-ease((t-.1)/.6))*30;box(299,D,362,36,'#0b0c0ee0',14);box(303,D+3,42,30,'#f4f6f5',10);
['todos','hud','pvp','jogo','visual','speed','armas','edit'].forEach((n,j)=>{const x=303+j*44+(j>5?4:0),col=j==0?'#0a0b0c':'#8e9492';ic(n,x+15,D+6,12,col);tx(['Todos','HUD','PvP','Jogo','Visual','FPS','Armas','Editar HUD'][j],x+21,D+28,col,7.5,'center')});c.restore()}
function cap(x,y,s,a,right){c.font='9px m';const w=c.measureText(s).width+14,e=ease(a/.25);c.globalAlpha=e;const px=(right?x-w:x)+(right?1:-1)*(1-e)*24;box(px,y,w,15,'#08090b90',8);tx(s,px+7,y+11);c.globalAlpha=1}
function totem(cx,cy,s,t){c.save();c.translate(cx,cy+Math.sin(t*5)*6);c.scale(s*(.75+.25*Math.abs(Math.cos(t*4))),s);box(-34,-78,68,56,'#e9ebea',14);box(-72,-18,144,30,'#c9cdcb',14);box(-38,14,76,66,'#e9ebea',14);box(-20,-58,12,10,'#2a2d2f',4);box(8,-58,12,10,'#2a2d2f',4);c.restore()}
function game(t){const tweak=t>3.4;
cap(8,8,'Velocidade  '+(t<1?(t*5.6).toFixed(1):'5,6'.replace(',','.'))+' b/s',t-.1);cap(952,8,'Dia 12  14:3'+Math.floor(t%10),t-.3,1);
if(t>1.2)cap(452,372,'Combo  '+Math.min(9,1+Math.floor((t-1.2)/.45)),t-1.2);
[['8',0],['12',1],['64',2]].forEach(([n,j])=>{const e=ease((t-.5-j*.1)/.25),y=280+j*19;c.globalAlpha=e;box(8-(1-e)*24,y,44,18,'#08090b90',7);const x=12-(1-e)*24;
if(j==0)ic('poptweaks',x+1,y+2,14,'#fff');if(j==1){box(x+2,y+3,12,12,'#d7dad9',6);box(x+7,y+1,2,4,'#fff',1)}if(j==2){box(x+3,y+3,11,11,'#8e9492',6);box(x+6,y+6,5,5,'#1b1d1f',3)}tx(n,x+22,y+13);c.globalAlpha=1});
if((t>.9&&t<3)||(t>3.9&&t<6.4)){const u=tweak?t-3.9:t-.9,cx=tweak?480+.6*480:480;totem(cx,270,(tweak?.5:1)*ease(u/.3),u)}
box(350,500,260,24,'#08090ba0',12);tx(tweak?'Pop Tweaks: tamanho 50%, posição direita':'Pop Tweaks desligado',480,516,'#fff',9,'center')}
window.step=s=>{c.setTransform(1,0,0,1,0,0);c.filter=s.m=='gui'?'blur(3px)':'none';c.drawImage(P.bg,0,0,960,540);c.filter='none';box(0,0,960,540,s.m=='gui'?'#0006':'#0002',0);s.m=='gui'?gui(s.t):game(s.t);
tx('Simulação · GUI 2 · não é o jogo',952,532,'#ddd',8,'right')};'''
html='<style>body{margin:0}@font-face{font-family:m;src:url(%s)}</style><canvas id=c width=960 height=540></canvas><script>const I=%s;%s</script>'%(u(A/'font/medium.ttf','font/ttf'),json.dumps(img),JS)
fr=pathlib.Path(tempfile.mkdtemp()); FPS=20
frames=[{'m':'gui','t':i/FPS} for i in range(int(5*FPS))]+[{'m':'game','t':i/FPS} for i in range(int(6.8*FPS))]
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.set_content(html); g.wait_for_function('window.ok')
    for i,f in enumerate(frames):
        g.evaluate('s=>step(s)',f); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=92)
    b.close()
mp4=out/'etapa13d64-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d64-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 13d.64</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
for n,i in (('a',80),('b',140),('c',210)): shutil.copy(fr/f'{i:04}.jpg',out/f'q_{n}.jpg')
shutil.rmtree(fr)
