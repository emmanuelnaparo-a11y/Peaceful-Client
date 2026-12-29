"""Simulação em GUI 2 (não é o jogo), no mesmo desenho do video_etapa6.py. Uso: python3 video_etapa11b.py SAIDA"""
import base64,pathlib,subprocess,json,sys,math,shutil,tempfile
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True)
u=lambda p,m:f'data:{m};base64,'+base64.b64encode(p.read_bytes()).decode()
img={p.stem:u(p,'image/png') for p in (A/'textures/gui').glob('*.png')}; img['bg']=u(S/'src/img/fundo.png','image/png')
dots=[]
def dot(x,y,z,s,c,a):
    if s>0 and a>0: dots.append([x,y,z,s,int(min(1,c)*255),min(1,a)])
def line(x1,y1,z1,x2,y2,z2,s,c,a):
    n=math.ceil(math.dist((x1,y1,z1),(x2,y2,z2))/.07)+1
    for i in range(n+1): p=i/n; dot(x1+(x2-x1)*p,y1+(y2-y1)*p,z1+(z2-z1)*p,s,c,a)
env={k:getattr(math,k) for k in ('sin','cos','sqrt')}; env.update(PI=math.pi,dot=dot,line=line)
exec((S/'fx.py').read_text(),env)
JS=r'''const P={},c=document.getElementById('c').getContext('2d');
Promise.all([...Object.entries(I).map(([k,v])=>new Promise(r=>{const i=new Image;i.onload=r;i.src=v;P[k]=i})),document.fonts.load('9px m')]).then(()=>window.ok=1);
const box=(x,y,w,h,f,r=6)=>{c.fillStyle=f;c.beginPath();c.roundRect(x,y,w,h,Math.min(r,h/2));c.fill()};
const tx=(s,x,y,col='#f4f6f5',sz=9,al='left')=>{c.font=sz+'px m';c.fillStyle=col;c.textAlign=al;c.fillText(s,x,y)};
const T=document.createElement('canvas');T.width=T.height=96;const q=T.getContext('2d');
const ic=(n,x,y,s,col)=>{q.globalCompositeOperation='source-over';q.clearRect(0,0,96,96);q.drawImage(P[n],0,0,96,96);q.globalCompositeOperation='source-in';q.fillStyle=col;q.fillRect(0,0,96,96);c.drawImage(T,x,y,s,s)};
const X=282,Y=130;
function grid(){tx('Todos',X+40,Y+19,'#fff',10);tx('3 módulos ligados',X+40,Y+31,'#9aa09e');c.drawImage(P.logo,X+12,Y+10,20,20);box(X+238,Y+10,118,20,'#fff1',10);ic('search',X+244,Y+15,10,'#a9afad');tx('Buscar',X+258,Y+23,'#7c8280');
[['fps','FPS',1],['ping','Ping',1],['cps','CPS',1],['coords','Coordenadas'],['target','Target HUD'],['targetring','Target Ring'],['killfx','Kill Effect',1],['hitsound','Hit Sound'],['freelook','Freelook'],['zoom','Zoom'],['keys','Teclas'],['armor','Armadura']].forEach(([n,l,k],j)=>{const x=X+12+j%4*95,y=Y+46+Math.floor(j/4)*72;
box(x,y,87,64,k?'#ffffff1e':'#ffffff0c',10);box(x+30,y+6,26,26,k?'#f4f6f5':'#fff2',13);ic(n,x+35,y+11,16,k?'#0a0b0c':'#9aa09e');tx(l,x+43,y+43,k?'#fff':'#b4bab8',8,'center');box(x+7,y+49,20,10,k?'#f4f6f5':'#fff3',5);box(x+(k?18:8),y+50,8,8,k?'#0a0b0c':'#ccc',4);tx(k?'Ligado':'Desligado',x+31,y+57,k?'#fff':'#7c8280',7.5);ic('gear',x+71,y+49,10,'#9aa09e')})}
function kill(s){box(X+10,Y+9,22,22,'#fff1',11);tx('‹',X+21,Y+24,'#fff',14,'center');tx('Kill Effect',X+40,Y+19,'#fff',10);tx('Efeito no seu abate',X+40,Y+31,'#9aa09e');
const bx=X+12,by=Y+44,cx=X+198,g=by+74;box(bx,by,372,84,'#ffffff24',10);tx('Prévia',bx+8,by+13,'#7c8280');
c.save();c.beginPath();c.rect(bx,by,372,84);c.clip();
if(s.t<1){c.fillStyle='#808084';c.fillRect(cx-5,g-40,10,9);c.fillRect(cx-6,g-31,12,15);c.fillRect(cx-5,g-16,4,16);c.fillRect(cx+1,g-16,4,16)}
for(const [x,y,z,r,v,a] of s.dots){const px=cx+x*22,py=g+(z*.35-y)*22;const d=(R,al)=>{c.fillStyle=`rgba(${v},${v},${v},${al})`;c.beginPath();c.arc(px,py,R*22,0,7);c.fill()};d(r,a);if(v>127)d(r*2.2,a*.18)}
c.restore();
c.save();c.beginPath();c.rect(X+2,Y+132,392,102);c.clip();
const rows=(y,l,h)=>{box(X+12,y,372,h-3,'#ffffff0c',8);tx(l,X+22,y+12)};
let y=Y+134;tx('DO MÓDULO',X+14,y+16,'#7c8280');y+=22;
const chips=(y,list,sel,max)=>{c.font='9px m';const W=list.map(v=>c.measureText(v).width+14),tot=W.reduce((a,b)=>a+b);let pos=[],px,line=0;
if(tot<=260){px=X+378-tot;W.forEach(w=>{pos.push([px,w,0]);px+=w})}else{const left=X+20;px=left;line=1;W.forEach(w=>{if(px+w>X+378){px=left;line++}pos.push([px,w,line]);px+=w})}
return {pos,h:22+line*17,draw(){[...new Set(pos.map(p=>p[2]))].forEach(l=>{const r=pos.filter(p=>p[2]==l),e=r[r.length-1];box(r[0][0]-2,y+1+l*17,e[0]+e[1]-r[0][0]+4,17,'#0004',8)});
pos.forEach(([x,w,l],i)=>{if(i==sel)box(x,y+2+l*17,w,15,'#f4f6f5',7);tx(list[i],x+w/2,y+12.5+l*17,i==sel?'#0a0b0c':'#c3c8c6',9,'center')})}}};
for(const [l,list,sel] of [['Estilo',['abismo','raio','pétalas','buraco','almas','lâminas','galáxia','sortear','gelo','inferno','glitch'],s.sel],['Tamanho',['75%','100%','125%','150%'],1],['Duração',['normal','longa','curta'],0]]){const k=chips(y,list,sel);rows(y,l,k.h);k.draw();y+=k.h}
c.restore()}
window.step=s=>{c.setTransform(2,0,0,2,0,0);c.filter='blur(4px)';c.drawImage(P.bg,0,0,960,540);c.filter='none';box(0,0,960,540,'#0005',0);box(X,Y,396,240,'#0b0c0ed8',14);
box(X+364,Y+10,20,20,'#fff1',10);ic('close',X+369,Y+15,10,'#fff');s.kill?kill(s):grid();
const D=Y+246;box(299,D,362,36,'#0b0c0ee0',14);box(299+4+2*44,D+3,42,30,'#f4f6f5',10);
['todos','hud','pvp','jogo','visual','speed','armas','edit'].forEach((n,j)=>{const x=303+j*44+(j>5?4:0),col=j==2?'#0a0b0c':'#8e9492';ic(n,x+15,D+6,12,col);tx(['Todos','HUD','PvP','Jogo','Visual','FPS','Armas','Editar HUD'][j],x+21,D+28,col,7.5,'center')});
tx('Simulação · GUI 2 · não é o jogo',952,532,'#ddd',8,'right')};'''
html='<style>body{margin:0}@font-face{font-family:m;src:url(%s)}</style><canvas id=c width=1920 height=1080></canvas><script>const I=%s;%s</script>'%(u(A/'font/medium.ttf','font/ttf'),json.dumps(img),JS)
fr=pathlib.Path(tempfile.mkdtemp()); FPS=20
frames=[{'kill':False}]*int(1.5*FPS)
for sel,name,D in [(8,'gelo',3.2),(9,'inferno',2.6),(10,'glitch',2.6),(0,'abismo',3.6)]:
    for i in range(int(D*FPS)):
        t=i/FPS*(1.25 if name in('gelo','abismo') else 1.1); end=5 if name=='abismo' else 4
        dots.clear(); env[name](t,max(0,min(1,t*4,(end-t)*2))); frames.append({'kill':True,'sel':sel,'t':t,'dots':list(dots)})
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':1920,'height':1080}); g.set_content(html); g.wait_for_function('window.ok')
    for i,f in enumerate(frames):
        g.evaluate('s=>step(s)',f); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=90)
    b.close()
mp4=out/'etapa11-v2-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-vf','scale=960:-2','-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa11-v2-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 11</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
shutil.rmtree(fr)
