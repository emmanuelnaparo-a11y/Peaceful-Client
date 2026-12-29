"""Simulação em GUI 2 (não é o jogo) com as texturas do mod. Uso: python3 video_etapa13d61.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont,ImageEnhance
A=pathlib.Path(__file__).parent/'mod/src/main/resources/assets'; G=A/'minecraft/textures/gui'
F=ImageFont.truetype(str(A/'peaceful/font/medium.ttf'),16)
bg=ImageEnhance.Brightness(Image.open(A/'peaceful/textures/menu/fundo.png').convert('RGB').resize((960,540))).enhance(.45).convert('RGBA')
T=lambda n:Image.open(G/f'container/{n}.png').convert('RGBA')
def parte(n,v,h): return T(n).crop((0,v*4,704,(v+h)*4)).resize((352,h*2),Image.LANCZOS)
def tela(n):
    if n=='generic_54':  # baú simples: topo de 3 linhas + parte do jogador, como o jogo monta
        im=Image.new('RGBA',(352,334)); im.alpha_composite(parte(n,0,71)); im.alpha_composite(parte(n,126,96),(0,142)); return im
    if 'creative' in n: return T(n).crop((0,0,780,544)).resize((390,272),Image.LANCZOS)
    return parte(n,0,166)
cenas=[('furnace','Fornalha',140,12),('anvil','Consertar e nomear',120,12),('enchanting_table','Encantar',24,12),('creative_inventory/tab_items','Blocos de construção',16,12)]
fr=pathlib.Path('/tmp/f60'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir(); out=pathlib.Path(sys.argv[1])
for i in range(144):
    n,titulo,tx,ty=cenas[i//36]; p=tela(n); ImageDraw.Draw(p).text((tx,ty),titulo,font=F,fill=(64,64,64))
    e=min(1,(i%36)/5); im=bg.copy(); im.alpha_composite(p,((960-p.width)//2,(540-p.height)//2+int((1-e)**2*24)))
    ImageDraw.Draw(im).text((10,530),'Simulação, GUI 2 (não é o jogo)',font=F,fill='white',anchor='ls')
    im.convert('RGB').save(fr/f'{i:04}.jpg',quality=92)
    if i==128: im.convert('RGB').save(out/'etapa13d61-foto.png')
mp4=out/'etapa13d61-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d61-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.61</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
