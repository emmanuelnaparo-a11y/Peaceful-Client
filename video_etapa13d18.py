"""Arsenal original no guarda-roupa, GUI 2 = 960x540 (não é o jogo), mesmas medidas do Wardrobe.java. Uso: python3 video_etapa13d18.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil,math,tempfile
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; R=S/'mod/src/main/resources/assets'; A=R/'peaceful'
semi=ImageFont.truetype(str(A/'font/semi.ttf'),9); med=ImageFont.truetype(str(A/'font/medium.ttf'),9)
big=ImageFont.truetype(str(A/'font/semi.ttf'),18); sym=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',10)
bg=Image.open(A/'textures/menu/fundo.png').convert('RGBA'); arm=[l.split()[0] for l in (A/'guarda_novas.txt').read_text().splitlines()]
th=lambda a,f,s:Image.open(R/f'fallen/textures/guarda/{a}_{f}.png').convert('RGBA').resize((s,s),Image.LANCZOS)
fr=pathlib.Path(tempfile.mkdtemp())
novas=arm[-17:]; TEMA=['infernal','infernal','floresta','floresta','floresta','vazio','vazio','sakura','sakura','trovão','trovão','almas','almas','gelo','gelo','ossos de dragão','ossos de dragão']
ferro=['espada_infernal','martelo_do_trovao','foice_do_vazio','katana_das_petalas']
def ease(t,d): p=max(0,min(1,(t-d)/.38))-1; return 1+p*p*(2.4*p+1.4)
x,y=280,151; slide=0
for i in range(144):
    t=i/12; im=bg.copy()
    def box(bx,by,w,h,r,c,dst=None):
        dst=dst if dst is not None else im; k=3; o=Image.new('RGBA',(w*k,h*k)); ImageDraw.Draw(o).rounded_rectangle((0,0,w*k-1,h*k-1),r*k,fill=c); dst.alpha_composite(o.resize((w,h),Image.LANCZOS),(int(bx),int(by)))
    def tx(px,py,s,c=(255,255,255),f=med,a='mt',dst=None): ImageDraw.Draw(dst if dst is not None else im).text((px,py),s,font=f,fill=c,anchor=a)
    box(0,0,960,540,0,(0,0,0,100)); box(x-1,y-1,402,214,12,(255,255,255,56)); box(x,y,400,212,11,(11,12,14,238)); box(x+8,y+8,132,196,9,(255,255,255,20))
    for r in (4,3,2,1): box(x+74-r*13,y+68-r*13,r*26,r*26,r*13,(255,255,255,9))
    fase=0 if t<6 else 1
    show=arm if t<6 else [a for a in arm if a in('nova_arco_do_trovao','nova_besta_das_almas','nova_arco_da_mata','nova_besta_glacial')]
    nome=('nova_'+ferro[min(3,int((t-2)/1))]) if 2<=t<6 else arm[0] if t<2 else 'nova_arco_da_mata' if t<7.5 else 'nova_besta_glacial'
    sel=show.index(nome); worn={0:'nova_espada_infernal'} if t>=3 else {}
    if t>=4: worn[1]='nova_martelo_do_trovao'
    if t>=7: worn[5]='nova_arco_da_mata'
    bob=round(math.sin(t/.45)*3); box(x+44+abs(bob),y+118,60-abs(bob)*2,8,4,(0,0,0,80)); im.alpha_composite(th(nome,int(t/.22)%8,104),(x+22,y+16+bob))
    for j in range(10):
        a=t/.7-j*.12; box(x+74+round(math.cos(a)*58),y+72+round(math.sin(a)*16),2,2,0,(255,255,255,int(255*(1-j/10))))
    tx(x+74,y+134,nome.replace('nova_','').replace('_',' '),f=semi); tx(x+74,y+149,'Equipar em',(154,156,160))
    for k in range(7):
        sx,sy=x+11+k*18,y+164
        if k in worn: box(sx-1,sy-1,19,19,8,(244,244,244))
        box(sx,sy,17,17,7,(34,35,38))
        if k in worn: im.alpha_composite(th(worn[k],0,15),(sx+1,sy+1))
        else: tx(sx+8,sy+3,['E','P','M','Pá','En','Ar','Be'][k],(190,192,196))
    box(x+26,y+189,96,12,6,(255,255,255,24)); tx(x+74,y+191,'Remover tudo',(200,202,206))
    tx(x+150,y+11,'Guarda-roupa',f=semi,a='lt'); box(x+246,y+7,124,16,8,(255,255,255,24)); tx(x+254,y+11,'Digite para buscar',(124,130,128),a='lt')
    box(x+376,y+7,16,16,8,(255,255,255,32)); tx(x+384,y+9,'×',f=sym)
    grid=Image.new('RGBA',(960,540)); total=(len(show)+3)//4*61; alvo=max(0,total-174)
    rola=round(alvo*min(1,max(0,(t-1.2)/1))) if fase==0 else 0
    for n,a in enumerate(show):
        e=ease(t,.08+(n%4+n//4)*.035) if t<6 else ease(t-6,(n%4)*.05)
        cx,cy=x+148+n%4*61,y+31+n//4*61-rola+round((1-e)*24)
        if e<=0 or cy<y-34 or cy>y+206: continue
        h=1 if a==nome else 0; cy-=h*2
        if h: box(cx-1,cy-1,59,59,9,(255,255,255,230),grid)
        box(cx,cy,57,57,8,(53,55,59) if h else (24,25,28),grid); g=47+h*6; grid.alpha_composite(th(a,int(t/.12)%8 if h else 0,g),(cx+5-h*3,cy+5-h*3))
        if a in worn.values(): box(cx+24,cy+50,9,3,1,(244,244,244),grid)
    im.alpha_composite(grid.crop((x+146,y+28,x+394,y+206)),(x+146,y+28))
    if total>174: box(x+394,y+31+round(rola*174/total),3,max(12,174*174//total),1,(255,255,255,128))
    dy=y+218+round((1-ease(t,.15))*30); box(x+49,dy-1,302,23,11,(255,255,255,56)); box(x+50,dy,300,21,10,(11,12,14,238)); ativo=0 if t<6 else 4
    box(x+53+round(4*49*min(1,max(0,(t-6)/.2))),dy+3,48,15,7,(244,244,244))
    for k,g in enumerate(['Todas','Espadas','Picaretas','Machados','Arcos','Favoritas']): tx(x+77+k*49,dy+6,g,(11,12,14) if k==ativo else (208,210,214),semi if k==ativo else med)
    if t>=9:
        im=bg.copy(); box(0,0,960,540,0,(0,0,0,170)); tx(480,24,'ARSENAL ORIGINAL',f=big)
        for n,a in enumerate(novas):
            e=ease(t-9,n*.04)
            if e<=0: continue
            col,lin=n%6,n//6; cx,cy=51+col*146+(73*(lin==2)),62+lin*152+round((1-e)*30)
            box(cx,cy,128,140,10,(16,17,20,238)); im.alpha_composite(th(a,int(t*5)%2 and 0,104),(cx+12,cy+4))
            tx(cx+64,cy+112,a[5:].replace('_',' '),f=semi); tx(cx+64,cy+125,TEMA[n],(165,168,172))
    tx(952,532,'Simulação, GUI 2 (não é o jogo; sem as 67 armas antigas)',(225,225,225),a='rs')
    im.convert('RGB').save(fr/f'{i:04}.jpg',quality=93)
    if i in(50,138): im.convert('RGB').save(f'/tmp/claude-0/w{i}.png')
out=pathlib.Path(sys.argv[1]); mp4=out/'etapa13d18-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','26','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d18-video.html').write_text('<!doctype html><meta charset=utf-8><title>Arsenal</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
