"""Simulação da 13d.9, GUI 2 = 960x540 (não é o jogo; armas de exemplo). Uso: python3 video_etapa13d9.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'
F=ImageFont.truetype(str(A/'font/medium.ttf'),9); ST=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',10)
bg=Image.open(A/'textures/menu/fundo.png').convert('RGBA'); fr=pathlib.Path('/tmp/f9'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
x,y=282,150; names=['exemplo '+n for n in ('um','dois','tres','quatro','cinco','seis','sete','oito','nove','dez','onze','doze')]
def sword(d,cx,cy,s,v):
    d.line((cx+s*.3,cy+s*.7,cx+s*.8,cy+s*.2),(v,v,v),int(s*.09)); d.line((cx+s*.18,cy+s*.55,cx+s*.45,cy+s*.82),(150,150,150),int(s*.07)); d.line((cx+s*.3,cy+s*.7,cx+s*.15,cy+s*.85),(90,90,90),int(s*.08))
# (tempo, favoritas, filtro, cursor)
for i in range(132):
    t=i/12; fav={k for k,at in ((1,1.8),(6,3.6)) if t>=at}; only=t>=5.5; q='tres'[:max(0,int((t-8.3)*4))] if t>=8.3 else ''
    ui=Image.new('RGBA',(960,540)); d=ImageDraw.Draw(ui)
    d.rectangle((x,y,x+396,y+240),fill=(11,12,14,224))
    def tx(px,py,s,c=(255,255,255),f=F,a='lt'): d.text((px,py),s,font=f,fill=c,anchor=a)
    def chip(s,px,py,w,on=False):
        d.rounded_rectangle((px,py,px+w,py+14),1,fill=(244,244,244) if on else (38,39,42,224)); tx(px+w/2,py+7,s,(10,11,12) if on else (224,224,224),a='mm')
    tx(x+12,y+10,'Guarda-roupa  ·  '+(q or 'digite para buscar')); chip('‹ Voltar',x+336,y+6,50)
    for k,g in enumerate(['Todas','Espadas','Picaretas','Machados','Favoritas']): chip(g,x+142+k*50,y+26,48,k==(4 if 5.5<=t<8 else 0))
    sword(d,x+16,y+28,108,235); tx(x+70,y+144,names[1],a='mm')
    for k,g in enumerate(['Espada','Picareta','Machado','Pá','Enxada']): chip(g,x+10+k%2*62,y+154+k//2*17,58)
    chip('Remover tudo',x+10,y+218,120)
    show=[k for k in range(12) if (not 5.5<=t<8 or k in fav) and q in names[k]]
    cur=None
    for n,k in enumerate(show):
        cx,cy=x+142+n%4*62,y+46+n//4*62
        d.rectangle((cx,cy,cx+57,cy+57),fill=(37,38,40,224)); sword(d,cx+5,cy+5,48,215)
        if k in fav: tx(cx+47,cy+3,'★',f=ST)
    path=[(0,(600,330)),(1.6,(x+142+62+52,y+52)),(2.6,(x+142+62+52,y+52)),(3.4,(x+142+2*62+52,y+114)),(4.6,(x+142+2*62+52,y+114)),(5.3,(x+366,y+34)),(11,(x+366,y+34))]
    for (a,p),(b,r) in zip(path,path[1:]):
        if a<=t<=b: u=(t-a)/(b-a); u=u*u*(3-2*u); cur=(p[0]+(r[0]-p[0])*u,p[1]+(r[1]-p[1])*u)
    if cur: X,Y=cur; d.polygon([(X,Y),(X,Y+13),(X+4,Y+10),(X+9,Y+10)],fill='white',outline='black')
    tx(952,532,'Simulação, GUI 2 (não é o jogo) · armas de exemplo',(210,210,210),a='rs')
    Image.alpha_composite(bg,ui).convert('RGB').save(fr/f'{i:04}.jpg',quality=92)
    if i==50: Image.alpha_composite(bg,ui).convert('RGB').save('/tmp/q.png')
out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True); mp4=out/'etapa13d9-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d9-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.9</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
