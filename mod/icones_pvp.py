"""Ícones vetoriais dos recursos PvP e HUD. Gera as texturas do projeto em 96 px."""
from PIL import Image, ImageDraw
from pathlib import Path
from math import pi,sin,cos
folder=Path(__file__).parent/'src/main/resources/assets/peaceful/textures/gui'
def line(*pairs,w=2):
 pts=[(int(x*16),int(y*16)) for x,y in zip(pairs[::2],pairs[1::2])]
 d.line(pts,fill='white',width=int(w*16),joint='curve')
 for x,y in pts:
  r=int(w*8)-1
  d.ellipse((x-r,y-r,x+r,y+r),fill='white')
def rect(x,y,r,b,corner=2):
 d.rounded_rectangle((16*x,16*y,16*r,16*b),radius=16*corner,outline='white',width=28)
def circle(x,y,r):
 d.ellipse(((x-r)*16,(y-r)*16,(x+r)*16,(y+r)*16),outline='white',width=29)
def star(x,y,r):
 pts=[]
 for i in range(9):
  a=i*pi/4;v=r if i%2==0 else r*.32
  pts.extend([x+v*cos(a),y+v*sin(a)])
 line(*pts,w=1.55)
def save(name):
 global im,d
 if name:
  im.resize((96,96),Image.Resampling.LANCZOS).save(folder/(name+'.png'))
  (folder/(name+'.png.mcmeta')).write_text('{"texture":{"blur":true,"clamp":true}}')
 im=Image.new('RGBA',(384,384));d=ImageDraw.Draw(im)
save('')
line(3,16,9,10,13,14,21,5);line(14,5,21,5,21,12);line(3,21,21,21);save('streaks')
for s in [1,-1]:
 line(12+9*s,3,12+8*s,8,12-4*s,18,12-6*s,16,12+4*s,4,12+9*s,3,w=1.65)
 line(12-2*s,20,12-8*s,14);line(12-5*s,17,12-9*s,21)
save('killfeed')
circle(7,7,4);circle(17,7,4);line(2,19,2,17,5,14,9,14);line(15,14,19,14,22,17,22,19);line(12,14,12,21);save('rival')
line(3,10,6,5,12,3,18,5,21,10,20,16,16,20,10,21,5,18);line(3,4,3,10,9,10);line(12,8,10,13,15,12,12,17);save('revenge')
rect(3,3,21,21,3);line(8,16,8,13);line(12,16,12,8);line(16,16,16,11);save('recap')
line(4,5,9,5,12,3,15,5,20,5,19,12,15,14,15,21,9,21,9,14,5,12,4,5);line(8,9,9,9);line(15,9,16,9);line(2,15,5,17);line(22,15,19,17);save('tracker')
line(3,6,8,11,12,4,16,11,21,6,19,16,5,16,3,6);line(6,20,18,20);save('victory')
line(5,21,5,3,13,3,15,6,21,6,21,15,14,15,12,12,5,12);save('milestone')
circle(12,14,8);line(10,2,14,2);line(12,6,12,3);line(18,8,20,6);line(12,14,15,10);save('combotime')
line(3,10,5,5,9,3,15,3,19,5,21,10,20,15,17,16,17,21,7,21,7,16,4,15,3,10);circle(8,11,2);circle(16,11,2);line(12,18,12,21);save('lastdeath')
circle(12,12,10);circle(12,12,6);line(9,10,11,9);save('pearl')
line(3,7,12,2,21,7,12,12,3,7);line(3,12,12,17,21,12);line(3,17,12,22,21,17);save('watermark')
line(4,17,6,13,6,9,8,5,12,3,16,5,18,9,18,13,20,17,4,17);line(10,20,12,21,14,20);save('history')
circle(12,12,10);line(7,17,10,10,17,7,14,14,7,17);save('direction')
for x,y in [(1,1),(1,-1),(-1,1),(-1,-1)]:line(12+x*4,12+y*4,12+x*9,12+y*9)
save('marker')
rect(2,4,22,20);line(3,9,21,9);line(6,5,8,8);line(12,5,14,8);line(18,5,20,8);line(10,12,14,14,10,16,10,12,w=1.6);save('cinema')
line(4,20,19,4,21,3,20,8,10,17);line(4,12,12,20);line(3,8,6,5,12,3,w=1.4);save('trail')
star(9,13,8);star(18,6,4);star(19,18,3);save('sky')
circle(12,12,5);line(3,12,4,7,8,4,12,3);line(21,12,20,17,16,20,12,21);star(18,6,3);star(6,18,3);save('aura')
rect(4,3,10,13,3);line(6,16,9,16);rect(14,8,20,18,3);line(15,21,18,21);save('steps')
line(4,14,2,10,4,7,8,7,10,4,15,4,18,8,21,9,22,12,20,14);line(9,13,7,17);line(14,15,11,21);line(18,16,16,20);save('weather')
for s in [1,-1]:
 line(12+s,11,12+s*10,3,12+s*9,11,12+s*6,18,12+s*2,21,12+s,11)
 line(12+s*4,14,12+s*8,11)
save('wings')
line(12,21,3,12,3,7,6,4,9,4,12,7,15,4,18,4,21,7,21,12,12,21);line(7,12,10,12,11,10,13,14,14,12,17,12,w=1.4);save('life')
rect(2,3,10,11);rect(14,3,22,16);rect(2,15,10,21);line(15,20,21,20);save('design')
rect(3,3,17,16);circle(10,8,2);line(7,13,9,12,11,12,13,13);line(7,20,21,20,21,7);save('autohud')
