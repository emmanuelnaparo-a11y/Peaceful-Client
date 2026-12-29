"""Simulação da etapa 7 (não é o jogo). Uso: python3 video_etapa7.py SAIDA"""
import base64,pathlib,subprocess,json,sys,re
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'
u=lambda p,m:f'data:{m};base64,'+base64.b64encode(p.read_bytes()).decode()
img={p.stem:u(p,'image/png') for p in (A/'textures/gui').glob('*.png')}; img['bg']=u(S/'src/img/fundo.png','image/png')
M=re.findall(r'^    (\w+)\("([^"]+)", "(Visual|FPS)"',(S/'mod/src/main/java/peaceful/Module.java').read_text(),re.M)
html='''<style>body{margin:0}@font-face{font-family:m;src:url(@F)}</style><canvas id=c width=960 height=540></canvas><script>
const I=@I,M=@M,P={},c=document.getElementById('c').getContext('2d');
Promise.all([...Object.entries(I).map(([k,v])=>new Promise(r=>{const i=new Image;i.onload=r;i.src=v;P[k]=i})),document.fonts.load('9px m')]).then(()=>window.ok=1);
const box=(x,y,w,h,f,r=6)=>{c.fillStyle=f;c.beginPath();c.roundRect(x,y,w,h,r);c.fill()};
const tx=(s,x,y,col='#f4f4f4',z=9,al='left')=>{c.font=z+'px m';c.fillStyle=col;c.textAlign=al;c.fillText(s,x,y)};
const T=document.createElement('canvas');T.width=T.height=96;const q=T.getContext('2d');
const ic=(n,x,y,s,col)=>{q.globalCompositeOperation='source-over';q.clearRect(0,0,96,96);q.drawImage(P[n],0,0,96,96);q.globalCompositeOperation='source-in';q.fillStyle=col;q.fillRect(0,0,96,96);c.drawImage(T,x,y,s,s)};
const e=t=>1-(1-Math.min(1,Math.max(0,t)))**3;
window.step=t=>{c.filter='grayscale(1) blur(2px)';c.drawImage(P.bg,0,0,960,540);c.filter='none';
const tab=t<4?'FPS':t<8?'Visual':'mira',L=M.filter(m=>m[2]==tab),a=e((t-.3)/.6),X=280,Y=130;
c.globalAlpha=a;c.save();c.translate(480,250);c.scale(.7+.3*a,.7+.3*a);c.translate(-480,-250);
box(X,Y,400,240,'#0b0c0ed8',14);
if(tab!='mira'){tx(tab,X+40,Y+19,'#fff',10);c.drawImage(P.logo,X+12,Y+10,20,20);tx(L.length+' módulos',X+40,Y+31,'#999');
c.save();c.beginPath();c.rect(X,Y+44,400,190);c.clip();const sc=tab=='Visual'?e((t-4.6)/1.2)*Math.max(0,Math.ceil(L.length/4)*72-188):0;
L.forEach(([id,name],j)=>{const x=X+12+j%4*96,y=Y+46+(j/4|0)*72-sc,on=['HURTCOLOR','SATURATION','HITBOX','BLOCKOUTLINE'].includes(id)&&t>6.4,k=e((t-(tab=='Visual'?4:.6)-(j%4+Math.min(j/4|0,3))*.05)/.25);
c.globalAlpha=a*k;box(x,y+(1-k)*10,88,64,on?'#ffffff22':'#ffffff0e',10);box(x+31,y+6,26,26,on?'#f4f4f4':'#fff2',13);ic(id.toLowerCase(),x+36,y+11,16,on?'#000':'#aaa');
tx(name.length>18?name.slice(0,17)+'…':name,x+44,y+43,on?'#fff':'#bbb',7.5,'center');box(x+8,y+50,20,10,on?'#f4f4f4':'#fff3',5);box(x+(on?19:9),y+51,8,8,on?'#000':'#ccc',4);tx(on?'Ligado':'Desligado',x+32,y+58,on?'#fff':'#888',7)});c.restore()}
else{const s=t<9?0:1,len=t<10.5?4:8;
box(X+10,Y+9,22,22,'#fff1',11);tx('‹',X+21,Y+24,'#fff',13,'center');tx('Mira',X+40,Y+19,'#fff',10);tx('Mira personalizada',X+40,Y+31,'#999');
tx('Prévia',X+14,Y+52,'#888',8);box(X+12,Y+56,376,58,'#0006',8);const cx=X+200,cy=Y+85,f=(x,y,w,h)=>{c.fillStyle='#000a';c.fillRect(x-1,y-1,w+2,h+2);c.fillStyle='#fff';c.fillRect(x,y,w,h)};
if(s==0){f(cx-2-len,cy,len,1);f(cx+3,cy,len,1);f(cx,cy-2-len,1,len);f(cx,cy+3,1,len)}else if(s==1){for(const[rad,col]of[[len/2+1,'#000a'],[len/2,'#fff']]){c.fillStyle=col;c.beginPath();c.arc(cx,cy,rad,0,7);c.fill()}}else{f(cx-6,cy-6,12,1);f(cx-6,cy+5,12,1);f(cx-6,cy-5,1,10);f(cx+5,cy-5,1,10)}
c.save();c.beginPath();c.rect(X,Y+110,400,124);c.clip();const sy=e((t-8.2)/.6)*76;
[['GERAL'],['Ativado',['ligado'],0],['Tecla de atalho',['nenhuma'],-1],['DO MÓDULO'],['Formato',['cruz','bolinha','quadrado'],s],['Tamanho',['4','6','8','2'],len==4?0:2],['Espaço',['2','4','0'],0],['Espessura',['1','2','3'],0],['Tom',['branco','cinza','preto'],0]].forEach(([n,v,k],r)=>{const y=Y+112+r*20-sy;if(!v){tx(n,X+14,y+13,'#888',8);return}box(X+12,y,376,17,'#ffffff0c',8);tx(n,X+22,y+12);
v.forEach((o,i)=>{const x=X+380-(v.length-i)*46;if(i==k)box(x,y+1,44,15,'#f4f4f4',7);tx(o,x+22,y+12,i==k?'#000':'#ccc',8,'center')})});c.restore()}
c.restore();
const d=321,D=376+(1-e((t-.5)/.4))*30;box(d,D,318,36,'#0b0c0ee8',14);const sel=tab=='FPS'?5:4;
['todos','hud','pvp','jogo','visual','speed','edit'].forEach((n,j)=>{const x=d+4+j*44+(j>5?4:0),col=j==sel?'#000':'#999';if(j==sel)box(x,D+3,42,30,'#f4f4f4',10);ic(n,x+15,D+6,12,col);tx(['Todos','HUD','PvP','Jogo','Visual','FPS','Editar HUD'][j],x+21,D+28,col,7,'center')});
c.globalAlpha=1;tx('Simulação, escala de GUI 2 (não é o jogo)',6,532,'#fff',8)};
</script>'''
# tela lógica de 960x540 = 1920x1080 na escala de GUI 2
html=html.replace('@F',u(A/'font/medium.ttf','font/ttf')).replace('@I',json.dumps(img)).replace('@M',json.dumps(M,ensure_ascii=False))
out=pathlib.Path(sys.argv[1]); fr=pathlib.Path('/tmp/fr'); fr.mkdir(exist_ok=True); out.mkdir(parents=True,exist_ok=True)
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.set_content('<meta charset=utf-8>'+html); g.wait_for_function('window.ok')
    for i in range(180):
        g.evaluate('t=>step(t)',i/15); g.screenshot(path=str(fr/f'{i:04}.jpg'),type='jpeg',quality=90)
    b.close()
mp4=out/'etapa7b-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','15','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa7b-video.html').write_text(f'<!doctype html><meta charset=utf-8><title>Etapa 7</title><body style="margin:0;background:#000"><video src="{u(mp4,"video/mp4")}" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
