"""Gera a logo e os botões do menu (2x, para GUI 2)."""
import pathlib
from PIL import Image,ImageDraw,ImageFont,ImageFilter,ImageChops
A=pathlib.Path(__file__).parent/'mod/src/main/resources/assets/peaceful'; T=A/'textures/menu'
def save(im,n): im.save(T/f'{n}.png'); (T/f'{n}.png.mcmeta').write_text('{"texture":{"blur":true}}')
def pill(n,fill,edge,glow=False):
    k=4; im=Image.new('RGBA',(128*k,64*k)); d=ImageDraw.Draw(im)
    if glow:
        d.rounded_rectangle((10*k,10*k,118*k,54*k),18*k,fill=(255,255,255,130)); im=im.filter(ImageFilter.GaussianBlur(6*k))
    else: d.rounded_rectangle((0,0,128*k-1,64*k-1),16*k,fill=fill,outline=edge,width=2*k)
    save(im.resize((128,64),Image.LANCZOS),n)
pill('btn',(12,13,16,185),(255,255,255,70)); pill('btn_on',(244,244,244,250),(255,255,255,255)); pill('glow',None,None,True)
k=2; W,H=520*k,300*k; im=Image.new('RGBA',(W,H))
def circ(r,**kw): ImageDraw.Draw(im).ellipse((W/2-r,100*k-r,W/2+r,100*k+r),**kw)
halo=Image.new('RGBA',(W,H)); ImageDraw.Draw(halo).ellipse((W/2-96*k,4*k,W/2+96*k,196*k),fill=(255,255,255,70)); im.alpha_composite(halo.filter(ImageFilter.GaussianBlur(16*k)))
r=82*k; ph=Image.open(pathlib.Path(__file__).parent/'src/img/sigla.png').convert('L').resize((2*r,2*r),Image.LANCZOS).convert('RGBA')
m=Image.new('L',(2*r,2*r)); ImageDraw.Draw(m).ellipse((0,0,2*r-1,2*r-1),fill=255); ph.putalpha(m); im.alpha_composite(ph,(W//2-r,100*k-r))
circ(82*k,outline=(255,255,255,255),width=3*k); circ(92*k,outline=(255,255,255,110),width=k)
def word(s,z,y,gap,font,c):
    f=ImageFont.truetype(str(A/f'font/{font}.ttf'),z*k); ws=[f.getlength(ch) for ch in s]; total=sum(ws)+gap*k*(len(s)-1)
    layer=Image.new('RGBA',(W,H)); d=ImageDraw.Draw(layer); x=(W-total)/2
    for ch,w in zip(s,ws): d.text((x,y*k),ch,font=f,fill=c,anchor='lm'); x+=w+gap*k
    sh=Image.new('RGBA',(W,H)); sh.putalpha(layer.getchannel('A').filter(ImageFilter.GaussianBlur(5*k))); im.alpha_composite(sh); im.alpha_composite(layer)
    return total
word('PEACEFUL',50,232,12,'semi',(255,255,255,255))
t=word('CLIENT',17,274,14,'medium',(200,202,208,255))
d=ImageDraw.Draw(im)
for a in (-1,1): d.line((W/2+a*(t/2+16*k),274*k,W/2+a*(t/2+90*k),274*k),(255,255,255,120),2*k)
save(im.resize((520,300),Image.LANCZOS),'logo')

def card(n,w,h,rad,top,bot,edge,glow=False):
    k=4; size=(w*k,h*k); g=Image.linear_gradient('L').resize(size)
    im=Image.composite(Image.new('RGBA',size,bot),Image.new('RGBA',size,top),g)
    m=Image.new('L',size); d=ImageDraw.Draw(m)
    if glow:
        d.rounded_rectangle((14*k,14*k,(w-14)*k,(h-14)*k),rad*k,fill=150)
        im=Image.new('RGBA',size,(255,255,255,0)); im.putalpha(m.filter(ImageFilter.GaussianBlur(8*k)))
    else:
        d.rounded_rectangle((0,0,w*k-1,h*k-1),rad*k,fill=255); im.putalpha(ImageChops.multiply(im.getchannel('A'),m))
        e=ImageDraw.Draw(im); e.rounded_rectangle((0,0,w*k-1,h*k-1),rad*k,outline=edge,width=2*k)
        if edge[3]<255: e.line((rad*k,3*k,(w-rad)*k,3*k),(255,255,255,90),k)
    save(im.resize((w,h),Image.LANCZOS),n)
for n,w,h,r in (('card',340,192,26),('orb',72,72,36)):
    card(n,w,h,r,(44,46,52,215),(8,9,11,225),(255,255,255,80))
    card(n+'_on',w,h,r,(255,255,255,255),(208,211,218,250),(255,255,255,255))
card('card_glow',372,224,34,0,0,(0,0,0,0),True); card('orb_glow',104,104,50,0,0,(0,0,0,0),True)
