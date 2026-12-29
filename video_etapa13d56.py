"""Resumo da 13d.56 em 960x540 (GUI 2). Não é o jogo: nada visual mudou. Uso: python3 video_etapa13d56.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; F=str(S/'mod/src/main/resources/assets/peaceful/font/medium.ttf')
out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True); fr=pathlib.Path('/tmp/fr56'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
L=[('Conferência de tipos nos mixins · 22 versões',24,255),('14 erros que fechariam o jogo, agora corrigidos',20,255),('1.19.2 e 1.19.3: vinheta',18,215),
   ('1.21.9 a 1.21.11: fogo na tela e listas dos menus',18,215),('Nova conferência: 0 diferenças de tipo',20,255),('Não é compilação e não testa o jogo',18,150)]
for n in range(96):
    im=Image.new('RGB',(1920,1080),(14,15,17)); d=ImageDraw.Draw(im)
    d.rounded_rectangle((60,60,1860,1020),56,outline=(90,92,96),width=4)
    for i,(s,z,c) in enumerate(L):
        e=min(1,max(0,(n/12-.3-i*.7)/.4))
        if e: d.text((132,150+i*140+(1-e)*30),s,font=ImageFont.truetype(F,z*2),fill=tuple(int(14+(c-14)*e) for _ in range(3)))
    im.resize((960,540),Image.LANCZOS).save(fr/f'{n:04}.jpg',quality=90)
shutil.copy(fr/'0095.jpg','/tmp/u56.jpg'); Image.open(fr/'0095.jpg').save(out/'etapa13d56-foto.png',optimize=True)
mp4=out/'etapa13d56-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d56-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.56</title><body style="margin:0;background:#0e0f11"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>',encoding='utf-8')
