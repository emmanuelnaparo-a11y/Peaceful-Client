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
file=out/'peaceful-13d45.mp4'
proc=subprocess.Popen([sys.argv[2],'-loglevel','error','-y','-f','rawvideo','-pix_fmt','rgb24','-s','960x540','-r','24','-i','-','-c:v','libx264','-crf','21','-pix_fmt','yuv420p','-movflags','+faststart',str(file)],stdin=subprocess.PIPE)
def capsule(x,y,w,label,on=False):
 box(x,y,w,15,7.5,245 if on else 27)
 txt(x+w/2,y+7.5,label,8,14 if on else 202)
def smooth(p):
 p=min(1,max(0,p));return p*p*(3-2*p)
def header(title,sub,tab):
 box(282,130,396,240,14,11,220)
 box(292,139,22,22,11,255,24);txt(303,149,'‹',16)
 txt(322,145,title,10,245,'lm');txt(322,157,sub,8,178,'lm')
 box(646,140,20,20,10,255,24);ic('close',651,145,10)
 box(299,376,362,36,14,11,230)
 for j,(n,label) in enumerate(zip('todos hud pvp jogo visual speed armas edit'.split(),['Todos','HUD','PvP','Jogo','Visual','FPS','Armas','Editar HUD'])):
  a=303+j*44+4*(j>5)
  if j==tab:box(a,379,42,30,10,244)
  c=14 if j==tab else 185;ic(n,a+15,382,12,c);txt(a+21,401,label,7.5,c)
def row(y,name):
 box(294,y,372,19,8,255,16);txt(304,y+10,name,8.5,245,'lm')
def toggle(y,on):
 box(632,y+3,28,13,6.5,242 if on else 72);box(634+15*on,y+5,9,9,4.5,15 if on else 190)
def figure(age):
 p=smooth((age-.12)/2.12);size=1-.98*p
 x=480+3*math.sin(age*5)*math.sin(math.pi*p);y=248+9*p
 def rect(a,b,w,h,c):
  if size<.07:return
  d.rectangle([2*(x+a*size),2*(y+b*size),2*(x+(a+w)*size),2*(y+(b+h)*size)],fill=(c,c,c))
 rect(-4,-14,3.8,14,130);rect(0,-14,4,14,105);rect(-5,-29,10,15,218)
 for side in [-1,1]:
  theta=1.9*math.sin(math.pi*p)
  a=x+side*6*size;b=y-27*size
  d.line([2*a,2*b,2*(a+side*12*size*math.sin(theta)),2*(b+12*size*math.cos(theta))],fill=(176,)*3,width=max(1,round(size*8)))
 rect(-5,-39,10,10,176);rect(-5,-39,10,3,52);rect(-4,-34,2,1.5,33);rect(2,-34,2,1.5,33)
for frame in range(288):
 t=frame/24
 im=bg.copy();d=ImageDraw.Draw(im,'RGBA')
 txt(480,49,'P E A C E F U L     /     1 3 d . 4 5',10,211)
 if t<5.5:
  txt(480,82,'Ajuste livre do Viewmodel',18)
  header('Viewmodel','Posição das mãos',4)
  txt(303,184,'DO MÓDULO',8,153,'lm')
  for i,(name,start,end,lo,hi) in enumerate([('Lados',0,.32,-1.5,1.5),('Altura',0,-.17,-1.5,1.5),('Distância',0,.42,-1.5,1.5),('Escala',100,88,10,250),('Rotação',0,18,-180,180),('Altura da espada',100,55,1,100)]):
   y=197+22*i;row(y,name);val=start+(end-start)*smooth((t-.25-i*.61)/.86)
   v=(val-lo)/(hi-lo);pos=round(v*100)
   box(516,y+8,100,3,1.5,91);box(516,y+8,max(3,pos),3,1.5,240);box(511+pos,y+4,11,11,5.5,252)
   txt(626,y+10,format(val,'.2f').replace('.',',') if i<3 else str(round(val))+('°' if i==4 else '%'),8,238,'lm')
  row(329,'Ativar em')
  for i,name in enumerate(['Sempre','Um jogador','Multijogador']):capsule(463+i*65,331,64,name,i==0)
  txt(480,452,'Arraste para ajustar. Use as setas para refinar.',11)
 elif t<8.75:
  on=6.7<t<8.05
  txt(480,82,'Ícones opcionais no HUD',18)
  header('Ping','Latência do servidor',1)
  box(294,174,372,50,10,0,106);txt(303,183,'Prévia',8,160,'lm')
  width=68 if on else 52;box(480-width/2,191,width,15,7.5,0,126)
  if on:box(448,193,11,11,5.5,244);ic('ping',450,195,7,15)
  txt(480+6*on,198.5,'Ping  26 ms',8,230)
  txt(304,240,'APARÊNCIA',8,158,'lm')
  row(251,'Ícone');toggle(251,on);row(273,'Fundo')
  for j,v in enumerate([0,25,50,75]):capsule(498+40*j,275,38,str(v)+'%',v==50)
  row(295,'Borda');toggle(295,False);row(317,'Sombra do texto');toggle(317,True)
  txt(480,452,'Os ícones começam desligados.',11)
 else:
  txt(480,82,'Abismo',18);header('Kill Effect','Efeito no seu abate',2)
  box(294,174,372,84,10,255,34);txt(303,184,'Prévia',8,174,'lm')
  age=(t-8.75)*.84
  op=max(0,min(1,age*5)*min(1,(2.55-age)*2.5))
  figure(age)
  for i in range(120):
   if op<=0:break
   a=i*math.pi/32+age*1.4;r=op*(.82+.035*math.sin(6*a-4*age));h=.03
   if i>=64:
    p=((i-64)*.618+age*.82)%1;a=(i-64)*2.4+p*5.8+age;r=(1-p)*op;h=.04+(1-p)**2*1.6*op
   x=480+22*r*math.cos(a);y=248+22*(.35*math.sin(a)*r-h)
   d.ellipse([x*2-1.5,y*2-1.5,x*2+1.5,y*2+1.5],fill=(255,255,255,round(240*op)))
  txt(304,274,'DO MÓDULO',8,173,'lm');row(286,'Estilo')
  for j,n in enumerate(['abismo','raio','pétalas','buraco','almas','lâminas','galáxia','sortear','gelo','inferno','glitch']):
   capsule(302+(j%8)*44,306+j//8*17,43,n,j==0)
  row(342,'Tamanho')
  for j,n in enumerate(['75%','100%','125%','150%']):capsule(488+j*43,344,42,n,j==1)
  txt(480,452,'A cópia visual acompanha o efeito desde o abate.',11)
 txt(480,505,'Simulação em GUI 2    ·    Sem captura do jogo ou medição de FPS',9,194)
 small=im.resize((960,540),Image.Resampling.LANCZOS)
 if frame in (118,150,173,233):small.save(out.parent/f'work/etapa45-{frame}.png')
 proc.stdin.write(small.tobytes())
proc.stdin.close();assert proc.wait()==0
file.with_suffix('.html').write_text('<meta charset="UTF-8"><title>Peaceful · GUI 2</title><body style="background:#101010;display:grid;place-items:center;margin:0"><video style="width:min(960px,100%)" controls autoplay muted loop playsinline src="data:video/mp4;base64,'+base64.b64encode(file.read_bytes()).decode()+'"></video>','utf8')


