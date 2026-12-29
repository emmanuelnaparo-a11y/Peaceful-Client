"""Simulação dos menus em GUI 2 (não é o jogo). Uso: python3 video_etapa12b.py SAIDA"""
import base64,pathlib,subprocess,json,sys,shutil,tempfile
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True)
u=lambda p,m:f'data:{m};base64,'+base64.b64encode(p.read_bytes()).decode()
img={p.stem:u(p,'image/png') for p in (A/'textures/menu').glob('*.png')}
for n in ('jogo','players','hud','gear','server','close'): img[n]=u(A/f'textures/gui/{n}.png','image/png')
JS=r'''const P={},c=document.getElementById('c').getContext('2d');
Promise.all([...Object.entries(I).map(([k,v])=>new Promise(r=>{const i=new Image;i.onload=r;i.src=v;P[k]=i})),document.fonts.load('9px m')]).then(()=>window.ok=1);
const box=(x,y,w,h,f,r=6)=>{c.fillStyle=f;c.beginPath();c.roundRect(x,y,w,h,r);c.fill()};
const tx=(s,x,y,col='#f4f4f4',sz=9,al='left')=>{c.font=sz+'px m';c.fillStyle=col;c.textAlign=al;c.fillText(s,x,y)};
const T=document.createElement('canvas');T.width=T.height=96;const q=T.getContext('2d');
const ic=(n,x,y,s,col)=>{q.globalCompositeOperation='source-over';q.clearRect(0,0,96,96);q.drawImage(P[n],0,0,96,96);q.globalCompositeOperation='source-in';q.fillStyle=col;q.fillRect(0,0,96,96);c.drawImage(T,x,y,s,s)};
const btn=(l,x,y,w,on)=>{box(x,y,w,20,on?'#f4f4f4':'#101114b0',10);tx(l,x+w/2,y+13,on?'#101114':'#f4f4f4',9,'center')};
const field=(x,y,w,s,focus)=>{box(x,y,w,20,focus?'#f4f4f4':'#ffffff50',6);box(x+1,y+1,w-2,18,'#101114e6',5);tx(s,x+7,y+13,s.startsWith('Buscar')?'#888':'#f4f4f4')};
function doll(x,y,a){const f=(dx,dy,w,h,col)=>{c.fillStyle=col;c.fillRect(x+dx-w/2,y+dy,w,h);c.fillStyle='#0005';const d=a*14;c.fillRect(d>0?x+dx+w/2-d*w/48:x+dx-w/2,y+dy,Math.abs(d)*w/48,h)};
box(x-32,y+128,64,6,'#0006',3);f(0,0,32,32,'#d8d9dc');f(0,0,32,9,'#55565c');const e=a*8;c.fillStyle='#222';c.fillRect(x-9+e,y+15,6,4);c.fillRect(x+4+e,y+15,6,4);
f(0,32,32,48,'#8b8d94');f(-24,32,15,48,'#b9bbc0');f(24,32,15,48,'#b9bbc0');f(-8,80,15,48,'#5d5f66');f(8,80,15,48,'#55575e')}
function title(t,hot){const top=110,c0=480,y=top+164,d=y+118,ly=top+Math.sin(t*1.4)*2;c.drawImage(P.logo,350,ly,260,150);
const tile=(n,sub,i,x,h)=>{const o=h?1:0,yy=y-o*3;if(h){c.drawImage(P.card_glow,x-8,yy-8,186,112)}c.drawImage(P[h?'card_on':'card'],x,yy,170,96);ic(i,x+70,yy+19,30,h?'#101114':'#f4f4f4');tx(n,x+85,yy+66,h?'#101114':'#f4f4f4',12,'center');tx(sub,x+85,yy+82,h?'#505258':'#9a9ca0',9,'center')};
tile('Um jogador','Seus mundos','jogo',304,hot==0);tile('Multijogador','Servidores','players',486,hot==1);
['hud','gear','server','close'].forEach((n,k)=>{c.drawImage(P.orb,393+46*k,d,36,36);ic(n,404+46*k,d+11,14,'#f4f4f4')});
doll(706,y-22,Math.sin(t*1.7)*.6)}
function list(title,items,sel,hot,scroll,search){tx(title,480,22,'#fff',11,'center');if(search!==null)field(380,32,200,search.s,search.f);
c.save();c.beginPath();c.rect(0,60,960,412);c.clip();items.forEach((it,i)=>{const y=68+i*40-scroll,x=330,w=300;
if(i==sel){box(x-2,y-3,w+4,42,'#f4f4f4e6',7);box(x-1,y-2,w+2,40,'#22242af0',6)}else{box(x-3,y-1,w+2,38,i==hot?'#101114b8':'#10111478',6);if(i==hot){c.fillStyle='#fff';c.fillRect(x-3,y+5,2,26)}}
box(x+2,y+2,32,32,'#ffffff1c',4);ic(it[3],x+10,y+10,16,'#fff');tx(it[0],x+40,y+12);tx(it[1],x+40,y+23,'#a8a9ad',8);tx(it[2],x+40,y+33,'#9a9ca0',8);if(it[4]){tx(it[4],x+w-20,y+12,'#c3c4c8',8,'right');[0,1,2,3].forEach(b=>{c.fillStyle='#f4f4f4';c.fillRect(x+w-16+b*3,y+11-b*2,2,2+b*2)})}});c.restore();
box(641,60,3,412,'#ffffff30',1);box(641,60+scroll*.9,3,190,'#f4f4f4',1)}
const W=[['Vila da Montanha','Sobrevivência · 1.21.1','Último acesso: hoje'],['Mundo de testes','Criativo · 1.21.1','Último acesso: ontem'],['Ilha','Sobrevivência · 1.21.1','Último acesso: 20/12'],['Deserto','Hardcore · 1.21.1','Último acesso: 18/12'],['Caverna','Sobrevivência · 1.21.1','Último acesso: 10/12'],['Fazenda','Criativo · 1.21.1','Último acesso: 02/12'],['Floresta','Sobrevivência · 1.21.1','Último acesso: 01/12'],['Neve','Sobrevivência · 1.21.1','Último acesso: 28/11'],['Mar','Criativo · 1.21.1','Último acesso: 20/11'],['Plano','Criativo · 1.21.1','Último acesso: 11/11'],['Antigo','Sobrevivência · 1.21.1','Último acesso: 05/11']].map(a=>[...a,'jogo']);
const M=[['Servidor de exemplo 1','Sobrevivência e economia','exemplo.net','server','128/500'],['Servidor de exemplo 2','Minijogos','jogar.exemplo.net','server','42/100'],['Servidor de exemplo 3','PvP','pvp.exemplo.net','server','9/60']];
const foot=a=>a.forEach(([l,x,y,w,on])=>btn(l,x,y,w,on));
window.step=({s,t})=>{c.setTransform(2,0,0,2,0,0);c.globalAlpha=1;c.drawImage(P.fundo,0,0,960,540);
if(s==0)title(t,t>1.6?1:-1);
if(s==1){list('Multijogador',M,t>1.7?1:-1,t>.6?1:-1,0,null);foot([['Entrar no servidor',326,484,100,t>2.2],['Conexão direta',430,484,100],['Adicionar servidor',534,484,100],['Editar',326,508,74],['Excluir',404,508,74],['Atualizar',482,508,74],['Cancelar',560,508,74]])}
if(s==2){const q=t>.8?'Vil'.slice(0,Math.floor((t-.8)*5)):'';list('Selecionar mundo',W,t>2.2?2:-1,t>1.8?Math.min(4,Math.floor((t-1.8)*2)+1):-1,t>1.6?Math.min(1,(t-1.6)/1.4)*40:0,{s:q||'Buscar mundo',f:t>.5&&t<1.6});foot([['Jogar mundo selecionado',326,484,150],['Criar novo mundo',484,484,150],['Editar',326,508,74],['Excluir',404,508,74],['Recriar',482,508,74],['Cancelar',560,508,74]])}
if(s==3){tx('Conectando ao servidor...',480,262,'#fff',10,'center');btn('Cancelar',380,290,200);for(let i=0;i<10;i++){const a=t*4-i*.38;box(478+Math.cos(a)*12,502+Math.sin(a)*12,4,4,`rgba(255,255,255,${(255-i*23)/255})`,2)}}
if(s>0&&t<.22){c.globalAlpha=1-t/.22;c.drawImage(P.fundo,0,0,960,540);c.globalAlpha=1}
tx('Simulação · GUI 2 · não é o jogo (dados de exemplo)',952,534,'#ddd',8,'right')};'''
html='<style>body{margin:0}@font-face{font-family:m;src:url(%s)}</style><canvas id=c width=1920 height=1080></canvas><script>const I=%s;%s</script>'%(u(A/'font/medium.ttf','font/ttf'),json.dumps(img),JS)
fr=pathlib.Path(tempfile.mkdtemp()); FPS=20; frames=[{'s':s,'t':i/FPS} for s,d in enumerate([3,3,3.6,2]) for i in range(int(d*FPS))]
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':1920,'height':1080}); g.set_content(html); g.wait_for_function('window.ok')
    for i,f in enumerate(frames):
        g.evaluate('s=>step(s)',f); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=90)
    b.close()
mp4=out/'etapa12-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate',str(FPS),'-i',str(fr/'%04d.jpg'),'-vf','scale=960:-2','-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa12-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 12</title><body style="margin:0;background:#000"><video src="'+u(mp4,'video/mp4')+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
shutil.rmtree(fr)
