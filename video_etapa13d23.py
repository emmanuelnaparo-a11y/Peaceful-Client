"""Simulação em GUI 2 (não é o jogo), editor de HUD e opacidade do Click GUI. Uso: python3 video_etapa13d23.py SAIDA"""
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
function chips(y,label,list,sel){box(X+12,y,372,19,'#ffffff0c',8);tx(label,X+22,y+12.5);c.font='9px m';const W=list.map(v=>c.measureText(v).width+14);let x=X+378-W.reduce((a,b)=>a+b);box(x-2,y+1,X+380-x,17,'#0004',8);list.forEach((v,i)=>{if(i==sel)box(x,y+2,W[i],15,'#f4f6f5',7);tx(v,x+W[i]/2,y+12.5,i==sel?'#0a0b0c':'#c3c8c6',9,'center');x+=W[i]})}
function editor(s){box(0,0,960,540,'#0006',0);const r=(b,t,on)=>{box(b[0],b[1],b[2],b[3],'#fff3',0);c.strokeStyle=on?'#fff':'#fff6';c.lineWidth=1;c.strokeRect(b[0]+.5,b[1]+.5,b[2]-1,b[3]-1);tx(t,b[0]+b[2]/2,b[1]+b[3]/2+3,'#f4f6f5',9,'center')};
r([4,4,48,16],'60 FPS');s.boxes.forEach((b,i)=>r(b,['Placar','Barra de chefe','Efeitos'][i],s.held==i));
tx('Arraste para mover, role para mudar o tamanho, Ctrl+Z desfaz',480,504,'#f4f6f5',9,'center');for(const [l,x] of [['Restaurar',396],['Concluir',484]]){box(x,510,80,20,'#000b',3);tx(l,x+40,523,'#fff',9,'center')}}
function gui(s){const a=[.75,.9,1,.55][s.op];box(0,0,960,540,['#0005','#0009','#0002'][s.dim],0);box(X,Y,396,240,`rgba(11,12,14,${a})`,14);box(X+364,Y+10,20,20,'#fff1',10);ic('close',X+369,Y+15,10,'#fff');
box(X+10,Y+9,22,22,'#fff1',11);tx('‹',X+21,Y+24,'#fff',14,'center');tx('Menus Peaceful',X+40,Y+19,'#fff',10);tx('Menus novos do jogo',X+40,Y+31,'#9aa09e');
tx('GERAL',X+14,Y+62,'#7c8280');box(X+12,Y+68,372,19,'#ffffff0c',8);tx('Ativado',X+22,Y+80);box(X+350,Y+71,28,13,'#f4f6f5',6);box(X+367,Y+73,9,9,'#0a0b0c',4);box(X+12,Y+90,372,19,'#ffffff0c',8);tx('Tecla de atalho',X+22,Y+102);box(X+328,Y+92,50,15,'#fff2',7);tx('nenhuma',X+353,Y+103,'#f4f6f5',9,'center');
tx('DO MÓDULO',X+14,Y+128,'#7c8280');chips(Y+134,'Opacidade do Click GUI',['55%','75%','90%','100%'],[1,2,3,0][s.op]);chips(Y+156,'Escurecer o jogo',['médio','forte','leve'],s.dim);chips(Y+178,'Ativar em',['sempre','um jogador','multijogador'],0);
box(299,Y+246,362,36,`rgba(11,12,14,${Math.min(1,a+.055)})`,14);box(302+4*44+1,Y+249,42,30,'#f4f6f5',10);['todos','hud','pvp','jogo','visual','speed','armas','edit'].forEach((n,j)=>{const x=303+j*44+(j>5?4:0),col=j==4?'#0a0b0c':'#8e9492';ic(n,x+15,Y+252,12,col);tx(['Todos','HUD','PvP','Jogo','Visual','FPS','Armas','Editar HUD'][j],x+21,Y+274,col,7.5,'center')})}
window.step=s=>{c.setTransform(2,0,0,2,0,0);c.filter=s.gui?'blur(4px)':'none';c.drawImage(P.bg,0,0,960,540);c.filter='none';s.gui?gui(s):editor(s);
const [mx,my]=s.m;c.fillStyle='#fff';c.strokeStyle='#000';c.beginPath();c.moveTo(mx,my);c.lineTo(mx,my+12);c.lineTo(mx+3,my+9);c.lineTo(mx+6,my+14);c.lineTo(mx+8,my+13);c.lineTo(mx+5,my+8);c.lineTo(mx+9,my+8);c.closePath();c.fill();c.stroke();if(s.hit)box(mx-6,my-6,12,12,'#fff6',6);
tx('Simulação · GUI 2 · não é o jogo',952,532,'#ddd',8,'right')};'''
html='<style>body{margin:0}@font-face{font-family:m;src:url(%s)}</style><canvas id=c width=1920 height=1080></canvas><script>const I=%s;%s</script>'%(u(A/'font/medium.ttf','font/ttf'),json.dumps(img),JS)
fr=pathlib.Path(tempfile.mkdtemp()); FPS=15; X,Y=282,130

m=[500,300]; frames=[]; st={'gui':False,'boxes':[[867,230,90,80],[389,3,182,19],[908,1,50,26]],'held':-1,'op':0,'dim':0}
def add(sec,to=None,hit=False,drag=-1):
    global m
    n=max(1,round(sec*FPS)); a=m[:]
    base=st['boxes'][drag][:2] if drag>=0 else None
    for i in range(n):
        t=min(1,(i+1)/n*1.25); t=1-(1-t)**3
        if to: m=[a[0]+(to[0]-a[0])*t,a[1]+(to[1]-a[1])*t]
        if drag>=0: st['boxes'][drag][0]=base[0]+m[0]-a[0]; st['boxes'][drag][1]=base[1]+m[1]-a[1]
        frames.append({**st,'boxes':[b[:] for b in st['boxes']],'m':m,'hit':hit and i<3})
add(.5)
for i,dest in enumerate([(70,270),(480,440),(870,480)]):
    b=st['boxes'][i]; add(.5,to=(b[0]+b[2]/2,b[1]+b[3]/2)); st['held']=i; add(.15,hit=True); add(.9,to=dest,drag=i); st['held']=-1
add(.6)
st['gui']=True; add(1.0)
def chip(x,y,key,val): add(.55,to=(X+x,Y+y)); st[key]=val; add(.9,hit=True)
chip(366,144,'op',2); chip(250,144,'op',3); chip(330,144,'op',0); chip(344,166,'dim',1); add(.4)
with sync_playwright() as pw:
    b=pw.chromium.launch(); g=b.new_page(viewport={'width':1920,'height':1080}); g.set_content(html); g.wait_for_function('window.ok')
    for i,f in enumerate(frames):
        g.evaluate('s=>step(s)',f); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=90)
    b.close()
mp4=out/'etapa13d23-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-vf','scale=960:-2','-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d23-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 13d.23</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
print(len(frames)/FPS,'s'); shutil.rmtree(fr)
