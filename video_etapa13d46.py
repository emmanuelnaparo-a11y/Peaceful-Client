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
file=out/'peaceful-13d46.mp4'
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
 txt(480,44,'P E A C E F U L     /     1 3 d . 4 6',10,220)
 category=3 if t<6.6 else 5 if t<8.8 else 4
 q='rita'[:max(0,min(4,int((t-1.4)*5)))] if t<6.6 else ''
 if 3.25<t<4.5:q='ritax'
 keyA='nova_machado_rhitta'
 keys=[k for k in axes if q.replace('rita','rhitta') in k] if category==3 else [keyA] if category==5 else [key for key,g in (l.split() for l in (A/'guarda_novas.txt').read_text().splitlines()) if int(g)>=5]
 picked=keyA if keyA in keys else keys[0] if keys else None
 title='Busca por nome' if t<3.25 else 'Sem seleção oculta' if t<4.5 else 'Favoritas' if t<8.8 else 'Troca de categoria'
 txt(480,76,title,19)
 x=280;y=151+round(20*(1-ease(t/.6)))
 box(x,y,400,212,12,12,245);box(x+8,y+8,132,196,10,31)
 for r in range(52,0,-13):box(x+74-r,y+68-r,2*r,2*r,r,255,8)
 if picked:
  weapon(picked,x+22,y+16+round(2*math.sin(t*3)),104,int(t/.22)%8)
  txt(x+74,y+139,'Machado Rhitta' if picked==keyA else picked[5:].replace('_',' ').capitalize(),9)
  txt(x+74,y+155,'Equipar em',8,190)
 else:txt(x+269,y+110,'Nada encontrado',9,190)
 for i,n in enumerate(['espada_de_osso','picareta_infernal','machado_rhitta','pa_das_almas','enxada_da_raiz','arco_da_mata','besta_glacial']):
  box(x+11+i*18,y+164,17,17,7,230 if i==2 and t>6 else 60)
  weapon('nova_'+n,x+12+i*18,y+165,15)
 txt(x+74,y+194,'Remover tudo',8,200)
 txt(x+150,y+15,'Guarda-roupa',9,245,'lm')
 box(x+246,y+7,124,16,8,43);box(x+376,y+7,16,16,8,43);txt(x+384,y+15,'×',11)
 txt(x+254,y+15,q or 'Digite para buscar',8,200,'lm')
 for j,key in enumerate(keys):
  a=x+148+j%4*61;b=y+31+j//4*61
  if key==picked:box(a-1,b-1,59,59,9,240)
  box(a,b,57,57,8,50 if key==picked else 26)
  weapon(key,a+5,b+5,47)
  if key==keyA and t>5.2:ic('star',a+45,b+4,9)
  if key==keyA and t>6:box(a+24,b+50,9,3,1.5,246)
 box(x+50,y+218,300,21,10,15)
 for i,label in enumerate(['Todas','Espadas','Picaretas','Machados','Arcos','Favoritas']):
  if i==category:box(x+53+i*49,y+221,48,15,7,245)
  txt(x+77+i*49,y+228,label,7.5,15 if i==category else 230)
 txt(480,447,'A busca aceita Rita e Rhitta.' if t<3.25 else 'A prévia fica vazia quando a busca não encontra nada.' if t<4.5 else 'A estrela salva a arma em Favoritas.' if t<8.8 else 'A prévia acompanha os itens da categoria.',11)
 txt(480,505,'Simulação em GUI 2    ·    Sem captura do jogo',9,205)
 small=im.resize((960,540),Image.Resampling.LANCZOS)
 if frame in [88,182,245]:small.save(out.parent/f'work/novo46-{frame}.png')
 proc.stdin.write(small.tobytes())
proc.stdin.close();assert proc.wait()==0
file.with_suffix('.html').write_text('<meta charset="UTF-8"><title>Peaceful · GUI 2</title><body style="background:#101010;display:grid;place-items:center;margin:0"><video style="width:min(960px,100%)" controls autoplay muted loop playsinline src="data:video/mp4;base64,'+base64.b64encode(file.read_bytes()).decode()+'"></video>','utf8')


