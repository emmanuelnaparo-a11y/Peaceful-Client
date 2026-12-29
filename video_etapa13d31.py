# Vídeo 13d.31: slots lisos, sem pixels (simulação em GUI 2)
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
def peca(d,x,y,i):  # ícones de exemplo, desenhados aqui; no jogo são os itens de verdade
    g=(214,216,220,255); e=(120,124,132,255)
    if i==0: d.rectangle((x+3,y+4,x+12,y+10),fill=g); d.rectangle((x+6,y+8,x+9,y+10),fill=(8,9,11,255))
    elif i==1: d.rectangle((x+4,y+3,x+11,y+13),fill=g); d.rectangle((x+2,y+3,x+13,y+6),fill=e)
    elif i==2: d.rectangle((x+4,y+3,x+11,y+6),fill=g); d.rectangle((x+4,y+6,x+6,y+13),fill=g); d.rectangle((x+9,y+6,x+11,y+13),fill=g)
    elif i==3: d.rectangle((x+3,y+8,x+6,y+12),fill=g); d.rectangle((x+9,y+8,x+12,y+12),fill=g)
    elif i==4: d.line((x+4,y+12,x+12,y+3),fill=g,width=2); d.line((x+3,y+9,x+7,y+13),fill=e,width=2)
    else: d.ellipse((x+5,y+2,x+10,y+7),fill=(232,190,70,255)); d.rectangle((x+3,y+8,x+12,y+10),fill=(232,190,70,255)); d.rectangle((x+6,y+10,x+9,y+14),fill=(232,190,70,255))
def cartao(vida,rastro,dist,usados=0):
    c=Image.new('RGBA',(166,56),(0,0,0,0)); d=ImageDraw.Draw(c)
    d.rounded_rectangle((0,0,165,55),3,fill=(8,9,11,150))
    c.paste(cabeca(),(4,4)); tx(d,36,4,'Jogador'); tx(d,36,15,'%.1f HP   %.1f m'%(vida*20,dist),8,(169,175,173,255))
    d.rectangle((36,27,159,29),fill=(255,255,255,48)); d.rectangle((36,27,36+int(123*rastro),29),fill=(255,255,255,112)); d.rectangle((36,27,36+int(123*vida),29),fill=(244,246,245,255))
    for i,x in enumerate((4,23,42,61,85,104,128)):
        pass
    tx(d,148,38,'x%d'%usados,8)
    return c
vida=rastro=1.0
for f in range(FPS*8):
    t=f/FPS; im=bg.copy().convert('RGBA'); d=ImageDraw.Draw(im,'RGBA')
    alvo=1.0 if t<1 else .75 if t<2 else .45 if t<3 else .2 if t<4.5 else .8
    vida+=(alvo-vida)*.6; rastro=vida if rastro<vida else rastro+(vida-rastro)*.18
    editor=t>=5
    k=max(0,min(1,(t-6)/2.5)); k=k*k*(3-2*k)
    x,y=int(530+(150-530)*k),int(285+(130-285)*k)
    escala=2
    c=cartao(vida,rastro,2.8,0 if t<4.5 else 1).resize((166*escala,56*escala),Image.NEAREST)
    # o jogo desenha a textura na resolução da tela (36 px em GUI 2), não nos pixels da GUI
    disco=Image.open(raiz/'mod/src/main/resources/assets/peaceful/textures/menu/slot.png').resize((36,36),Image.LANCZOS)
    for i,sx in enumerate((4,23,42,61,85,104,128)):
        c.alpha_composite(disco,(sx*2,66))
        ic=Image.new('RGBA',(18,18),(0,0,0,0)); peca(ImageDraw.Draw(ic),1,1,min(i,5))
        c.alpha_composite(ic.resize((36,36),Image.NEAREST),(sx*2,66))
    a=1 if t>.4 else t/.4
    im.alpha_composite(c,(x+int((1-a)*40),y))
    d=ImageDraw.Draw(im,'RGBA')
    d.line((474,270,486,270),fill=(255,255,255,200)); d.line((480,264,480,276),fill=(255,255,255,200))
    if editor:
        d.rectangle((x-2,y-2,x+333,y+113),outline=(255,255,255,255 if 0<k<1 else 100))
        tx(d,480,500,'Editor de HUD: arraste para mover, role para mudar o tamanho',14,m='mm')
    tx(d,480,40,'Slots lisos, sem pixels' if not editor else 'Móvel no editor',22,m='mm')
    tx(d,950,528,'Simulação · GUI 2 · não é o jogo',11,(180,180,180,255),'rm')
    im=im.convert('RGB'); im.save(tmp/f'{f:04d}.png')
    if f in (int(FPS*2.6),int(FPS*9)): im.resize((480,270)).save(f'/tmp/q{int(f>FPS*5)}.jpg')
mp4=out/'etapa13d31-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate',str(FPS),'-i',str(tmp/'%04d.png'),'-c:v','libx264','-pix_fmt','yuv420p','-crf','30',str(mp4)],check=True)
(out/'etapa13d31-video.html').write_text('<!doctype html><meta charset="utf-8"><title>13d.30</title><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;max-height:100vh" src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'"></video>',encoding='utf-8')
