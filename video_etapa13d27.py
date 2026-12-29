# Vídeo 13d.27: ajustes de Waypoints, Teclas e Target HUD (simulação)
import sys,subprocess,base64,pathlib,tempfile
from PIL import Image,ImageDraw,ImageFilter,ImageFont,ImageEnhance
raiz=pathlib.Path(__file__).parent; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True)
bg=ImageEnhance.Brightness(Image.open(raiz/'src/img/fundo.png').convert('L').resize((960,540)).filter(ImageFilter.GaussianBlur(6))).enhance(.45).convert('RGB')
def fonte(t):
    try: return ImageFont.truetype('DejaVuSans.ttf',t)
    except OSError: return ImageFont.load_default()
FPS=15; tmp=pathlib.Path(tempfile.mkdtemp())
def cx(d,x,y,w,h,a=170,o=50): d.rounded_rectangle((x,y,x+w,y+h),8,fill=(10,11,13,a),outline=(255,255,255,o))
def tx(d,x,y,s,t=15,c=(244,246,245),m='mm'): d.text((x,y),s,font=fonte(t),fill=c,anchor=m)
for f in range(FPS*12):
    t=f/FPS; im=bg.copy(); d=ImageDraw.Draw(im,'RGBA'); cena=int(t//4)
    titulo=['Waypoints: distância, tamanho e tom','Teclas: três formas de marcar o aperto','Target HUD: escolha o que aparece'][cena]
    cx(d,230,30,500,52); tx(d,480,56,titulo,19)
    if cena==0:
        for i,(n,dist,cor,fd,tm,met) in enumerate([('Branco · 100%',42,(255,255,255),(8,9,11,128),17,True),('Cinza · 150%',318,(168,170,174),(8,9,11,128),25,True),('Preto · sem metros',77,(10,11,12),(244,246,245,128),17,False)]):
            x=200+i*280; y=260+int(6*__import__('math').sin(t*2+i)); s_='◆ %d m'%dist if met else '◆'; L=d.textlength(s_,font=fonte(tm))
            d.rectangle((x-L/2-4,y-tm*.7,x+L/2+4,y+tm*.7),fill=fd); tx(d,x,y,s_,tm,cor); tx(d,x,370,n,14,(190,192,196))
        tx(d,480,440,'Distância máxima: sem limite, 100 m, 500 m ou 2000 m',15)
    elif cena==1:
        apert=[0,1,2,3,4][int(t*3)%5]
        for i,modo in enumerate(['claro','cinza','borda']):
            ox=150+i*260
            for j,(k,px,py,w,h) in enumerate([('W',23,0,22,20),('A',0,21,22,20),('S',23,21,22,20),('D',46,21,22,20),('___',0,43,68,10)]):
                x,y=ox+px*2,190+py*2; down=j==apert
                fill=(10,11,13,150) if not down or modo=='borda' else ((128,131,136,224) if modo=='cinza' else (244,246,245,224))
                d.rectangle((x,y,x+w*2,y+h*2),fill=fill,outline=(244,246,245,255) if down and modo=='borda' else None,width=2)
                tx(d,x+w,y+h,k,15,(10,11,12) if down and modo=='claro' else (244,246,245))
            tx(d,ox+68,350,modo,15,(190,192,196))
    else:
        for i,(n,linhas) in enumerate([('Tudo (como antes)',['Vida 14.0 / 20','Armadura 12  |  2.8 m']),('Sem armadura',['Vida 14.0 / 20','2.8 m']),('Só o nome',[])]):
            x=110+i*260; h=36+len(linhas)*26; cx(d,x,210,220,h); tx(d,x+14,228,'Jogador',17,m='lm')
            for j,l in enumerate(linhas): tx(d,x+14,254+j*26,l,15,(200,202,206),'lm')
            tx(d,x+110,370,n,14,(190,192,196))
    tx(d,950,528,'Simulação · GUI 2 · não é o jogo',11,(180,180,180),'rm')
    im.save(tmp/f'{f:04d}.png')
    if f in (FPS*2,FPS*6,FPS*10): im.resize((320,180)).save(f'/tmp/q{cena}.jpg')
mp4=out/'etapa13d27-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate',str(FPS),'-i',str(tmp/'%04d.png'),'-c:v','libx264','-pix_fmt','yuv420p','-crf','30',str(mp4)],check=True)
(out/'etapa13d27-video.html').write_text('<!doctype html><meta charset="utf-8"><title>13d.27</title><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;max-height:100vh" src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'"></video>',encoding='utf-8')
