"""Simulação em GUI 2 (não é o jogo) com as texturas do mod. Uso: python3 video_etapa13d59.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont
A=pathlib.Path(__file__).parent/'mod/src/main/resources/assets'
S=A/'minecraft/textures/gui/sprites'; F=ImageFont.truetype(str(A/'peaceful/font/medium.ttf'),16)
t=lambda n,w,h:Image.open(S/f'{n}.png').convert('RGBA').resize((w*2,h*2),Image.LANCZOS)
bg=Image.open(A/'peaceful/textures/menu/fundo.png').convert('RGBA').resize((960,540))
fr=pathlib.Path('/tmp/f59'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir(); out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True)
for i in range(72):
    s=i/12; im=bg.copy(); d=ImageDraw.Draw(im)
    def barra(nome,y,p):
        im.alpha_composite(t(nome+'_background',182,5),(298,y))
        w=max(1,int(364*p)); im.alpha_composite(t(nome+'_progress',182,5).crop((0,0,w,10)),(298,y))
    d.text((480,22),'Chefe',font=F,fill='white',anchor='mm',stroke_width=1,stroke_fill='black')
    barra('boss_bar/white',36,max(.05,1-s/7))
    pulo=s>=3.5
    barra('hud/'+('jump_bar' if pulo else 'experience_bar'),480,min(1,(s-3.5)/2) if pulo else .15+.8*s/3.5)
    if not pulo: d.text((480,470),'27',font=F,fill='white',anchor='mm',stroke_width=2,stroke_fill='black')
    im.alpha_composite(t('hud/hotbar',182,22),(298,494)); im.alpha_composite(t('hud/hotbar_selection',24,23),(296,492))
    d.text((10,530),'Simulação, GUI 2 (não é o jogo)',font=F,fill='white',anchor='ls',stroke_width=1,stroke_fill='black')
    im.convert('RGB').save(fr/f'{i:04}.jpg',quality=92)
    if i==30: im.convert('RGB').save(out/'etapa13d59-foto.png')
mp4=out/'etapa13d59-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d59-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.59</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
