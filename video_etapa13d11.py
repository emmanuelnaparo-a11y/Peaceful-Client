"""Simulação do guarda-roupa novo, GUI 2 = 960x540 (não é o jogo), mesmas medidas do Wardrobe.java. Uso: python3 video_etapa13d11.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil,math
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; R=S/'mod/src/main/resources/assets'; A=R/'peaceful'
semi=ImageFont.truetype(str(A/'font/semi.ttf'),9); med=ImageFont.truetype(str(A/'font/medium.ttf'),9)
sym=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',10)
bg=Image.open(A/'textures/menu/fundo.png').convert('RGBA'); arm=[l.split()[0] for l in (A/'guarda_novas.txt').read_text().splitlines()]
th=lambda a,f,s:Image.open(R/f'fallen/textures/guarda/{a}_{f}.png').convert('RGBA').resize((s,s),Image.LANCZOS)
fr=pathlib.Path('/tmp/f11'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
def ease(t,d): p=max(0,min(1,(t-d)/.38))-1; return 1+p*p*(2.4*p+1.4)
x,y=280,151; slide=0
for i in range(132):
    t=i/12; im=bg.copy()
    def box(bx,by,w,h,r,c,dst=None):
        dst=dst if dst is not None else im; k=3; o=Image.new('RGBA',(w*k,h*k)); ImageDraw.Draw(o).rounded_rectangle((0,0,w*k-1,h*k-1),r*k,fill=c); dst.alpha_composite(o.resize((w,h),Image.LANCZOS),(int(bx),int(by)))
    def tx(px,py,s,c=(255,255,255),f=med,a='mt',dst=None): ImageDraw.Draw(dst if dst is not None else im).text((px,py),s,font=f,fill=c,anchor=a)
    box(0,0,960,540,0,(0,0,0,100)); box(x-1,y-1,402,214,12,(255,255,255,56)); box(x,y,400,212,11,(11,12,14,238)); box(x+8,y+8,132,196,9,(255,255,255,20))
    for r in (4,3,2,1): box(x+74-r*13,y+68-r*13,r*26,r*26,r*13,(255,255,255,9))
    sel=0 if t<3 else 4 if t<5.5 else 6; worn={0:arm[4]} if t>=4 else {}
    if t>=6.8: worn[1]=arm[10]
    bob=round(math.sin(t/.45)*3); box(x+44+abs(bob),y+118,60-abs(bob)*2,8,4,(0,0,0,80)); im.alpha_composite(th(arm[sel],int(t/.22)%8,104),(x+22,y+16+bob))
    for j in range(10):
        a=t/.7-j*.12; box(x+74+round(math.cos(a)*58),y+72+round(math.sin(a)*16),2,2,0,(255,255,255,int(255*(1-j/10))))
    tx(x+74,y+134,arm[sel].replace('nova_','').replace('_',' '),f=semi); tx(x+74,y+149,'Equipar em',(154,156,160))
    for k in range(5):
        sx,sy=x+13+k*25,y+162
        if k in worn: box(sx-1,sy-1,24,24,12,(244,244,244))
        box(sx,sy,22,22,11,(34,35,38))
        if k in worn: im.alpha_composite(th(worn[k],0,18),(sx+2,sy+2))
        else:
            d=ImageDraw.Draw(im); d.line((sx+6,sy+16,sx+15,sy+7),(150,120,90),2)
            if k==0: d.line((sx+9,sy+13,sx+17,sy+5),(215,218,222),3)
            if k==1: d.arc((sx+6,sy+4,sx+18,sy+16),250,20,(215,218,222),3)
            if k==2: d.polygon([(sx+11,sy+5),(sx+18,sy+10),(sx+14,sy+13),(sx+10,sy+9)],fill=(215,218,222))
            if k==3: d.ellipse((sx+12,sy+4,sx+18,sy+10),fill=(215,218,222))
            if k==4: d.line((sx+9,sy+6,sx+16,sy+6),(215,218,222),3)
    box(x+26,y+189,96,12,6,(255,255,255,24)); tx(x+74,y+191,'Remover tudo',(200,202,206))
    q='katana'[:max(0,int((t-8.5)*5))]; tx(x+150,y+11,'Guarda-roupa',f=semi,a='lt')
    box(x+246,y+7,124,16,8,(255,255,255,48 if q else 24)); tx(x+254,y+11,q+'_' if q else 'Digite para buscar',(244,244,244) if q else (124,130,128),a='lt')
    box(x+376,y+7,16,16,8,(255,255,255,32)); tx(x+384,y+9,'×',f=sym)
    grid=Image.new('RGBA',(960,540)); show=[a for a in arm if q in a.replace('_',' ')]
    for n,a in enumerate(show):
        e=ease(t,.08+(n%4+n//4)*.035)
        if e<=0: continue
        h=1 if (not q and n==sel) else 0; cx,cy=x+148+n%4*61,y+31+n//4*61+round((1-e)*24)-h*2
        if h: box(cx-1,cy-1,59,59,9,(255,255,255,230),grid)
        box(cx,cy,57,57,8,(53,55,59) if h else (24,25,28),grid); g=47+h*6; grid.alpha_composite(th(a,int(t/.12)%8 if h else 0,g),(cx+5-h*3,cy+5-h*3))
        if a in worn.values(): box(cx+24,cy+50,9,3,1,(244,244,244),grid)
        if a==arm[6] and t>=7.6: tx(cx+46,cy+4,'★',f=sym,a='lt',dst=grid)
    clip=grid.crop((x+146,y+28,x+394,y+206)); im.alpha_composite(clip,(x+146,y+28))
    if len(show)>12: box(x+394,y+31,3,130,1,(255,255,255,128))
    dy=y+218+round((1-ease(t,.15))*30); box(x+49,dy-1,302,23,11,(255,255,255,56)); box(x+50,dy,300,21,10,(11,12,14,238)); box(x+53,dy+3,58,15,7,(244,244,244))
    for k,g in enumerate(['Todas','Espadas','Picaretas','Machados','Favoritas']): tx(x+82+k*59,dy+6,g,(11,12,14) if k==0 else (208,210,214),semi if k==0 else med)
    tx(952,532,'Simulação, GUI 2 (não é o jogo)',(225,225,225),a='rs')
    im.convert('RGB').save(fr/f'{i:04}.jpg',quality=93)
    if i==93: im.convert('RGB').save('/tmp/w.png')
out=pathlib.Path(sys.argv[1]); mp4=out/'guarda-roupa-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','26','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'guarda-roupa-video.html').write_text('<!doctype html><meta charset=utf-8><title>Guarda-roupa</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
