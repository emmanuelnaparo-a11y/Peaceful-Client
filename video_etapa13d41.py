from PIL import ImageOps,Image,ImageDraw,ImageFont,ImageFilter
import sys,subprocess,json,base64,math
from pathlib import Path
from functools import lru_cache
out=Path(sys.argv[1])
A=Path('mod/src/main/resources/assets/peaceful')
V=json.loads(Path('versions.json').read_text())[::-1]
bg=Image.open('src/img/fundo.png').convert('L').resize((1920,1080)).filter(ImageFilter.GaussianBlur(10)).point(lambda p:int(p*.48)).convert("RGB")
@lru_cache(None)
def font(z):return ImageFont.truetype(str(A/'font/medium.ttf'),int(z*2))
def txt(x,y,s,z=9,c=245,a='mm'):d.text((x*2,y*2),s,font=font(z),fill=(c,)*3,anchor=a)
def box(x,y,w,h,r,c,a=255):d.rounded_rectangle((x*2,y*2,(x+w)*2-1,(y+h)*2-1),r*2,fill=(c,c,c,a))
@lru_cache(None)
def mask(n,w):return Image.open(A/f'textures/gui/{n}.png').convert('RGBA').getchannel('A').resize((w*2,w*2),Image.Resampling.LANCZOS)
def ic(n,x,y,w,c=237):im.paste((c,)*3,(int(x*2),int(y*2),int((x+w)*2),int((y+w)*2)),mask(n,w))
def ease(t):return 1-(1-max(0,min(1,t)))**3
file=out/'peaceful-13d41.mp4'
proc=subprocess.Popen([sys.argv[2],'-loglevel','error','-y','-f','rawvideo','-pix_fmt','rgb24','-s','960x540','-r','24','-i','-','-c:v','libx264','-crf','21','-pix_fmt','yuv420p','-movflags','+faststart',str(file)],stdin=subprocess.PIPE)
for frame in range(240):
 t=frame/24
 im=bg.copy();d=ImageDraw.Draw(im,'RGBA')
 txt(480,53,'P E A C E F U L     /     1 3 d . 4 1',10,215)
 txt(480,80,'Um Click GUI para 22 versões',20)
 y=130+int(30*(1-ease(t/.6)))
 box(282,y,396,240,15,12,228)
 im.paste(ImageOps.fit(Image.open(A/'textures/gui/logo.png').convert('RGB'),(44,44)),(588,2*y+18),Image.open(A/'textures/gui/logo.png').convert('RGBA').getchannel('A').resize((44,44)));txt(322,y+15,'Todos',10,245,'lm');txt(322,y+27,'3 módulos ligados',8,165,'lm')
 box(520,y+10,118,20,10,255,18);ic('search',527,y+15,10);txt(542,y+20,'Buscar',8,160,'lm');box(646,y+10,20,20,10,255,18);ic('close',651,y+15,10)
 head=im.crop((564,0,1356,(y+42)*2));saved=im.crop((564,2*(y+234),1356,1000))
 for i,(n,title) in enumerate(zip('fps ping cps coords clock date memory server servername players playtime waypoints keys armor target targetring'.split(),['FPS','Ping','CPS','Coordenadas','Relógio','Data','Memória','Servidor','Nome do servidor','Jogadores','Tempo de jogo','Waypoints','Teclas','Armadura','Target HUD','Target Ring'])):
  x=294+i%4*95;b=y+46+i//4*72-int(106*ease((t-3)/1.6))+int(28*(1-ease((t-.065*(i%4+i//4))/.48)))
  if b>y+234:continue
  if False: 
   if i==0:head=im.crop((564,y*2,1356,(y+42)*2))
  on=i<3;box(x,b,87,64,10,255,33 if on else 15);box(x+30,b+6,26,26,13,245,255 if on else 24);ic(n,x+35,b+11,16,15 if on else 195)
  txt(x+43,b+41,title,8,240 if on else 195);box(x+7,b+49,20,10,5,245,255 if on else 48);box(x+(18 if on else 8),b+50,8,8,4,20 if on else 180);txt(x+31,b+54,'Ligado' if on else 'Desligado',7,220 if on else 155,'lm');ic('gear',x+71,b+49,10,155)
 im.paste(head,(564,0))
 im.paste(saved,(564,2*(y+234)))
 b=376+int(30*(1-ease((t-.15)/.65)));box(299,b,362,36,14,12,235);box(303,b+3,42,30,10,244)
 for j,(n,l) in enumerate(zip('todos hud pvp jogo visual speed armas edit'.split(),['Todos','HUD','PvP','Jogo','Visual','FPS','Armas','Editar HUD'])):
  x=324+j*44+4*(j>5);ic(n,x-6,b+6,12,18 if j==0 else 195);txt(x,b+25,l,7.5,18 if j==0 else 200)
 k=min(22,int(t*3))
 txt(480,447,('Adaptador   /   Minecraft '+V[k] if k<22 else '22 de 22 adaptadores conferidos'),12)
 for j in range(22):box(338+13*j,465,10,4,2,245 if j<k else 95)
 txt(480,506,'Simulação em GUI 2    ·    Sem compilação ou teste no jogo',9,202)
 small=im.resize((960,540),Image.Resampling.LANCZOS)
 if frame==202:small.save(out.parent/'work/frame.png')
 proc.stdin.write(small.tobytes())
proc.stdin.close();assert proc.wait()==0
file.with_suffix('.html').write_text('<meta charset="UTF-8"><title>Peaceful · GUI 2</title><body style="background:#101010;display:grid;place-items:center;margin:0"><video style="width:min(960px,100%)" controls autoplay muted loop playsinline src="data:video/mp4;base64,'+base64.b64encode(file.read_bytes()).decode()+'"></video>','utf8')


