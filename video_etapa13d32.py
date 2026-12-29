# Vídeo 13d.32: busca e favoritos no Multijogador (simulação em GUI 2)
import sys,subprocess,base64,pathlib,tempfile
from PIL import Image,ImageDraw,ImageFont,ImageEnhance
raiz=pathlib.Path(__file__).parent; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True)
bg=ImageEnhance.Brightness(Image.open(raiz/'mod/src/main/resources/assets/peaceful/textures/menu/fundo.png').convert('L').resize((960,540))).enhance(.45).convert('RGBA')
def F(t): return ImageFont.truetype('DejaVuSans.ttf',t)
S=[('Vila Serena','vila.exemplo.net'),('Bosque','bosque.exemplo.net'),('Ilhas do Norte','ilhas.exemplo.net'),('Sobrevivência','sobre.exemplo.net')]
tmp=pathlib.Path(tempfile.mkdtemp())
for f in range(120):
    t=f/15; im=bg.copy(); d=ImageDraw.Draw(im,'RGBA')
    q='ilhas'[:max(0,min(5,int((t-3.5)*5)))] if t<6 else ''
    fav={'bosque.exemplo.net'} if t>2 else set()
    l=sorted([s for s in S if q in (s[0]+s[1]).lower()],key=lambda s:s[1] not in fav)
    d.text((480,38),'Servidores',font=F(18),fill='#f4f6f5',anchor='mm')
    d.rounded_rectangle((160,64,800,104),16,fill=(255,255,255,48))
    d.text((176,84),q+'_' if q else 'Digite para buscar',font=F(16),fill='#f4f6f5' if q else '#8a918f',anchor='lm')
    for i,(n,a) in enumerate(l):
        k=max(0,min(1,(t-i*.08)/.35))
        if not k: continue
        x=160+int((1-k)**2*80); y=120+i*60
        d.rounded_rectangle((x,y,x+640,y+52),16,fill=(255,255,255,32))
        d.text((x+16,y+8),n,font=F(16),fill='#f4f6f5'); d.text((x+16,y+30),a,font=F(14),fill='#9aa19f')
        d.text((x+612,y+26),'★' if a in fav else '☆',font=F(20),fill='#f4f6f5',anchor='mm')
    for x,n in ((160,'Lista completa'),(488,'Voltar')):
        d.rounded_rectangle((x,480,x+312,520),16,fill=(255,255,255,32)); d.text((x+156,500),n,font=F(16),fill='#f4f6f5',anchor='mm')
    cx,cy=(770,146) if t<2.8 else (600,84)
    if 1<t<6: d.polygon([(cx,cy),(cx,cy+22),(cx+6,cy+17),(cx+15,cy+16)],fill='white',outline='black')
    d.text((950,532),'Simulação · GUI 2 · não é o jogo',font=F(11),fill='#b4b4b4',anchor='rm')
    im.convert('RGB').save(tmp/f'{f:04d}.png')
    if f==45: im.convert('RGB').resize((640,360)).save('/tmp/q.png')
m=out/'etapa13d32-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate','15','-i',str(tmp/'%04d.png'),'-c:v','libx264','-pix_fmt','yuv420p','-crf','30',str(m)],check=True)
(out/'etapa13d32-video.html').write_text('<!doctype html><meta charset="utf-8"><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;max-height:100vh" src="data:video/mp4;base64,'+base64.b64encode(m.read_bytes()).decode()+'"></video>',encoding='utf-8')
