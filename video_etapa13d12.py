"""Estágios do arco e da besta desenhados a partir dos modelos (não é o jogo). Tela GUI 2 = 960x540. Uso: python3 video_etapa13d12.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; R=S/'mod/src/main/resources/assets'; A=R/'peaceful'
F=ImageFont.truetype(str(A/'font/semi.ttf'),14); P=ImageFont.truetype(str(A/'font/medium.ttf'),11)
bg=Image.open(A/'textures/menu/fundo.png').convert('RGBA'); fr=pathlib.Path('/tmp/f12'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
L=lambda n:Image.open(R/f'fallen/textures/guarda/{n}_0.png').convert('RGBA').resize((180,180),Image.LANCZOS)
linhas=[('Arco do trovão','nova_arco_do_trovao',[('parado',''),('puxando 1','_0'),('puxando 2','_1'),('puxado','_2')]),
 ('Besta das almas','nova_besta_das_almas',[('parada',''),('puxando 1','_0'),('puxando 2','_1'),('puxada','_2'),('carregada','_carregada')])]
for i in range(96):
    t=i/12; im=bg.copy(); d=ImageDraw.Draw(im); d.rounded_rectangle((60,50,900,490),14,fill=(11,12,14,255))
    for k,(titulo,base,est) in enumerate(linhas):
        y=70+k*210; atual=int(t/0.9)%len(est); d.text((84,y),titulo,font=F,fill='white')
        rot,suf=est[atual]; im.alpha_composite(L(base+suf),(90,y+22))
        for j,(r,s) in enumerate(est):
            x=300+j*118; d.rounded_rectangle((x,y+50,x+108,y+162),8,fill=(58,60,66) if j==atual else (24,25,28),outline=(244,244,244) if j==atual else None)
            im.alpha_composite(L(base+s).resize((88,88),Image.LANCZOS),(x+10,y+54)); d.text((x+54,y+151),r,font=P,fill=(230,230,230),anchor='mm')
    d.text((952,532),'Prévia dos modelos, GUI 2 (não é o jogo)',font=P,fill=(230,230,230),anchor='rs')
    im.convert('RGB').save(fr/f'{i:04}.jpg',quality=92)
    if i==40: im.convert('RGB').save('/tmp/a.png')
out=pathlib.Path(sys.argv[1]); mp4=out/'etapa13d12-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d12-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.12</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
