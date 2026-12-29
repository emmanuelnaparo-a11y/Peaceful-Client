"""Simulação em GUI 2 (não é o jogo), com o Click GUI do video_etapa11b.py. Uso: python3 video_etapa13c4.py SAIDA"""
import base64,pathlib,subprocess,json,sys,shutil,tempfile
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True)
u=lambda p,m:f'data:{m};base64,'+base64.b64encode(p.read_bytes()).decode()
img={p.stem:u(p,'image/png') for p in (A/'textures/gui').glob('*.png')}; img['bg']=u(S/'src/img/fundo.png','image/png')
JS=(S/'video_etapa11b.py').read_text(encoding='utf-8').split("JS=r'''")[1].split("window.step=")[0]
JS+=r'''const V=['1.19.2','1.19.3','1.19.4','1.20','1.20.1','1.20.2','1.20.3','1.20.4','1.20.5','1.20.6','1.21','1.21.1',...[2,3,4,5,6,7,8,9,10,11].map(i=>'1.21.'+i)];
const world=(blur,clip)=>{c.save();c.beginPath();c.rect(0,0,clip,540);c.clip();c.filter=`grayscale(1) blur(${blur}px)`;c.drawImage(P.bg,-10,-10,980,560);c.restore()};
window.step=t=>{c.setTransform(1,0,0,1,0,0);
const w=960;world(5,960);box(0,0,960,540,'#0006',0);
if(t<6){const e=Math.min(1,t/.8),k=1-Math.pow(1-e,3);c.save();c.globalAlpha=k;c.translate(480,250);c.scale(.8+.2*k,.8+.2*k);c.translate(-480,-250);box(X,Y,396,240,'#0b0c0ec4',14);c.save();c.beginPath();c.rect(X,Y,396,236);c.clip();grid();c.restore();
box(299,Y+246,362,36,'#0b0c0ee0',14);box(391,Y+249,42,30,'#f4f6f5',10);['todos','hud','pvp','jogo','visual','speed','armas','edit'].forEach((n,j)=>{const x=303+j*44+(j>5?4:0),col=j==2?'#0a0b0c':'#8e9492';ic(n,x+15,Y+252,12,col);tx(['Todos','HUD','PvP','Jogo','Visual','FPS','Armas','Editar HUD'][j],x+21,Y+274,col,7.5,'center')});c.restore();
box(330,60,300,44,'#000c',10);tx('Click GUI na 1.21.6, 1.21.7 e 1.21.8',480,78,'#fff',12,'center');tx('Mesmo desenho das outras versões',480,95,'#b4bab8',10,'center')}
else{const a=Math.min(1,(t-6)*2.5);c.globalAlpha=a;box(190,90,580,360,'#0b0c0ee8',16);tx('Versões: onde está cada uma',480,122,'#fff',16,'center');
V.forEach((v,i)=>{const ok=i>=3&&i<19,x=212+i%6*90,y=145+Math.floor(i/6)*54,d=Math.max(0,Math.min(1,(t-6.2-i*.04)*5));c.globalAlpha=a*d;
box(x,y+(1-d)*8,84,44,ok?'#f4f6f5':'#ffffff14',9);tx(v,x+42,y+19+(1-d)*8,ok?'#0a0b0c':'#fff',12,'center');tx((i>=16&&i<19)?'nova':ok?'escrito':'falta',x+42,y+34+(1-d)*8,ok?'#333':'#8e9492',9,'center')});c.globalAlpha=a;
tx('16 escritas · 6 faltando (1.19.2 a 1.19.4 e 1.21.9 a 1.21.11)',480,392,'#fff',11,'center');tx('Nenhuma foi compilada nem testada no jogo',480,414,'#b4bab8',11,'center')}
c.globalAlpha=1;tx('Simulação · GUI 2 · não é o jogo',952,532,'#ddd',8,'right')};'''
html='<style>body{margin:0}@font-face{font-family:m;src:url(%s)}</style><canvas id=c width=960 height=540></canvas><script>const I=%s;%s</script>'%(u(A/'font/medium.ttf','font/ttf'),json.dumps(img),JS)
fr=pathlib.Path(tempfile.mkdtemp()); FPS=15
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.set_content(html); g.wait_for_function('window.ok')
    for i in range(FPS*12):
        g.evaluate('t=>step(t)',i/FPS); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=88)
    b.close()
mp4=out/'etapa13c4-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13c4-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 13c.4</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
for n,k in (('a',45),('b',150)): shutil.copy(fr/f'{k:04}.jpg',f'/tmp/q_{n}.jpg')
shutil.rmtree(fr)
