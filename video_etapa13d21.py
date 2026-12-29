"""Simulação em GUI 2 (não é o jogo), tela de Perfis do Click GUI. Uso: python3 video_etapa13d21.py SAIDA"""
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
function grid(){tx('Todos',X+40,Y+19,'#fff',10);tx('3 módulos ligados',X+40,Y+31,'#9aa09e');c.drawImage(P.logo,X+12,Y+10,20,20);box(X+186,Y+10,118,20,'#fff1',10);ic('search',X+192,Y+15,10,'#a9afad');tx('Buscar',X+206,Y+23,'#7c8280');box(X+312,Y+10,20,20,'#fff1',10);ic('perfis',X+316,Y+14,12,'#f4f6f5');box(X+338,Y+10,20,20,'#fff1',10);ic('keys',X+342,Y+14,12,'#f4f6f5');
[['fps','FPS',1],['ping','Ping',1],['cps','CPS',1],['coords','Coordenadas'],['target','Target HUD'],['targetring','Target Ring'],['killfx','Kill Effect',1],['hitsound','Hit Sound'],['freelook','Freelook'],['zoom','Zoom'],['keys','Teclas'],['armor','Armadura']].forEach(([n,l,k],j)=>{const x=X+12+j%4*95,y=Y+46+Math.floor(j/4)*72;
box(x,y,87,64,k?'#ffffff1e':'#ffffff0c',10);box(x+30,y+6,26,26,k?'#f4f6f5':'#fff2',13);ic(n,x+35,y+11,16,k?'#0a0b0c':'#9aa09e');tx(l,x+43,y+43,k?'#fff':'#b4bab8',8,'center');box(x+7,y+49,20,10,k?'#f4f6f5':'#fff3',5);box(x+(k?18:8),y+50,8,8,k?'#0a0b0c':'#ccc',4);tx(k?'Ligado':'Desligado',x+31,y+57,k?'#fff':'#7c8280',7.5);ic('gear',x+71,y+49,10,'#9aa09e')})}
function chip(l,x,y,w){box(x,y,w,15,'#fff2',7);tx(l,x+w/2,y+11,'#f4f6f5',9,'center')}
function keys(s){box(X+10,Y+9,22,22,'#fff1',11);tx('‹',X+21,Y+24,'#fff',14,'center');tx('Perfis',X+40,Y+19,'#fff',10);tx(s.note||'Salve, use e compartilhe por código',X+40,Y+31,s.note?'#f4f6f5':'#9aa09e');
let y=Y+46;box(X+12,y,190,19,s.focus?'#ffffff2e':'#fff2',8);tx(s.name||(s.focus?'':'Nome do perfil'),X+22,y+12.5,s.name?'#f4f6f5':'#7c8280');if(s.focus){c.font='9px m';c.fillStyle='#fff';c.fillRect(X+23+c.measureText(s.name).width,y+4,1,11)}
chip('Salvar atual',X+208,y+2,72);chip('Colar código',X+284,y+2,72);y+=28;
if(!s.list.length)tx('Nenhum perfil salvo ainda',X+198,y+32,'#7c8280',9,'center');
for(const n of s.list){box(X+12,y,372,19,'#ffffff0c',8);tx(n,X+22,y+12.5);chip(s.del==n?'Certeza?':'Apagar',X+326,y+2,52);chip('Código',X+274,y+2,48);chip('Atualizar',X+216,y+2,54);chip('Usar',X+172,y+2,40);y+=22}}
window.step=s=>{c.setTransform(2,0,0,2,0,0);c.filter='blur(4px)';c.drawImage(P.bg,0,0,960,540);c.filter='none';box(0,0,960,540,'#0005',0);box(X,Y,396,240,'#0b0c0ed8',14);
box(X+364,Y+10,20,20,'#fff1',10);ic('close',X+369,Y+15,10,'#fff');
if(s.p<1){c.save();c.beginPath();c.rect(X+2,s.p?Y+42:Y,s.p?392:396,s.p?192:240);c.clip();c.translate(-s.p*396,0);grid();c.restore()}
if(s.p==0){}else{c.save();c.beginPath();c.rect(X,Y,396,240);c.clip();c.translate((1-s.p)*396,0);keys(s);c.restore()}
const D=Y+246;box(299,D,362,36,'#0b0c0ee0',14);box(302,D+3,42,30,'#f4f6f5',10);
['todos','hud','pvp','jogo','visual','speed','armas','edit'].forEach((n,j)=>{const x=303+j*44+(j>5?4:0),col=j==0?'#0a0b0c':'#8e9492';ic(n,x+15,D+6,12,col);tx(['Todos','HUD','PvP','Jogo','Visual','FPS','Armas','Editar HUD'][j],x+21,D+28,col,7.5,'center')});
const [mx,my]=s.m;c.fillStyle='#fff';c.strokeStyle='#000';c.beginPath();c.moveTo(mx,my);c.lineTo(mx,my+12);c.lineTo(mx+3,my+9);c.lineTo(mx+6,my+14);c.lineTo(mx+8,my+13);c.lineTo(mx+5,my+8);c.lineTo(mx+9,my+8);c.closePath();c.fill();c.stroke();
if(s.hit)box(mx-6,my-6,12,12,'#fff6',6);
tx('Simulação · GUI 2 · não é o jogo',952,532,'#ddd',8,'right')};'''
html='<style>body{margin:0}@font-face{font-family:m;src:url(%s)}</style><canvas id=c width=1920 height=1080></canvas><script>const I=%s;%s</script>'%(u(A/'font/medium.ttf','font/ttf'),json.dumps(img),JS)
fr=pathlib.Path(tempfile.mkdtemp()); FPS=15; X,Y=282,130
st={'name':'','focus':False,'note':'','list':[],'del':''}; frames=[]; m=[700,420]
def add(sec,p=1,to=None,hit=False):
    global m
    n=max(1,round(sec*FPS)); a=m[:]
    for i in range(n):
        t=min(1,(i+1)/n*1.6); t=1-(1-t)**3
        if to: m=[a[0]+(to[0]-a[0])*t,a[1]+(to[1]-a[1])*t]
        frames.append({'p':p(i/n) if callable(p) else p,'m':m,'hit':hit and i<3,**st,'list':list(st['list'])})
def click(x,y,wait=.5): add(.55,to=(X+x,Y+y)); add(wait,hit=True)
btn=(X+322,Y+20)
st['list']=['PvP']
add(.8,0,btn); add(.25,0,hit=True); add(.6,lambda t:1-(1-t)**3); add(.6)
st['note']=''; add(.6,to=(X+298,Y+84)); st['note']='Código copiado, é só colar e mandar'; add(2.2,hit=True)
st['note']=''; st['focus']=True; click(120,56,.15)
for i in range(8): st['name']='Do amigo'[:i+1]; add(.1)
st['focus']=False; add(.6,to=(X+320,Y+56)); st['list']=['Do amigo','PvP']; st['note']='Recebido: toque em Usar no Do amigo'; st['name']=''; add(2.3,hit=True)
add(.7,to=(X+192,Y+84)); st['note']='Aplicado'; add(2.0,hit=True)
with sync_playwright() as pw:
    b=pw.chromium.launch(); g=b.new_page(viewport={'width':1920,'height':1080}); g.set_content(html); g.wait_for_function('window.ok')
    for i,f in enumerate(frames):
        g.evaluate('s=>step(s)',f); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=90)
    b.close()
mp4=out/'etapa13d21-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-vf','scale=960:-2','-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d21-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 13d.21</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
print(len(frames)/FPS,'s'); shutil.rmtree(fr)
