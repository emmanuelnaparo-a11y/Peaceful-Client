# Vídeo 13d.34: tela de Servidores em cartões. Tela lógica 960x540 (1080p em GUI 2), medidas iguais às de Servers.java.
import sys,subprocess,base64,pathlib,tempfile
from PIL import Image,ImageDraw,ImageFont,ImageEnhance
raiz=pathlib.Path(__file__).parent; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True)
bg=ImageEnhance.Brightness(Image.open(raiz/'mod/src/main/resources/assets/peaceful/textures/menu/fundo.png').convert('L').resize((960,540))).enhance(.55).convert('RGB')
F=ImageFont.truetype('DejaVuSans.ttf',9); G=ImageFont.truetype('DejaVuSans.ttf',11)
# dados de exemplo: nome, endereço, mensagem, jogadores, máximo, ping, desenho do ícone
S=[('Vila Serena','vila.exemplo.net','Sobrevivência calma, sem pressa',128,500,42,0),('Bosque','bosque.exemplo.net','Temporada nova: explore a floresta',57,200,88,1),
('Ilhas do Norte','ilhas.exemplo.net','SkyBlock com economia',311,1000,145,2),('Lago Claro','lago.exemplo.net','Construção criativa',9,60,31,3),
('Montanha','montanha.exemplo.net','Minijogos com os amigos',74,300,210,4),('Casa antiga','antiga.exemplo.net',None,0,0,0,5)]
def icone(k):
    i=Image.new('L',(32,32),40+k*9); d=ImageDraw.Draw(i)
    if k==0: d.polygon([(4,28),(16,7),(28,28)],fill=200); d.ellipse((21,4,27,10),fill=240)
    elif k==1:
        for x,c in ((2,150),(18,190),(10,230)): d.polygon([(x,26),(x+6,8),(x+12,26)],fill=c)
    elif k==2: d.ellipse((5,17,27,25),fill=210); d.rectangle((15,8,17,19),fill=240); d.ellipse((10,4,22,13),fill=170)
    elif k==3: d.ellipse((4,14,28,28),fill=180); d.ellipse((18,3,27,12),fill=235)
    else: d.polygon([(1,28),(13,9),(19,19),(23,13),(31,28)],fill=215)
    return i.convert('RGB')
def rr(d,x,y,w,h,r,fill=None,line=None):   # cantos suavizados, como as texturas do mod
    x,y,w,h=round(x),round(y),round(w),round(h)
    for cor,borda in ((fill,0),(line,4)):
        if cor is None: continue
        m=Image.new('L',(w*4,h*4),0); g=ImageDraw.Draw(m); g.rounded_rectangle((0,0,w*4-1,h*4-1),r*4,fill=cor[3] if len(cor)>3 else 255)
        if borda: g.rounded_rectangle((4,4,w*4-5,h*4-5),r*4-4,fill=0)
        d._image.paste(cor[:3],(x,y),m.resize((w,h),Image.LANCZOS))
def tx(d,x,y,s,c,anchor='la'): d.text((x+1,y),s,font=F,fill=(0,0,0,150),anchor=anchor); d.text((x,y-1),s,font=F,fill=c,anchor=anchor)
def corta(s,w):
    while s and F.getlength(s)>w: s=s[:-1]
    return s
W,CW,X,TOP,ROWS=580,286,190,123,3; FOOT=TOP+74+ROWS*62
P=[(0,820,500),(1.6,300,215),(2.6,300,215),(3.4,740,197),(4.2,740,197),(5,330,166),(8.2,330,166),(9,720,166),(9.6,720,166),(11,560,285),(12,560,285)]
def ponteiro(t):
    for (a,x,y),(b,u,v) in zip(P,P[1:]):
        if a<=t<=b:
            k=(t-a)/(b-a); k=k*k*(3-2*k); return x+(u-x)*k,y+(v-y)*k
    return P[-1][1:]
tmp=pathlib.Path(tempfile.mkdtemp()); glow={}
# ImageDraw não guarda a imagem: rr() precisa dela para misturar a máscara
for f in range(180):
    t=f/15; im=bg.copy(); d=ImageDraw.Draw(im,'RGBA'); d._image=im; mx,my=ponteiro(t)
    q='ilhas'[:max(0,min(5,int((t-5.4)*5)))] if t<8 else ''
    fav={'bosque.exemplo.net'} if t>=3.6 else set()
    ping=t<1.1 or 9.3<=t<10.3
    l=sorted([s for s in S if q in (s[0]+' '+s[1]).lower()],key=lambda s:s[1] not in fav)
    d.rectangle((0,0,960,540),fill=(0,0,0,112))
    h=FOOT+34-TOP; rr(d,X-14,TOP-8,W+28,h+8,14,(8,9,9,128),(255,255,255,40))
    tx(d,X,TOP+6,'S E R V I D O R E S','#f4f6f5')
    tx(d,X+W,TOP+6,f'{0 if ping else 5} de 6 online','#9aa19f','ra'); d.line((X,TOP+20,X+W,TOP+20),fill=(255,255,255,40))
    rr(d,X,TOP+32,W-88,20,8,(0,0,0,96),(255,255,255,160 if q else 48))
    tx(d,X+9,TOP+38,q+('_' if int(t*2)%2==0 else '') if q else 'Digite para buscar','#f4f6f5' if q else '#7c8381')
    def botao(n,x,y,w):
        o=x<=mx<x+w and y<=my<y+20; rr(d,x,y,w,20,8,(255,255,255,56 if o else 20),(255,255,255,144 if o else 48)); tx(d,x+w/2,y+6,n,'#f4f6f5','ma')
    botao('Atualizar',X+W-80,TOP+32,80)
    for i,(n,a,m,pl,mp,ms,k) in enumerate(l):
        e=max(0,min(1,(t-i*.045)/.26))
        if not e: continue
        x=X+i%2*(CW+8); by=TOP+66+i//2*62; o=x<=mx<x+CW and by<=my<by+56
        g=glow[a]=glow.get(a,0)+((1 if o else 0)-glow.get(a,0))*.45
        y=by+round((1-e)**2*24)-round(g*2); st=a in fav; up=m is not None and not ping
        rr(d,x,y,CW,56,10,(16,18,18,120+int(g*40)),(255,255,255,40+int(g*128)+(40 if st else 0)))
        if g>.05: d.line((x+CW/2-(CW-24)*g/2,y+55,x+CW/2+(CW-24)*g/2,y+55),fill='#f4f6f5')
        rr(d,x+8,y+8,40,40,8,(0,0,0,80))
        if up:
            mk=Image.new('L',(128,128),0); ImageDraw.Draw(mk).rounded_rectangle((0,0,127,127),24,fill=255)
            im.paste(icone(k),(x+12,y+12),mk.resize((32,32),Image.LANCZOS))
        else: tx(d,x+28,y+24,n[0],'#f4f6f5','ma')
        rr(d,x+8,y+8,40,40,8,None,(255,255,255,64))
        tx(d,x+56,y+8,n,'#f4f6f5')
        d.text((x+CW-17,y+6),'★' if st else '☆',font=G,fill='#ffffff' if st else '#7c8381')
        tx(d,x+56,y+23,corta('Consultando...' if ping else m or 'Sem resposta',CW-66),'#c3c9c7' if up else '#7c8381')
        cnt=f'{pl}/{mp}  {ms} ms' if up else ''; right=x+CW-26-F.getlength(cnt)
        tx(d,x+56,y+40,corta(a,right-x-64),'#7c8381'); tx(d,right,y+40,cnt,'#c3c9c7')
        bars=0 if not up else 4 if ms<60 else 3 if ms<120 else 2 if ms<250 else 1
        for b in range(4):
            lit=(b==int(t/.15)%4) if ping else b<bars
            d.rectangle((x+CW-21+b*3,y+45-b*2,x+CW-20+b*3,y+47),fill=(244,246,245,255 if lit else 64))
    if not l: tx(d,480,TOP+90,'Nada encontrado','#f4f6f5','ma')
    botao('Lista completa',344,FOOT,132); botao('Voltar',484,FOOT,132)
    d.polygon([(mx,my),(mx,my+13),(mx+3.5,my+10),(mx+9,my+10)],fill='white',outline='black')
    tx(d,952,526,'Simulação em GUI 2 · servidores de exemplo · não é o jogo','#b4b4b4','ra')
    im.save(tmp/f'{f:04d}.png')
    if f==70: im.save('/tmp/s.png')
m=out/'etapa13d34-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate','15','-i',str(tmp/'%04d.png'),'-c:v','libx264','-pix_fmt','yuv420p','-crf','26',str(m)],check=True)
(out/'etapa13d34-video.html').write_text('<!doctype html><meta charset="utf-8"><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;max-height:100vh" src="data:video/mp4;base64,'+base64.b64encode(m.read_bytes()).decode()+'"></video>',encoding='utf-8')
