"""Simulação da etapa 6 no navegador (não é o jogo). Uso: python3 video_etapa6.py  -> saida/"""
import base64, pathlib, subprocess, json
from playwright.sync_api import sync_playwright
S = pathlib.Path(__file__).parent; A = S / 'mod/src/main/resources/assets/peaceful'
u = lambda p, m: f'data:{m};base64,' + base64.b64encode(p.read_bytes()).decode()
img = {p.stem: u(p, 'image/png') for p in (A / 'textures/gui').glob('*.png')}
img['bg'] = u(S / 'src/img/fundo.png', 'image/png')
html = '''<style>body{margin:0}@font-face{font-family:m;src:url(%s)}</style><canvas id=c width=1920 height=1080></canvas><script>
const I=%s,P={},c=document.getElementById('c').getContext('2d');
const ready=Promise.all([...Object.entries(I).map(([k,v])=>new Promise(r=>{const i=new Image;i.onload=r;i.src=v;P[k]=i})),document.fonts.load('9px m')]).then(()=>window.ok=1);
const box=(x,y,w,h,f,r=6)=>{c.fillStyle=f;c.beginPath();c.roundRect(x,y,w,h,r);c.fill()};
const tx=(s,x,y,col='#f4f6f5',sz=9,al='left')=>{c.font=sz+'px m';c.fillStyle=col;c.textAlign=al;c.fillText(s,x,y)};
const hud=(x,y,s)=>{c.font='9px m';box(x,y,c.measureText(s).width+12,15,'#08090b90',2);tx(s,x+6,y+11)};
const M=['fps','ping','cps','coords','clock','date','memory','server','players','waypoints','keys','reach','armor','potions','target','zoom'],N=['FPS','Ping','CPS','Coordenadas','Relógio','Data','Memória','Servidor','Jogadores','Waypoints','Teclas','Distância','Armadura','Poções','Target HUD','Zoom'];
const T=document.createElement('canvas');T.width=T.height=96;const q=T.getContext('2d');
const ic=(n,x,y,s,col)=>{q.globalCompositeOperation='source-over';q.clearRect(0,0,96,96);q.drawImage(P[n],0,0,96,96);q.globalCompositeOperation='source-in';q.fillStyle=col;q.fillRect(0,0,96,96);c.drawImage(T,x,y,s,s)};
const e=t=>1-Math.pow(1-Math.min(1,Math.max(0,t)),3),ct=(s,x,y,col,z=8)=>tx(s,x,y,col,z,'center'),mix=(a,b,t)=>'rgb('+a.map((v,i)=>v+(b[i]-v)*t)+')';
const bk=x=>{x=Math.min(1,Math.max(0,x))-1;return 1+x*x*(2.4*x+1.4)};
window.step=T0=>{c.setTransform(2,0,0,2,0,0);
const slow=T0>2.6,age=slow?(T0-3.1)*1000/3.5:(T0-.6)*1000,on=age>0,dim=e(age/260);
c.filter='blur('+(4*dim)+'px)';c.drawImage(P.bg,0,0,960,540);c.filter='none';c.globalAlpha=1;hud(4,4,'FPS  144');hud(4,22,'Ping  32 ms');
if(on){const grow=e(age/220),tall=bk((age-110)/320),body=e((age-230)/200),X=282,Y=130;
c.globalAlpha=dim;box(0,0,960,540,'#0005',0);c.globalAlpha=1;
const pw=40+356*grow,ph=Math.max(4,4+236*tall),px=X+(396-pw)/2,py=Y+(240-ph)/2;box(px,py,pw,ph,'#0b0c0ed8',Math.min(14,ph/2));
if(age>330&&age<760){const t=(age-330)/430,sx=X+14+t*306,g=c.createLinearGradient(sx,0,sx+60,0);g.addColorStop(0,'#fff0');g.addColorStop(.5,'rgba(255,255,255,'+Math.sin(Math.PI*t)+')');g.addColorStop(1,'#fff0');c.fillStyle=g;c.fillRect(sx,py,60,1)}
c.globalAlpha=body;c.drawImage(P.logo,X+12,Y+10,20,20);tx('Todos',X+40,Y+19,'#fff',10);tx('3 módulos ligados',X+40,Y+31,'#9aa09e');box(X+238,Y+10,118,20,'#fff1',10);tx('Buscar',X+258,Y+23,'#888');box(X+364,Y+10,20,20,'#fff1',10);ic('close',X+369,Y+15,10,'#fff');
c.save();c.beginPath();c.rect(X+2,Y+42,392,192);c.clip();
M.forEach((n,j)=>{const since=age-260-Math.min(j%%4+Math.floor(j/4),6)*45,a=e(since/220),cx=X+12+j%%4*95,cy=Y+46+Math.floor(j/4)*72+(1-bk(since/340))*16,k=j<3;c.globalAlpha=body*a;
box(cx,cy,87,64,k?'#ffffff1e':'#ffffff0c',10);box(cx+30,cy+6,26,26,k?'#f4f6f5':'#fff2',13);ic(n,cx+35,cy+11,16,k?'#0a0b0c':'#9aa09e');ct(N[j],cx+43,cy+43,k?'#fff':'#b4bab8');box(cx+7,cy+49,20,10,k?'#f4f6f5':'#fff3',5);box(cx+(k?18:8),cy+50,8,8,k?'#0a0b0c':'#ccc',4);tx(k?'Ligado':'Desligado',cx+31,cy+57,k?'#fff':'#7c8280',7.5);ic('gear',cx+71,cy+49,10,'#9aa09e')});c.restore();
const rise=bk((age-220)/380),D=Y+246+(1-rise)*36;c.globalAlpha=Math.min(1,Math.max(0,rise));box(324,D,312,36,'#0b0c0ee0',14);box(328,D+3,48,30,'#f4f6f5',10);
['todos','hud','pvp','jogo','edit','discord'].forEach((n,j)=>{const x=328+j*50+(j>3?4:0),col=j?'#aab':'#000',l=(1-bk((age-300-j*45)/280))*8;ic(n,x+18,D+6+l,12,col);ct(['Todos','HUD','PvP','Jogo','Editar HUD','Discord'][j],x+24,D+28+l,col,7)})}
c.globalAlpha=1;if(age<250){box(420,430,120,24,age>-120?'#f4f6f5':'#000a',8);ct('Shift direito',480,446,age>-120?'#000':'#fff',10)}
tx(slow?'Câmera lenta (3,5x)':'Velocidade real',4,522,'#fff',9);tx('Simulação · 1920x1080, interface escala 2 · não é o jogo',4,536,'#ddd',8)};
</script>''' % (u(A / 'font/medium.ttf', 'font/ttf'), json.dumps(img))
out = S / 'saida'; (out / 'fr').mkdir(parents=True, exist_ok=True)
with sync_playwright() as p:
    b = p.chromium.launch(); g = b.new_page(viewport={'width': 1920, 'height': 1080}); g.set_content(html); g.wait_for_function('window.ok')
    for i in range(150):
        g.evaluate('t=>step(t)', i / 20); g.screenshot(path=str(out / f'fr/{i:04}.jpg'), type='jpeg', quality=85)
    b.close()
mp4 = out / 'etapa6-video.mp4'
subprocess.run(['ffmpeg', '-v', 'error', '-y', '-framerate', '20', '-i', str(out / 'fr/%04d.jpg'), '-vf', 'scale=1280:-2', '-c:v', 'libx264', '-crf', '27', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', str(mp4)], check=True)
(out / 'etapa6-video.html').write_text(f'<!doctype html><meta charset=utf-8><title>Etapa 6</title><body style="margin:0;background:#000"><video src="{u(mp4,"video/mp4")}" autoplay loop muted controls style="width:100vw;height:100vh"></video>')
