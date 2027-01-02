"""Peaceful 13d.102. Facetas coloridas em coordenadas locais, compartilhadas com o launcher."""
from math import *
from pathlib import Path
from PIL import Image
import json
a=Path('mod/src/main/resources/assets/peaceful')
styles='Luna Solar Jade Coral Polar Violeta Rubi Ouro Prisma Eclipse'.split()
palettes=['171943 5257bd a4c6ff fffeff','501825 d4411c ff9917 fff9ad','062b3d 067566 26e6aa d5ffdf','531c48 c0476d ff849e fff0d8','162d53 338bc8 88faff ffffff','251344 6335bd c876ff fce4ff','330f26 9c1333 ff2550 ffdac3','522240 b36223 ffd24e fffbe3','252057 6257ed 49e9ff ffc8fd','100f1d 383468 b58bff fdf0c3']
def mix(c,d,t):
 t=max(0,min(1,t))
 return sum(round((1-t)*(c>>b&255)+t*(d>>b&255))<<b for b in (16,8,0))
def face(col,*v):
 if len(v)==3:v=(*v,v[-1])
 assert len(v)==4
 q.append([col]+[round(x,5) for p in v for x in p])
def mid(A,B,t):return tuple(x+(y-x)*t for x,y in zip(A,B))
# Tapered, ridged shard. Both sides have actual depth and individually shaded facets.
def shard(A,B,w,d,col,peak=.42):
 x,y,z=mid(A,B,peak)
 u,v,r=[b-a for a,b in zip(A,B)]
 n=hypot(u,v)
 if n<.00001:return
 e=[(x-v*w/n,y+u*w/n,z),(x,y,z+d),(x+v*w/n,y-u*w/n,z),(x,y,z-d)]
 for j in range(4):
  k=(j+1)%4
  c=mix(col,0,[.03,.23,.48,.31][j])
  face(c,A,e[j],e[k]);face(mix(c,white,.31 if j in (0,3) else .09),B,e[k],e[j])
def strip(A,B,w,col):
 dx,dy=B[0]-A[0],B[1]-A[1];n=hypot(dx,dy) or 1
 def p(t,s):return (t[0]-dy*w*s/n,t[1]+dx*w*s/n,t[2])
 face(col,p(A,-1),p(B,-1),p(B,1),p(A,1))
def gem(x,y,z,r,col):shard((x,y-r,z),(x,y+r,z),r*.69,.5*r,col,.48)
def ring(x,y,z,r,w,n,col,tilt=0,points=0,amp=0,span=1,phase=0):
 def p(j,b):
  t=phase+tau*j/n*span
  k=r+w*b+amp*cos(points*t)
  return x+k*cos(t),y+k*sin(t)*tilt,z+k*sin(t)
 for j in range(n):
  face(mix(col,white,.45*(.5+.5*sin(3*j*tau/n))),p(j,-1),p(j,1),p(j+1,1),p(j+1,-1))
def ray(t,r,y,z=0):return r*cos(t),y,z+r*sin(t)
out={k:[] for k in ['wings','halo','mask','crown','coat','aura','steps','cape']}
frames=[]
for i,pal in enumerate(palettes):
 dark,base,c,white=[int(x,16) for x in pal.split()]
 def hue(k):return [0xf779aa,0xffb76e,0xffef98,0x6ee8a6,0x46d5ff,0x8b98ff,0xca87ff][k%7] if i==8 else c
 q=[]
 # Independent flight profiles: main span, lift, primary length, sweep and feather count.
 span,lift,length,sweep,n=[(1.1,.7,1,.34,10),(1.05,.82,.85,.47,9),(.94,.6,1,.32,7),(.96,.53,.72,.45,8),(1.12,.68,.94,.4,12),(.99,.58,.7,.45,8),(1.11,.53,.96,.24,7),(1,.81,1.08,.26,12),(1.12,.62,.86,.36,9),(1.06,.69,1.04,.31,8)][i]
 for s in [-1,1]:
  def pt(x,y,z=0):return (s*x,y,-.175-.14*x+z)
  root=pt(.12,1.28)
  if i in (3,5):
   for row in range(2):
    for j in range(9):
     u=j/8;angle=(.15+u*1.07) if row==0 else (-.06-u*1.20)
     rad=(.58+.48*sin(pi*u)**.72) if not row else (.45+.38*sin(pi*u)**.8)
     if i==5:rad+=.09*cos(u*4*pi)
     def fan(k,off):return pt(.16+rad*k*cos(angle),1.22+rad*k*sin(angle),off)
     shard(root,fan(1,0),.11,.033,dark)
     shard(fan(.18,.04),fan(.9,.04),.076,.014,mix(base,c,u),.62)
     if j%2==1:gem(*fan(.76,.072),.034,white)
  else:
   def ridge(t,z=0):return pt(.12+(span-.12)*t,1.28+lift*(t**.69)+.09*sin(pi*t*2),z)
   for j in range(n):
    u=j/(n-1);A=ridge(.11+.84*u)
    h=length*(1-.64*u)+(.1 if j%2 else 0)
    tip=pt(.29+u*(span-.22)+sweep*sin(pi*u)*.5,1.27+lift*u-h)
    if i in (6,9):
     tip=pt(.32+u*.84, .38+u*.78+(.15 if j%2 else 0))
     if j:face(base,prev,A,tip,mid(prevTip,tip,.48));face(dark,prev,mid(prevTip,tip,.48),prevTip)
     prev,prevTip=A,tip
    feather=hue(j) if i!=9 else base
    shard(A,tip,.112 if i!=4 else .078,.046,mix(dark,feather,.55+.42*u),.46)
    B=mid(A,tip,.74 if i in (2,4) else .55)
    for d in [-1,1]:
     def offset(t,h):return (t[0],t[1],t[2]+d*h)
     shard(offset(A,.036),offset(B,.046),.075,.022,mix(base,hue(j),.88),.38)
     strip(offset(A,.066),offset(B,.067),.009,white)
    if i in (1,4,7,8,9):shard(A,pt(.29+u*.97,A[1]+.18+(.08 if j%2 else 0)),.052,.036,hue(j))
   for j in range(9):shard(ridge(j/9),ridge((j+1)/9),.067,.074,mix(white,c,j/9))
   shard(ridge(.65),pt(1.23,1.42+lift),.084,.06,white)
  gem(*pt(.185,1.29,.047),.128,c)
 out['wings'].append(q)
 q=[]
 m=[3,12,5,6,8,4,7,10,9,2][i]
 ring(0,2.07,0,.355,.019,56,base,.11,m,.045 if i in (2,3,5,8) else 0)
 ring(0,2.09,0,.274,.009,48,c,-.09,span=.76 if i in (0,9) else 1)
 for j in range(m):
  t=tau*j/m;v=.375+.045*(j%2)
  gem(*ray(t,v,2.085),.102 if i in (0,5,9) else .056,hue(j))
  if i in (1,4,7,8):shard(ray(t,.32,2.09),ray(t,.53,2.18),.025,.024,white)
 out['halo'].append(q)
 q=[]
 # Face guard. Cheek plates below the eye line, separate side straps.
 for s in [-1,1]:
  def front(x,y,d=0):return (s*x,y,.288+.053*(1-x/.26)+d)
  chin=1.34+.02*(i%4)
  face(dark,front(0,1.54),front(.266,1.515),front(.245,1.395),front(0,chin))
  face(base,front(.266,1.515),(s*.266,1.53,-.12),(s*.266,1.46,-.13),front(.266,1.41))
  strip(front(.005,1.54,.01),front(.265,1.515,.01),.011,c)
  for j in range([2,4,3,3,5,2,4,3,5,2][i]):
   x=.042+j*.041
   shard(front(x,1.50,.014),front(x+.03,chin+.01+.043*(j%2)+.09*x,.02),.016,.009,hue(j))
  shard(front(.15,1.44,.026),front(.30,1.57+.028*(i%3),.022),.035,.019,c)
  if i in (1,2,4,6,7,9):
   shard(front(.235,1.50),front(.315,1.74+.05*(i%3)),.046,.036,base)
   strip(front(.218,1.64,.01),front(.044,1.615,.01),.012,c)
  if i in (0,3,5,8):gem(*front(.208,1.504,.04),.041,white)
 gem(0,1.504,.365,.04,white)
 out['mask'].append(q)
 q=[]
 def band(t,y,r=.275):
  k=r/max(abs(cos(t)),abs(sin(t)))
  return k*cos(t),y,k*sin(t)
 for j in range(32):
  t=tau*j/32;u=t+tau/32
  face(mix(base,c,(j%4)/5),band(t,1.776),band(t,1.856),band(u,1.856),band(u,1.776))
  strip(band(t,1.79,.281),band(u,1.79,.281),.009,white)
 n=[6,12,8,10,14,5,9,8,7,4][i]
 for j in range(n):
  t=pi/2+tau*j/n
  h=.11+.09*(j%2==0)+.035*(i%3)
  shard(band(t,1.796),band(t,1.84+h,.3+.03*(i%2)),.086,.055,hue(j))
  gem(*band(t,1.865,.313),.052,white if j%2 else base)
 for s in [-1,1]:
  if i in (0,5,7,9):
   for j in range(3):shard((s*.25,1.8,.14),(s*(.53-.063*j),1.87+.079*j,.08),.044,.035,mix(c,white,j*.36))
 gem(0,1.892,.344,.081,c)
 out['crown'].append(q)
 q=[]
 for s in [-1,1]:
  def coat(x,y,z=.156):return s*x,y,z
  face(dark,coat(0,.662),coat(.256,.662),coat(.256,1.35),coat(0,1.35))
  face(base,coat(.255,1.34),coat(.255,.69),coat(.255,.69,-.16),coat(.255,1.34,-.16))
  strip(coat(.242,.67,.17),coat(.242,1.31,.17),.014,c)
  strip(coat(0,.683,.17),coat(.247,.683,.17),.012,c)
  strip(coat(.02,.677,.167),coat(.02,1.28,.167),.009,base)
  shard(coat(.015,1.008,.175),coat(.218,1.391,.17),.067,.03,c,.65)
  if i in (0,4,7):
   for j in range(3):
    strip(coat(.095,.73+j*.07,.18),coat(.22,.795+j*.07,.18),.012,white)
  if i in (1,5,9):
   for j in range(4):
    shard(coat(.215,.68,.185),coat(.055+j*.045,.84+.12*cos(j),.19),.024,.009,mix(base,c,j/4))
  if i in (2,3,8):
   for j in range(4):
    gem(*coat(.173+.04*cos(j*2),.753+j*.067,.19),.044,hue(j))
  if i==6:strip(coat(.225,1.01,.184),coat(.055,.709,.184),.029,c)
  for j in range(3+i%3):gem(*coat(.077,.752+j*.061,.181),.019,white)
  for j in range(2+i%3):
   shard(coat(.18,1.32-j*.038,.02),coat(.54+.04*(i%3),1.39-.087*j,.015),.079,.207,mix(base,hue(j),1-j*.28))
  for j in range(3):
   x=.035+j*.081;end=.19+.047*((j+i)%4)+.16*(i%2)
   shard(coat(x,1.19,-.16),coat(x+.076,end,-.25),.09,.034,base if j==1 else dark)
   strip(coat(x,.89,-.213),coat(x+.076,end,-.264),.009,hue(j))
 face(dark,(-.25,.67,-.16),(.25,.67,-.16),(.25,1.33,-.16),(-.25,1.33,-.16))
 gem(0,1.15,.215,.075,c)
 out['coat'].append(q)
 q=[]
 for k in range(2 if i!=8 else 3):
  def path(t):
   b=t+pi*k;r=.72+.084*cos(m*t)
   return r*cos(b),.78+.59*sin(t*(1+i%3)+k*.65),r*sin(b)
  for j in range(42):
   t=tau*j/42;u=t+tau/42
   if (j+i)%7<5:strip(path(t),path(u),.01+(.006 if j%2 else 0),hue(j//6))
   if j%5==0:gem(*path(t),.061,white if j%2 else c)
 out['aura'].append(q)
 q=[]
 for j in range(m):
  t=tau*j/m;w=.24 if m>4 else .54
  face(hue(j),ray(t,.02,.017),ray(t-w,.084,.017),ray(t,.16,.017),ray(t+w,.084,.017))
 ring(0,.015,0,.15,.009,24,white,0,m,.017,span=.72 if i%2==0 else 1)
 out['steps'].append(q)

 # Eight frames per emblem. Keep the cape editor's original 10 × 16 UV area.
 marks=[
 ['0011100','0110000','1100001','1100000','1110000','0111011','0011110'],
 ['1001001','0100010','0011100','1011101','0011100','0100010','1001001'],
 ['0000001','0001111','0011101','0111010','0110100','0011000','0100000'],
 ['0001000','0011100','1101011','1110111','0101010','0110110','0100010'],
 ['1001001','0101010','0011100','1111111','0011100','0101010','1001001'],
 ['1000001','1101011','0111110','0011100','0111110','0101010','1000001'],
 ['0001000','0011100','0011100','0111110','1101111','0111110','0011100'],
 ['0001000','1001001','1101011','1111111','0111110','0000000','0111110'],
 ['0001000','0010100','0100010','1001001','0100010','0010100','0001000'],
 ['0011100','0100010','1000001','1001001','1000001','0100010','0011100']]
 layer=[]
 for f in range(8):
  img=Image.new('RGBA',(64,32),tuple(dark>>b&255 for b in (16,8,0))+(255,))
  frame=[]
  for x in range(10):
   for y in range(16):
    sh=.5+.5*cos(tau*(y/14+x/12-f/8))
    col=mix(dark,base,.13+.49*sh)
    if x in [0,9] or y in [0,15]:col=mix(base,hue(y//3),sh)
    if y==13-min(abs(x-4),abs(x-5)):col=mix(base,c,.4)
    if 1<=x<=8 and 3<=y<10 and marks[i][y-3][x-1-(x>=5)]=='1':col=mix(hue(y-3),white,sh)
    if (x*9+y*5+i*17)%43==f and y>10:col=white
    frame.append(col)
    for u in [1,12]:img.putpixel((x+u,y+1),tuple(col>>b&255 for b in (16,8,0))+(255,))
  img.save(a/f'textures/capes/s{i}_{f}.png')
  layer.append(frame)
 out['cape'].append(layer)
for k,v in out.items():
 assert len(set(map(str,v)))==10
 print(k,max(map(len,v)))
data=json.dumps(out,separators=(',',':'))
(a/'atelier.json').write_text(data)
Path('src/atelier.js').write_text('const STYLES='+json.dumps(styles)+',MESH='+data+';')
