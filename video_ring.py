"""Simulação (não é o jogo), a partir de fx.py. Uso: python3 video_ring.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil,math,colorsys
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; F=ImageFont.truetype(str(S/'mod/src/main/resources/assets/peaceful/font/medium.ttf'),13)
fr=pathlib.Path('/tmp/frr'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir(); out=pathlib.Path(sys.argv[1])
dots=[]; tint=[(1,1,1)]
def cor(h): tint[0]=colorsys.hsv_to_rgb(h%1,.75,1)
def dot(x,y,z,s,c,a):
    if s>0 and a>0: dots.append((z,x,y,s,tuple(255 if c>1 else int(255*c*k) for k in tint[0]),min(1,a),c))
def line(x1,y1,z1,x2,y2,z2,s,c,a):
    n=math.ceil(math.dist((x1,y1,z1),(x2,y2,z2))/.07)+1
    for i in range(n+1): p=i/n; dot(x1+(x2-x1)*p,y1+(y2-y1)*p,z1+(z2-z1)*p,s,c,a)
def bola(x,y,z,s,h): cor(h); dot(x,y,z,s,1,1); dot(x-s*.25,y+s*.3,z+.001,s*.3,2,.9)
env={k:getattr(math,k) for k in ('sin','cos','sqrt')}; env.update(PI=math.pi,dot=dot,line=line,cor=cor,bola=bola)
exec((S/'fx.py').read_text(),env)
N=['bolinha','trio','atomo','sobe','vagalumes','orbita','anel','quadrado','losango','espiral']
def cell(n,t):
    dots.clear(); env[n](t,1)
    im=Image.new('RGB',(192,200),(46,48,54)); d=ImageDraw.Draw(im,'RGBA'); P=54
    def put(front):
        for z,x,y,s,c,a,v in dots:
            if (z>=0)!=front: continue
            X=96+x*P; Y=170-y*P+z*P*.35; r=max(1,s*P)
            d.ellipse((X-2*r,Y-2*r,X+2*r,Y+2*r),fill=c+(int(40*a),)); d.ellipse((X-r,Y-r,X+r,Y+r),fill=c+(int(255*a),))
    put(False)
    for x0,y0,x1,y1 in [(-13,-97,13,-72),(-15,-71,15,-32),(-13,-31,-1,0),(1,-31,13,0)]: d.rectangle((96+x0,170+y0,96+x1,170+y1),fill=(128,128,134))
    put(True); d.text((8,6),n,font=F,fill='white'); d.rectangle((0,0,191,199),outline=(20,20,22))
    return im
for i in range(72):
    im=Image.new('RGB',(960,420),(20,20,22))
    for k,n in enumerate(N): im.paste(cell(n,i/12),(k%5*192,k//5*200))
    ImageDraw.Draw(im).text((952,414),'Simulação, GUI 2 (não é o jogo)',font=F,fill=(220,220,220),anchor='rs')
    im.save(fr/f'{i:04}.jpg',quality=90)
mp4=out/'target-ring-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'target-ring-video.html').write_text('<!doctype html><meta charset=utf-8><title>Target Ring</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
