"""Simulação do guarda-roupa (não é o jogo). Uso: python3 video_etapa8.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont,ImageFilter,ImageEnhance
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets'; G=A/'fallen/textures/guarda'
W=[l.split() for l in (A/'fallen/guarda.txt').read_text().split('\n')]
F=str(A/'peaceful/font/medium.ttf'); fr=pathlib.Path('/tmp/fr8'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
bg=ImageEnhance.Brightness(Image.open(S/'src/img/fundo.png').convert('L').resize((960,540)).filter(ImageFilter.GaussianBlur(2))).enhance(.8).convert('RGBA')
cache={}
def th(n,f,s):
    if (n,f,s) not in cache: cache[n,f,s]=Image.open(G/f'{n}_{f}.png').convert('RGBA').resize((s,s),Image.LANCZOS)
    return cache[n,f,s]
# coordenadas na escala de GUI 2; desenho em 960x540
k=2*960/1920
for i in range(144):
    t=i/12; im=bg.copy(); ui=Image.new('RGBA',(960,540)); d=ImageDraw.Draw(ui)
    x,y=282,150+int((1-min(1,t/.3))**3*20)
    def tx(s,px,py,c=(255,255,255),z=9,mid=False): d.text((px,py),s,font=ImageFont.truetype(F,z),fill=c,anchor='ma' if mid else 'la')
    def chip(s,px,py,w,on=False): d.rounded_rectangle((px,py,px+w,py+14),3,fill=(244,244,244) if on else (255,255,255,30)); tx(s,px+w/2,py+2,(10,11,12) if on else (225,225,225),8,True)
    d.rounded_rectangle((x,y,x+396,y+240),8,fill=(11,12,14,220))
    group=0 if t<5 else 2 if t<8 else 0
    L=[n for n,g in W if group==0 or int(g)==group]
    scroll=int(max(0,min(1,(t-1)/3))*248) if t<5 else 0
    pick=L[1] if 6<t<8 else 'sword' if t<6 else 'crimson_katana'
    if t>9.5: pick='crimson_katana'
    equipped=(t>6.8 and t<8) or t>10
    tx('Guarda-roupa',x+12,y+9,z=10); chip('‹ Voltar',x+336,y+6,50)
    for j,n in enumerate(['Todas','Espadas','Picaretas','Machados']): chip(n,x+142+j*62,y+26,58,j==group)
    grid=Image.new('RGBA',(960,540)); g=ImageDraw.Draw(grid)
    for j,n in enumerate(L):
        cx,cy=x+142+j%4*62,y+46+j//4*62-scroll
        if cy<y-16 or cy>y+234: continue
        g.rounded_rectangle((cx,cy,cx+58,cy+58),4,fill=(255,255,255,70 if n==pick else 22),outline=(244,244,244) if equipped and n==pick else None)
        grid.alpha_composite(th(n,int(t*8)%8 if n==pick else 0,48),(cx+5,cy+5))
    ui.alpha_composite(grid.crop((x+140,y+46,x+392,y+234)),(x+140,y+46))
    ui.alpha_composite(th(pick,int(t*4.5)%8,108),(x+16,y+28))
    tx(pick.replace('_',' '),x+70,y+138,z=9,mid=True)
    for j,n in enumerate(['Espada','Picareta','Machado','Pá','Enxada']): chip(n,x+10+j%2*62,y+154+j//2*17,58,equipped and j==(1 if t<8 else 0))
    chip('Remover tudo',x+10,y+218,120)
    tx('Simulação, escala de GUI 2 (não é o jogo)',6,524,z=9)
    im.alpha_composite(ui); im.convert('RGB').save(fr/f'{i:04}.jpg',quality=90)
out=pathlib.Path(sys.argv[1]); mp4=out/'etapa8-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa8-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 8</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
