"""Simulação em GUI 2 (não é o jogo). Uso: python3 video_etapa13d24.py SAIDA"""
import base64,pathlib,subprocess,sys,shutil,tempfile
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True)
u=lambda p,m:f'data:{m};base64,'+base64.b64encode(p.read_bytes()).decode()
html='''<style>body{margin:0}@font-face{font-family:m;src:url(__FONT__)}</style><canvas id=c width=960 height=540></canvas><script>
const c=document.getElementById('c').getContext('2d'),bg=new Image();bg.src='__BG__';bg.onload=()=>document.fonts.load('12px m').then(()=>window.ok=1);
const rr=(x,y,w,h,f,r=10)=>{c.fillStyle=f;c.beginPath();c.roundRect(x,y,w,h,r);c.fill()},tx=(s,x,y,f='#fff',z=14,a='left')=>{c.fillStyle=f;c.font=z+'px m';c.textAlign=a;c.fillText(s,x,y)};
const N=['Mundo de sobrevivência','Construções','Treino de PvP','Mapa de aventura'];
function velho(){for(let y=0;y<540;y+=8)for(let x=0;x<960;x+=8){const g=28+((x*7+y*13)*31%29);c.fillStyle=`rgb(${g},${g},${g})`;c.fillRect(x,y,8,8)}
c.fillStyle='#000a';c.fillRect(0,80,960,370);N.forEach((n,i)=>{const y=110+i*62;if(i==1){c.fillStyle='#999';c.fillRect(246,y-6,468,56);c.fillStyle='#000';c.fillRect(248,y-4,464,52)}tx(n,262,y+18);tx('Sobrevivência',262,y+38,'#999',12)});
c.fillStyle='#000';c.fillRect(730,80,12,370);c.fillStyle='#999';c.fillRect(730,96,12,140);c.fillStyle='#000';c.fillRect(330,42,300,28);c.strokeStyle='#aaa';c.lineWidth=2;c.strokeRect(330,42,300,28);tx('constr',338,61)}
function novo(t){c.filter='grayscale(1) blur(4px)';c.drawImage(bg,-8,-8,976,556);c.filter='none';rr(0,0,960,540,'#0005',0);
N.forEach((n,i)=>{const p=Math.max(0,Math.min(1,(t-3-i*.12)*3)),y=110+i*62+(1-p)*16,h=t>5.2&&i==2;c.globalAlpha=p;
if(i==1){rr(246,y-6,468,56,'#f4f4f4e6',14);rr(248,y-4,464,52,'#22242af0',12)}else rr(248,y-4,464,52,h?'#101114b8':'#10111478',12);if(h)rr(248,y+8,2,28,'#fff',1);tx(n,262,y+18);tx('Sobrevivência',262,y+38,'#b4bab8',12)});
c.globalAlpha=1;rr(732,80,6,370,'#ffffff30',3);const s=96+Math.max(0,Math.min(1,(t-5)/2))*60;rr(732,s,6,140,'#f4f4f4',3);rr(330,42,300,28,'#f4f4f4',12);rr(332,44,296,24,'#101114e6',10);tx('constr'+(t*2%2<1?'_':''),342,61)}
window.step=t=>{velho();if(t>2.2){const w=Math.min(1,(t-2.2)/.8)*960;c.save();c.beginPath();c.rect(0,0,w,540);c.clip();novo(t);c.restore()}
rr(300,474,360,48,'#000d',12);tx(t<2.6?'Antes: 1.20 a 1.20.4':'Agora no código: 1.20 a 1.20.4',480,494,'#fff',14,'center');tx('Listas nas cinco · campo de texto na 1.20 e 1.20.1',480,512,'#b4bab8',11,'center');tx('Simulação · GUI 2 · não é o jogo',952,534,'#ddd',9,'right')};
</script>'''.replace('__FONT__',u(S/'mod/src/main/resources/assets/peaceful/font/medium.ttf','font/ttf')).replace('__BG__',u(S/'src/img/fundo.png','image/png'))
fr=pathlib.Path(tempfile.mkdtemp()); FPS=15
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.set_content(html); g.wait_for_function('window.ok')
    for i in range(FPS*8):
        g.evaluate('t=>step(t)',i/FPS); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=88)
    b.close()
mp4=out/'etapa13d24-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d24-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 13d.24</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
shutil.copy(fr/'0015.jpg','/tmp/a.jpg'); shutil.copy(fr/'0095.jpg','/tmp/b.jpg'); shutil.rmtree(fr)
