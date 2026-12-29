"""Simulação em GUI 2 (não é o jogo) com as texturas do mod. Uso: python3 video_etapa13d63.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont,ImageEnhance
A=pathlib.Path(__file__).parent/'mod/src/main/resources/assets'; G=A/'minecraft/textures/gui'
F=ImageFont.truetype(str(A/'peaceful/font/medium.ttf'),16)
bg=ImageEnhance.Brightness(Image.open(A/'peaceful/textures/menu/fundo.png').convert('RGB').resize((960,540))).enhance(.45).convert('RGBA')
C=[('container/cartography_table','Mesa de cartografia',176,166),('advancements/window','Progressos',252,140)]
fr=pathlib.Path('/tmp/f62'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir(); out=pathlib.Path(sys.argv[1]); cheias=[]
for i in range(48):
    n,titulo,w,h=C[i//24]; t=Image.open(G/f'{n}.png').convert('RGBA'); p=t.crop((0,0,w*4,h*4)).resize((w*2,h*2),Image.LANCZOS)
    ImageDraw.Draw(p).text((16,12),titulo,font=F,fill=(64,64,64)); e=min(1,(i%24)/4)
    im=bg.copy(); im.alpha_composite(p,((960-p.width)//2,(540-p.height)//2+int((1-e)**2*24)))
    ImageDraw.Draw(im).text((10,530),'Simulação, GUI 2 (não é o jogo)',font=F,fill='white',anchor='ls')
    im.convert('RGB').save(fr/f'{i:04}.jpg',quality=92)
    if i%24==12: cheias.append(im.convert('RGB').resize((240,135)))
g=Image.new('RGB',(480,135))
for k,c in enumerate(cheias): g.paste(c,(k*240,0))
g.save(out/'etapa13d63-foto.png')
mp4=out/'etapa13d63-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d63-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.63</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
