"""Simulação da 13e (não é o jogo). Uso: python3 video_etapa13e.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil,re
from PIL import Image,ImageDraw,ImageFont,ImageFilter,ImageEnhance
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'
M=re.findall(r'^\s*([A-Z_]+)\("([^"]+)", "Visual"',(S/'mod/src/main/java/peaceful/Module.java').read_text(),re.M)
V='1.19.2 1.19.3 1.19.4 1.20 1.20.1 1.20.2 1.20.3 1.20.4 1.20.5 1.20.6 1.21 1.21.1 '.split()+[f'1.21.{i}' for i in range(2,12)]
F=str(A/'font/medium.ttf'); fr=pathlib.Path('/tmp/fr13e'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
bg=ImageEnhance.Brightness(Image.open(S/'src/img/fundo.png').convert('L').resize((960,540)).filter(ImageFilter.GaussianBlur(3))).enhance(.75).convert('RGBA')
def icon(n,s,col):
    a=Image.open(A/f'textures/gui/{n}.png').convert('RGBA').resize((s,s),Image.LANCZOS).getchannel('A'); i=Image.new('RGBA',(s,s),col); i.putalpha(a); return i
dois=['NOTILT','NOGLINT']; L=sorted(M,key=lambda m:m[0] not in dois)[:12]
for n in range(144):
    t=n/12; ui=Image.new('RGBA',(960,540)); d=ImageDraw.Draw(ui); x,y=280,150
    def tx(s,px,py,c=(255,255,255),z=9,mid=False): d.text((px,py),s,font=ImageFont.truetype(F,z),fill=c,anchor='ma' if mid else 'la')
    d.rounded_rectangle((x,y,x+400,y+240),12,fill=(11,12,14,222))
    if t<7.5:
        tx('Visual',x+14,y+10,z=11); tx('Minecraft '+('1.19.2' if t<4.5 else '1.19.3'),x+386,y+12,z=9) if False else tx('Minecraft '+('1.19.2' if t<4.5 else '1.19.3'),x+300,y+12)
        for j,(i,name) in enumerate(L):
            e=min(1,max(0,(t-.2-(j%4+j//4)*.06)/.3)); cx,cy=x+12+j%4*96,y+34+j//4*67+int((1-e)*12)
            if e<=0: continue
            on=(i=='NOTILT' and t>2) or (i=='NOGLINT' and t>3.3)
            d.rounded_rectangle((cx,cy,cx+88,cy+62),9,fill=(48,49,52) if on else (28,29,32))
            d.ellipse((cx+31,cy+5,cx+57,cy+31),fill=(244,244,244) if on else (60,61,64))
            ui.alpha_composite(icon(i.lower(),16,(0,0,0,255) if on else (180,180,180,255)),(cx+36,cy+10))
            tx(name[:17],cx+44,cy+35,z=8,mid=True)
            d.rounded_rectangle((cx+12,cy+49,cx+32,cy+59),5,fill=(244,244,244) if on else (90,90,94)); k=cx+(23 if on else 13)
            d.ellipse((k,cy+50,k+8,cy+58),fill=(10,11,12) if on else (220,220,220)); tx('Ligado' if on else 'Desligado',cx+37,cy+49,z=8)
    else:
        tx('Mesmo Click GUI nas 22 versões',x+200,y+12,z=12,mid=True); tx('63 módulos · conferência sem compilar',x+200,y+30,(170,170,170),9,True)
        for j,v in enumerate(V):
            cx,cy=x+18+j%4*93,y+52+j//4*30; on=t>7.8+j*.12
            d.rounded_rectangle((cx,cy,cx+85,cy+23),8,fill=(244,244,244) if on else (50,51,54)); tx(v,cx+42,cy+6,(10,11,12) if on else (200,200,200),10,True)
    dx=299; dy=y+247; d.rounded_rectangle((dx,dy,dx+362,dy+36),14,fill=(11,12,14,235))
    for j,(nm,ic) in enumerate(zip('Todos,HUD,PvP,Jogo,Visual,FPS,Armas,Editar HUD'.split(','),'todos hud pvp jogo visual speed armas edit'.split())):
        px=dx+4+j*44+(4 if j>5 else 0); sel=j==4
        if sel: d.rounded_rectangle((px,dy+3,px+42,dy+33),10,fill=(244,244,244))
        col=(0,0,0,255) if sel else (160,160,160,255); ui.alpha_composite(icon(ic,12,col),(px+15,dy+7)); tx(nm,px+21,dy+22,col,7,True)
    tx('Simulação, escala de GUI 2 (não é o jogo)',6,524,z=9)
    im=bg.copy(); im.alpha_composite(ui); im.convert('RGB').save(fr/f'{n:04}.jpg',quality=90)
out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True); mp4=out/'etapa13e-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13e-video.html').write_text('<!doctype html><meta charset=utf-8><title>13e</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
