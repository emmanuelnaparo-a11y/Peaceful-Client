"""Simulação da 13d.10, GUI 2 = 960x540 (não é o jogo; miniaturas geradas dos modelos). Uso: python3 video_etapa13d10.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; R=S/'mod/src/main/resources/assets'; A=R/'peaceful'
F=ImageFont.truetype(str(A/'font/medium.ttf'),9); bg=Image.open(A/'textures/menu/fundo.png').convert('RGBA')
armas=[l.split()[0] for l in (A/'guarda_novas.txt').read_text().splitlines()]
th={(a,q):Image.open(R/f'fallen/textures/guarda/{a}_{q}.png').convert('RGBA') for a in armas for q in range(8)}
fr=pathlib.Path('/tmp/f10'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir(); x,y=282,150
nome=lambda a:a.replace('nova_','').replace('_',' ')
for i in range(120):
    t=i/12; sel=int(t/1.25)%14; scroll=int(max(0,min(1,(t-5)/2))*62)
    im=bg.copy(); d=ImageDraw.Draw(im)
    d.rectangle((x,y,x+396,y+240),fill=(11,12,14,255))
    def tx(px,py,s,c=(255,255,255),a='lt'): d.text((px,py),s,font=F,fill=c,anchor=a)
    def chip(s,px,py,w,on=False):
        d.rectangle((px,py,px+w,py+14),fill=(244,244,244) if on else (38,39,42)); tx(px+w/2,py+7,s,(10,11,12) if on else (224,224,224),'mm')
    tx(x+12,y+10,'Guarda-roupa  ·  digite para buscar'); chip('‹ Voltar',x+336,y+6,50)
    for k,g in enumerate(['Todas','Espadas','Picaretas','Machados','Favoritas']): chip(g,x+142+k*50,y+26,48,k==0)
    grid=Image.new('RGBA',(248,188),(11,12,14,255)); g=ImageDraw.Draw(grid)
    for n,a in enumerate(armas):
        cx,cy=n%4*62,n//4*62-scroll
        g.rectangle((cx,cy,cx+57,cy+57),fill=(70,72,76) if n==sel else (37,38,40))
        grid.alpha_composite(th[a,int(t*5)%8 if n==sel else 0].resize((48,48),Image.LANCZOS),(cx+5,cy+5)) if 0<=cy+5 and cy+53<=188 else None
    im.alpha_composite(grid,(x+142,y+46))
    im.alpha_composite(th[armas[sel],int(t*5)%8].resize((108,108),Image.LANCZOS),(x+16,y+28))
    d=ImageDraw.Draw(im); tx(x+70,y+144,nome(armas[sel]),a='mm')
    for k,s in enumerate(['Espada','Picareta','Machado','Pá','Enxada']): chip(s,x+10+k%2*62,y+154+k//2*17,58)
    chip('Remover tudo',x+10,y+218,120); tx(952,532,'Simulação, GUI 2 (não é o jogo)',(230,230,230),'rs')
    im.convert('RGB').save(fr/f'{i:04}.jpg',quality=92)
sheet=Image.new('RGBA',(128*7,256),(45,46,50,255))
for n,a in enumerate(armas): sheet.alpha_composite(th[a,0],(n%7*128,n//7*128))
sheet.save('/tmp/s14.png')
out=pathlib.Path(sys.argv[1]); mp4=out/'etapa13d10-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d10-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.10</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
