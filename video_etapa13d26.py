# Vídeo 13d.26: como gerar o launcher no GitHub (ilustração, não é captura de tela)
import sys,subprocess,base64,pathlib,tempfile
from PIL import Image,ImageDraw,ImageFilter,ImageFont,ImageEnhance
raiz=pathlib.Path(__file__).parent; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True)
bg=ImageEnhance.Brightness(Image.open(raiz/'src/img/fundo.png').convert('L').resize((960,540)).filter(ImageFilter.GaussianBlur(6))).enhance(.45).convert('RGB')
def fonte(t):
    try: return ImageFont.truetype('DejaVuSans.ttf',t)
    except OSError: return ImageFont.load_default()
passos=[('1','Envie ao repositório','package.json e .github/workflows/launcher.yml'),('2','Actions  >  launcher','Run workflow'),
        ('3','Espere terminar','22 versões do mod, depois o launcher'),('4','Baixe PeacefulClient-Windows','Instalador ou portátil (.exe)')]
FPS=15; tmp=pathlib.Path(tempfile.mkdtemp())
for f in range(FPS*10):
    t=f/FPS; im=bg.copy(); d=ImageDraw.Draw(im,'RGBA')
    d.text((480,60),'Como gerar o launcher',font=fonte(32),fill='white',anchor='mm')
    for i,(n,a,b) in enumerate(passos):
        k=max(0,min(1,(t-.6-i*1.6)*2.5)); k=1-(1-k)**3
        if k<=0: continue
        y=110+i*95+int((1-k)*30); al=int(255*k)
        d.rounded_rectangle((200,y,760,y+78),14,fill=(14,15,17,int(205*k)),outline=(255,255,255,int(60*k)))
        d.ellipse((220,y+19,260,y+59),fill=(255,255,255,al)); d.text((240,y+39),n,font=fonte(20),fill=(12,12,14,al),anchor='mm')
        d.text((282,y+27),a,font=fonte(21),fill=(255,255,255,al),anchor='lm'); d.text((282,y+55),b,font=fonte(15),fill=(170,172,176,al),anchor='lm')
    d.text((950,528),'Ilustração · não é captura do GitHub',font=fonte(11),fill=(180,180,180,255),anchor='rm')
    im.save(tmp/f'{f:04d}.png')
    if f==FPS*9: im.save('/tmp/quadro.jpg')
mp4=out/'etapa13d26-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate',str(FPS),'-i',str(tmp/'%04d.png'),'-c:v','libx264','-pix_fmt','yuv420p','-crf','30',str(mp4)],check=True)
(out/'etapa13d26-video.html').write_text('<!doctype html><meta charset="utf-8"><title>13d.26</title><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;max-height:100vh" src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'"></video>',encoding='utf-8')
