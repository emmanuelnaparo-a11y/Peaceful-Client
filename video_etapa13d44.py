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
file=out/'peaceful-13d44.mp4'
proc=subprocess.Popen([sys.argv[2],'-loglevel','error','-y','-f','rawvideo','-pix_fmt','rgb24','-s','960x540','-r','24','-i','-','-c:v','libx264','-crf','21','-pix_fmt','yuv420p','-movflags','+faststart',str(file)],stdin=subprocess.PIPE)
G=A.parent/'fallen/textures/guarda'
axes=[key for key,group in (l.split() for l in (A/'guarda_novas.txt').read_text().splitlines()) if group=='3']
def weapon(key,x,y,w,f=0):
 pic=Image.open(G/f'{key}_{f}.png').convert('RGBA').resize((w*2,w*2),Image.Resampling.LANCZOS)
 im.paste(pic,(int(2*x),int(2*y)),pic)
def btn(x,y,w,title,on=False):
 box(x,y,w,18,9,245 if on else 47)
 txt(x+w/2,y+9,title,8,15 if on else 235)
for frame in range(288):
 t=frame/24
 im=bg.copy();d=ImageDraw.Draw(im,'RGBA')
 txt(480,44,'P E A C E F U L     /     1 3 d . 4 4',10,220)
 if t<7:
  txt(480,74,'Machado Rhitta',20)
  x=280;y=151+round(20*(1-ease(t/.6)))
  box(x,y,400,212,12,12,245);box(x+8,y+8,132,196,10,31)
  for r in range(52,0,-13):box(x+74-r,y+68-r,2*r,2*r,r,255,8)
  weapon("nova_machado_rhitta",x+22,y+16+round(2*math.sin(t*3)),104,int(t/.25)%8)
  txt(x+74,y+139,'Machado Rhitta',9)
  txt(x+74,y+155,'Equipar em',8,190)
  for i,n in enumerate(['espada_de_osso','picareta_infernal','machado_rhitta','pa_das_almas','enxada_da_raiz','arco_da_mata','besta_glacial']):
   box(x+11+i*18,y+164,17,17,7,230 if i==2 and t>4 else 60)
   weapon('nova_'+n,x+12+i*18,y+165,15)
  txt(x+74,y+194,'Tirar todas',8,200)
  txt(x+150,y+15,'Guarda-roupa',9,245,'lm')
  box(x+246,y+7,124,16,8,43);box(x+376,y+7,16,16,8,43);txt(x+384,y+15,'×',11)
  q='rita'[:max(0,min(4,int((t-2.4)*6)))]
  txt(x+254,y+15,q or 'Digite para buscar',8,200,'lm')
  for j,key in enumerate(axes if not q else ['nova_machado_rhitta']):
   a=x+148+j%4*61;b=y+31+j//4*61
   if 'rhitta' in key:box(a-1,b-1,59,59,9,240)
   box(a,b,57,57,8,50 if 'rhitta' in key else 26)
   weapon(key,a+5,b+5,47)
  box(x+50,y+218,300,21,10,15)
  for i,label in enumerate(['Todas','Espadas','Picaretas','Machados','Arcos','Favoritas']):
   if i==3:box(x+53+i*49,y+221,48,15,7,245)
   txt(x+77+i*49,y+228,label,7.5,15 if i==3 else 230)
  txt(480,447,'30 armas recuperadas   /   63 opções no guarda-roupa',12)
 else:
  txt(480,74,'Amigos',20)
  x=322;y=116+round(12*(1-ease((t-7)/.3)))
  box(x,y,316,308,16,13,245)
  txt(x+15,y+19,'Amigos',9,245,'lm');btn(x+192,y+10,58,'Atualizar');btn(x+254,y+10,50,'Fechar')
  box(x+12,y+36,220,18,9,35);txt(x+20,y+45,'Nick do jogador',8,170,'lm');btn(x+238,y+36,66,'Adicionar',True)
  txt(x+15,y+63,'1–3 de 3',8,190,'lm')
  for i,(nick,status) in enumerate([('Lia','Pedido recebido' if t<9 else 'Online'),('Ana','jogo.exemplo.net'),('Leo','Offline')]):
   b=y+72+i*32
   box(x+12,b,292,29,10,31);box(x+19,b+11,7,7,3.5,235 if i==1 or (i==0 and t>=9) else 105)
   txt(x+31,b+9,nick,8,245,'lm');txt(x+31,b+21,status,8,183,'lm')
   if i==1 or (i==0 and t<9):btn(x+181,b+5,52,'Entrar' if i else 'Aceitar',True)
   btn(x+237,b+5,61,'Recusar' if not i and t<9 else 'Remover')
  btn(x+12,y+268,292,'Mostrar meu servidor   Desligado')
  txt(x+18,y+295,'Só para amigos aceitos durante esta sessão',8,180,'lm')
  txt(480,459,'13d.42   Lista      /      13d.43   Pedidos      /      13d.44   Entrar',11)
 txt(480,505,'Simulação em GUI 2    ·    Dados fictícios    ·    Sem captura do jogo',9,205)
 small=im.resize((960,540),Image.Resampling.LANCZOS)
 if frame in [45,128,195,222,254]:small.save(out.parent/f'work/preview{frame}.png')
 proc.stdin.write(small.tobytes())
proc.stdin.close();assert proc.wait()==0
file.with_suffix('.html').write_text('<meta charset="UTF-8"><title>Peaceful · GUI 2</title><body style="background:#101010;display:grid;place-items:center;margin:0"><video style="width:min(960px,100%)" controls autoplay muted loop playsinline src="data:video/mp4;base64,'+base64.b64encode(file.read_bytes()).decode()+'"></video>','utf8')


