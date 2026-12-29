"""Simulação da 13f: abrir os ajustes pela engrenagem (não é o jogo). Uso: python3 video_etapa13f.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont,ImageFilter,ImageEnhance
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'
F=str(A/'font/medium.ttf'); fr=pathlib.Path('/tmp/fr13f'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
bg=ImageEnhance.Brightness(Image.open(S/'src/img/fundo.png').convert('L').resize((960,540)).filter(ImageFilter.GaussianBlur(3))).enhance(.75).convert('RGBA')
def icon(n,s,col):
    a=Image.open(A/f'textures/gui/{n}.png').convert('RGBA').resize((s,s),Image.LANCZOS).getchannel('A'); i=Image.new('RGBA',(s,s),col); i.putalpha(a); return i
cards=[('noscore','Esconder placar'),('nobossbar','Esconder bossbar'),('noeffecticons','Esconder efeitos'),('novignette','Sem vinheta'),('nobob','Sem balanço'),('notilt','Damage Tilt'),('lowfire','Low Fire'),('crosshair','Mira')]
for n in range(144):
    t=n/12; ui=Image.new('RGBA',(960,540)); d=ImageDraw.Draw(ui); x,y=280,150
    def tx(s,px,py,c=(255,255,255),z=9,mid=False): d.text((px,py),s,font=ImageFont.truetype(F,z),fill=c,anchor='ma' if mid else 'la')
    d.rounded_rectangle((x,y,x+400,y+240),12,fill=(11,12,14,228))
    gear=(x+12+88-11,y+34+54)
    if t<3.2:
        tx('Visual',x+14,y+10,z=11); tx('Engrenagem ou botão direito: ajustes',x+386,y+13,(170,170,170),8) if False else tx('Engrenagem ou botão direito: ajustes',x+215,y+13,(170,170,170),8)
        for j,(i,nm) in enumerate(cards):
            cx,cy=x+12+j%4*96,y+34+j//4*67
            d.rounded_rectangle((cx,cy,cx+88,cy+62),9,fill=(40,41,44) if j==0 and t>1.8 else (28,29,32))
            d.ellipse((cx+31,cy+5,cx+57,cy+31),fill=(60,61,64)); ui.alpha_composite(icon(i,16,(190,190,190,255)),(cx+36,cy+10))
            tx(nm,cx+44,cy+35,z=8,mid=True); d.rounded_rectangle((cx+12,cy+49,cx+32,cy+59),5,fill=(90,90,94)); d.ellipse((cx+13,cy+50,cx+21,cy+58),fill=(220,220,220)); tx('Desligado',cx+36,cy+49,z=7)
            ui.alpha_composite(icon('gear',10,(255,255,255,255) if j==0 and t>2.2 else (154,160,158,255)),(cx+72,cy+49))
    else:
        d.ellipse((x+10,y+9,x+32,y+31),fill=(40,41,44)); tx('‹',x+21,y+10,z=15,mid=True); tx('Esconder placar',x+42,y+9,z=11); tx('Sem scoreboard',x+42,y+24,(150,150,150),8)
        on=t>4.5; tab=1 if t>6 else 0; when=0 if t<7.8 else 1 if t<9.3 else 2
        def chips(vals,sel,py):
            if vals==['não','sim']:
                d.rounded_rectangle((x+354,py+4,x+382,py+17),6,fill=(244,244,244) if sel else (70,71,75)); k=x+(371 if sel else 356)
                d.ellipse((k,py+6,k+9,py+15),fill=(10,11,12) if sel else (195,200,198)); return
            px=x+382
            for k in range(len(vals)-1,-1,-1):
                w=int(d.textlength(vals[k],font=ImageFont.truetype(F,8)))+16; px-=w+3
                d.rounded_rectangle((px,py+2,px+w,py+17),7,fill=(244,244,244) if k==sel else (55,56,60)); tx(vals[k],px+w/2,py+5,(10,11,12) if k==sel else (210,210,210),8,True)
        yy=y+46
        for head,label,vals,sel in (('GERAL',None,None,0),(None,'Ativado',['não','sim'],int(on)),(None,'Tecla de atalho',['nenhuma'],-1),('DO MÓDULO',None,None,0),(None,'Mostrar no Tab',['não','sim'],tab),(None,'Ativar em',['sempre','um jogador','multijogador'],when)):
            if head: tx(head,x+16,yy+9,(124,130,128),8); yy+=22; continue
            d.rounded_rectangle((x+12,yy,x+388,yy+20),8,fill=(30,31,34)); tx(label,x+22,yy+5); chips(vals,sel,yy); yy+=23
    if t<3.2:
        p=min(1,t/2.2); mx,my=480+(gear[0]+4-480)*p,420+(gear[1]+4-420)*p
        d.polygon([(mx,my),(mx,my+13),(mx+3,my+10),(mx+9,my+9)],fill=(255,255,255),outline=(0,0,0))
    tx('Simulação, escala de GUI 2 (não é o jogo)',6,524,z=9)
    im=bg.copy(); im.alpha_composite(ui); im.convert('RGB').save(fr/f'{n:04}.jpg',quality=90)
out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True); mp4=out/'etapa13f-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13f-video.html').write_text('<!doctype html><meta charset=utf-8><title>13f</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
