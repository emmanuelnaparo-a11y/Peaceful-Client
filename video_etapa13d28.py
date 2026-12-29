# Vídeo 13d.28: Target HUD novo (simulação)
import sys,subprocess,base64,pathlib,tempfile
from PIL import Image,ImageDraw,ImageFilter,ImageFont,ImageEnhance
raiz=pathlib.Path(__file__).parent; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True)
bg=ImageEnhance.Brightness(Image.open(raiz/'src/img/fundo.png').convert('L').resize((960,540)).filter(ImageFilter.GaussianBlur(6))).enhance(.45).convert('RGB')
def fonte(t):
    try: return ImageFont.truetype('DejaVuSans.ttf',t)
    except OSError: return ImageFont.load_default()
FPS=15; tmp=pathlib.Path(tempfile.mkdtemp())
def tx(d,x,y,s,t=9,c=(244,246,245,255),m='la'): d.text((x,y),s,font=fonte(t),fill=c,anchor=m)
def cabeca(t_=8):  # rosto de exemplo desenhado aqui; no jogo é a skin do alvo
    h=Image.new('RGB',(8,8),(176,150,132)); d=ImageDraw.Draw(h)
    d.rectangle((0,0,7,1),fill=(52,44,40)); d.point([(0,2),(7,2),(0,3),(7,3)],fill=(52,44,40))
    d.point([(1,4),(6,4)],fill=(240,240,240)); d.point([(2,4),(5,4)],fill=(40,44,52)); d.rectangle((3,6,4,6),fill=(110,84,74))
    return h.resize((26,26),Image.NEAREST)
def cartao(vida,rastro,dist):
    c=Image.new('RGBA',(150,34),(0,0,0,0)); d=ImageDraw.Draw(c)
    d.rounded_rectangle((0,0,149,33),3,fill=(8,9,11,150))
    c.paste(cabeca(),(4,4)); tx(d,36,4,'Jogador'); tx(d,36,15,'%.1f HP   12 arm.   %.1f m'%(vida*20,dist),8,(169,175,173,255))
    d.rectangle((36,27,143,29),fill=(255,255,255,48)); d.rectangle((36,27,36+int(107*rastro),29),fill=(255,255,255,112)); d.rectangle((36,27,36+int(107*vida),29),fill=(244,246,245,255))
    return c
vida=rastro=1.0
for f in range(FPS*10):
    t=f/FPS; im=bg.copy().convert('RGBA'); d=ImageDraw.Draw(im,'RGBA')
    alvo=1.0 if t<1 else .75 if t<2 else .45 if t<3 else .2 if t<4.5 else .8
    vida+=(alvo-vida)*.6; rastro=vida if rastro<vida else rastro+(vida-rastro)*.18
    editor=t>=5
    k=max(0,min(1,(t-6)/2.5)); k=k*k*(3-2*k)
    x,y=int(530+(150-530)*k),int(285+(130-285)*k)
    escala=2
    c=cartao(vida,rastro,2.8).resize((150*escala,34*escala),Image.NEAREST)
    a=1 if t>.4 else t/.4
    im.alpha_composite(c,(x+int((1-a)*40),y))
    d=ImageDraw.Draw(im,'RGBA')
    d.line((474,270,486,270),fill=(255,255,255,200)); d.line((480,264,480,276),fill=(255,255,255,200))
    if editor:
        d.rectangle((x-2,y-2,x+301,y+69),outline=(255,255,255,255 if 0<k<1 else 100))
        tx(d,480,500,'Editor de HUD: arraste para mover, role para mudar o tamanho',14,m='mm')
    tx(d,480,40,'Novo Target HUD' if not editor else 'Móvel no editor',22,m='mm')
    tx(d,950,528,'Simulação · GUI 2 · não é o jogo',11,(180,180,180,255),'rm')
    im=im.convert('RGB'); im.save(tmp/f'{f:04d}.png')
    if f in (int(FPS*2.6),int(FPS*9)): im.resize((480,270)).save(f'/tmp/q{int(f>FPS*5)}.jpg')
mp4=out/'etapa13d28-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate',str(FPS),'-i',str(tmp/'%04d.png'),'-c:v','libx264','-pix_fmt','yuv420p','-crf','30',str(mp4)],check=True)
(out/'etapa13d28-video.html').write_text('<!doctype html><meta charset="utf-8"><title>13d.28</title><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;max-height:100vh" src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'"></video>',encoding='utf-8')
