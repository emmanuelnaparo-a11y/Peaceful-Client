"""Simulação em GUI 2 (não é o jogo). Uso: python3 video_etapa13d25.py SAIDA"""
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
const q=(x,y,w,h,g)=>{c.fillStyle=`rgb(${g},${g},${g})`;c.fillRect(x,y,w,h)};
function boneco(x,y,a){const k=Math.cos(a),s=Math.sin(a),p=(dx,dy,w,h,g,d=8)=>{const W=Math.abs(w*k)+Math.abs(d*s);q(x+dx*k-W/2,y+dy,W,h,k>0?g:g-35)};
p(-8,80,16,48,70,16);p(8,80,16,48,85,16);p(0,32,32,48,125,16);p(-24,32,16,48,160,16);p(24,32,16,48,170,16);p(0,0,32,32,200,32);if(k>.3){c.fillStyle='#222';c.fillRect(x-9*k-3,y+15,6,5);c.fillRect(x+9*k-3,y+15,6,5)}}
function menu(t){c.filter='grayscale(1)';c.drawImage(bg,0,0,960,540);c.filter='none';rr(0,0,960,540,'#0006',0);tx('PEACEFUL',480,130,'#fff',52,'center');
[['Um jogador','Seus mundos',304],['Multijogador','Servidores',486]].forEach(([a,b,x])=>{rr(x,230,170,96,'#101114b8',14);tx(a,x+16,290,'#fff',16);tx(b,x+16,310,'#b4bab8',11)});
for(let i=0;i<4;i++)rr(393+i*46,348,36,36,'#101114b8',10);boneco(706,232,.25+Math.sin(t*1.6)*.55)}
window.step=t=>{if(t<4)menu(t);else novo(t-1.5);
rr(290,474,380,48,'#000d',12);tx(t<4?'Boneco 3D: agora da 1.19.2 à 1.20.1':'Listas e campo de texto: agora na 1.19',480,494,'#fff',14,'center');tx(t<4?'Arraste para girar':'1.19.2 · 1.19.3 · 1.19.4',480,512,'#b4bab8',11,'center');tx('Simulação · GUI 2 · não é o jogo',952,534,'#ddd',9,'right')};
</script>'''.replace('__FONT__',u(S/'mod/src/main/resources/assets/peaceful/font/medium.ttf','font/ttf')).replace('__BG__',u(S/'src/img/fundo.png','image/png'))
fr=pathlib.Path(tempfile.mkdtemp()); FPS=15
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.set_content(html); g.wait_for_function('window.ok')
    for i in range(FPS*8):
        g.evaluate('t=>step(t)',i/FPS); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=88)
    b.close()
mp4=out/'etapa13d25-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d25-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 13d.25</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
shutil.copy(fr/'0015.jpg','/tmp/a.jpg'); shutil.copy(fr/'0110.jpg','/tmp/b.jpg'); shutil.rmtree(fr)
