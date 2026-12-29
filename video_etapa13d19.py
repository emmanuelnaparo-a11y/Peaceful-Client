"""Simulação em GUI 2 (não é o jogo), tela de Teclas do Click GUI. Uso: python3 video_etapa13d19.py SAIDA"""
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
function grid(){tx('Todos',X+40,Y+19,'#fff',10);tx('3 módulos ligados',X+40,Y+31,'#9aa09e');c.drawImage(P.logo,X+12,Y+10,20,20);box(X+212,Y+10,118,20,'#fff1',10);ic('search',X+218,Y+15,10,'#a9afad');tx('Buscar',X+232,Y+23,'#7c8280');box(X+338,Y+10,20,20,'#fff1',10);ic('keys',X+342,Y+14,12,'#f4f6f5');
[['fps','FPS',1],['ping','Ping',1],['cps','CPS',1],['coords','Coordenadas'],['target','Target HUD'],['targetring','Target Ring'],['killfx','Kill Effect',1],['hitsound','Hit Sound'],['freelook','Freelook'],['zoom','Zoom'],['keys','Teclas'],['armor','Armadura']].forEach(([n,l,k],j)=>{const x=X+12+j%4*95,y=Y+46+Math.floor(j/4)*72;
box(x,y,87,64,k?'#ffffff1e':'#ffffff0c',10);box(x+30,y+6,26,26,k?'#f4f6f5':'#fff2',13);ic(n,x+35,y+11,16,k?'#0a0b0c':'#9aa09e');tx(l,x+43,y+43,k?'#fff':'#b4bab8',8,'center');box(x+7,y+49,20,10,k?'#f4f6f5':'#fff3',5);box(x+(k?18:8),y+50,8,8,k?'#0a0b0c':'#ccc',4);tx(k?'Ligado':'Desligado',x+31,y+57,k?'#fff':'#7c8280',7.5);ic('gear',x+71,y+49,10,'#9aa09e')})}
function keys(s){box(X+10,Y+9,22,22,'#fff1',11);tx('‹',X+21,Y+24,'#fff',14,'center');tx('Teclas',X+40,Y+19,'#fff',10);tx('Clique para trocar · Esc cancela',X+40,Y+31,'#9aa09e');
c.save();c.beginPath();c.rect(X,Y+44,396,190);c.clip();let y=Y+46-s.sc;
for(const r of s.rows){if(r[0]=='#')tx(r[1],X+14,y+16,'#7c8280');else if(r[0]=='?')tx('Novo atalho: botão direito no card do módulo',X+22,y+12,'#7c8280');else{box(X+12,y,372,19,s.hover==r[1]?'#ffffff20':'#ffffff0c',8);
if(r[0]=='r')tx(r[1],X+198,y+12.5,'#f4f6f5',9,'center');else{tx(r[1],X+22,y+12.5);if(r[3])tx(r[3],X+130,y+12.5,'#9aa09e');c.font='9px m';const w=c.measureText(r[2]).width+14;box(X+378-w,y+2,w,15,r[2]=='aperte uma tecla'?'#fff5':'#fff2',7);tx(r[2],X+378-w/2,y+12.5,'#f4f6f5',9,'center')}}y+=22}
c.restore()}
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
G='! também em: Controles do jogo'
keys={'Abrir menu':['Right Shift',''],'Zoom':['C',G],'Freelook':['Left Alt',''],'Waypoint':['B','']}
mods={'Kill Effect':['K','']}
def rows():
    return [['#','GERAL']]+[['k',n,*v] for n,v in keys.items()]+[['#','ATALHOS DE MÓDULO']]+[['k',n,*v] for n,v in mods.items()]+[['?'],['r',rest]]
rest='Restaurar padrão'; frames=[]; m=[700,420]; sc=0; hover=''
def add(sec,p=1,to=None,hit=False):
    global m
    n=max(1,round(sec*FPS)); a=m[:]
    for i in range(n):
        t=min(1,(i+1)/n*1.6); t=1-(1-t)**3
        if to: m=[a[0]+(to[0]-a[0])*t,a[1]+(to[1]-a[1])*t]
        frames.append({'p':p(i/n) if callable(p) else p,'rows':rows(),'sc':sc,'m':m,'hit':hit and i<3,'hover':hover})
ry=lambda i:Y+46+i*22+10-sc
btn=(X+348,Y+20)
add(1.2,0,btn); add(.25,0,hit=True)
add(.6,lambda t:1-(1-t)**3); add(1.3)
hover='Zoom'; add(.6,to=(X+368,ry(2))); keys['Zoom']=['aperte uma tecla','']; add(.9,hit=True)
keys['Zoom']=['V','']; add(1.2)
hover='Freelook'; add(.6,to=(X+368,ry(3))); keys['Freelook']=['aperte uma tecla','']; add(.8,hit=True)
keys['Freelook']=['K','! também em: Kill Effect']; mods['Kill Effect']=['K','! também em: Freelook']; add(1.6)
hover=rest
for i in range(8): sc=round((len(rows())*22-188)*(i+1)/8); add(1/FPS,to=(X+200,Y+223))
rest='Clique de novo para restaurar'; hover=rest; add(1.0,hit=True)
rest='Restaurar padrão'; hover=rest; keys.update({'Zoom':['C',G],'Freelook':['Left Alt','']}); mods.clear(); add(.4,hit=True)
for i in range(6): sc=round(max(0,len(rows())*22-188+22)*(1-(i+1)/6)); add(1/FPS)
sc=0; hover=''; add(1.0)
with sync_playwright() as pw:
    b=pw.chromium.launch(); g=b.new_page(viewport={'width':1920,'height':1080}); g.set_content(html); g.wait_for_function('window.ok')
    for i,f in enumerate(frames):
        g.evaluate('s=>step(s)',f); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=90)
    b.close()
mp4=out/'etapa13d19-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-vf','scale=960:-2','-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d19-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 13d.19</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
print(len(frames)/FPS,'s'); shutil.rmtree(fr)
