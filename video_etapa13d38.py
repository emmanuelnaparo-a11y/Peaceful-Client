"""Simulação em GUI 2 (tela lógica 480x270) do novo menu de pausa e HUD; não é o jogo.
As medidas repetem PauseMenu.java, MenuButtonMixin.java e Hud.java. Uso: python3 video_etapa13d38.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'; K=4
out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True); fr=pathlib.Path('/tmp/fr38'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
bg=Image.open(S/'src/img/fundo.png').convert('L').resize((480*K,270*K)).convert('RGBA')
font={z:ImageFont.truetype(str(A/'font/medium.ttf'),z*K) for z in (8,9)}
def width(s,z=9): return font[z].getlength(s)/K
def box(im,x,y,w,h,r,fill=None,line=None):
    l=Image.new('RGBA',im.size); d=ImageDraw.Draw(l)
    d.rounded_rectangle((x*K,y*K,(x+w)*K-1,(y+h)*K-1),r*K,fill=fill,outline=line,width=K//2 if line else 0); im.alpha_composite(l)
def text(im,s,x,y,c=(255,255,255),z=9): ImageDraw.Draw(im).text((x*K,(y-1)*K),s,font=font[z],fill=c)
def icon(im,n,x,y,s):
    a=Image.open(A/f'textures/gui/{n}.png').convert('RGBA').resize((int(s*K),int(s*K)),Image.LANCZOS).getchannel('A')
    i=Image.new('RGBA',a.size,(10,13,15,255)); i.putalpha(a); im.alpha_composite(i,(int(x*K),int(y*K)))
BOTOES=[('Voltar ao jogo',138,0,204),('Progressos',138,1,98),('Estatísticas',244,1,98),('Enviar feedback',138,2,98),('Reportar erros',244,2,98),('Opções...',138,3,98),('Abrir para LAN',244,3,98),('Salvar e sair do mundo',138,4,204)]
def menu(t):
    im=bg.copy(); box(im,0,0,480,270,0,(0,0,0,160))
    e=min(1,t/.22); rise=(1-e)**2*10; top=74
    box(im,122,22,236,184,18,(0,0,0,80)); box(im,122,18,236,184,18,(11,12,14,230),(255,255,255,56))
    name='P E A C E F U L'; bx=240-(width(name)+28)/2; by=top-48+rise
    im.alpha_composite(Image.open(A/'textures/gui/logo.png').convert('RGBA').resize((20*K,20*K),Image.LANCZOS),(int(bx*K),int(by*K))); text(im,name,bx+28,by+6)
    s='Menu do jogo'; text(im,s,240-width(s)/2,top-22,(142,146,148)); box(im,210,top-8,60,1,0,(255,255,255,64))
    hover=None if t<1 else [0,1,2,5,6,7][int((t-1)/.8)%6]
    for j,(s,x,row,w) in enumerate(BOTOES):
        y=top+row*24-(1 if j==hover else 0); on=j==hover
        box(im,x,y,w,20,10,(244,244,244,255) if on else (18,20,22,216),(255,255,255,52))
        text(im,s,x+(w-width(s))/2,y+6,(16,17,20) if on else (244,244,244))
        if w>=200: text(im,'›',x+w-20+(5 if on else 0),y+6,(16,17,20) if on else (138,140,144))
    info='Jogador  ·  Um jogador  ·  14:32  ·  5 módulos'; fw=width(info)+30; fx=240-fw/2; fy=210-rise
    box(im,fx,fy,fw,18,9,(11,12,14,230),(255,255,255,48)); box(im,fx+8,fy+6,6,6,3,(244,244,244,255)); text(im,info,fx+20,fy+5,(201,204,205))
    return im
def hud(t):
    im=bg.copy()
    for j,(n,s) in enumerate((('fps','FPS 144'),('ping','Ping 42 ms'),('coords','XYZ 128  64  -310'),('clock','14:32'))):
        e=min(1,max(0,(t-j*.12)/.3)); w=width(s)+28; x=4-(1-e)*24; y=4+j*19
        if e<=0: continue
        box(im,x,y,w,15,7.5,(8,9,11,150)); box(im,x+2,y+2,11,11,5.5,(244,244,244,240)); icon(im,n,x+4,y+4,7); text(im,s,x+17,y+4)
    return im
def quadro(im): 
    text(im,'Simulação em GUI 2 · não é o jogo',480-width('Simulação em GUI 2 · não é o jogo',8)-6,258,(190,190,190),8); return im.convert('RGB').resize((960,540),Image.LANCZOS)
for n in range(120):
    t=n/12; quadro(menu(t) if t<6.5 else hud(t-6.5)).save(fr/f'{n:04}.jpg',quality=90)
quadro(menu(1.9)).save(out/'etapa13d38-foto-menu.png',optimize=True); quadro(hud(2)).save(out/'etapa13d38-foto-hud.png',optimize=True)
mp4=out/'etapa13d38-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','26','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d38-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.38</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
