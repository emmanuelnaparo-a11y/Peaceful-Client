"""Arsenal original do Peaceful: modelos, texturas e miniaturas gerados por código. Tudo em preto e branco.
Uso: python3 arsenal.py"""
import json,math,random,pathlib
from PIL import Image,ImageDraw
from miniaturas import miniaturas
R=pathlib.Path(__file__).parent/'mod/src/main/resources/assets'; F=R/'fallen'
# tons de cada tema: corpo, fio, cabo, detalhe
TEMAS=dict(infernal=(62,170,86,46),floresta=(104,184,82,134),vazio=(52,150,70,36),sakura=(196,246,48,228),
  trovao=(70,214,38,110),almas=(58,176,44,150),gelo=(178,242,80,212),dragao=(206,238,58,184))

def textura(tema):
    """Atlas 32x32: corpo | fio em cima, cabo | detalhe do tema embaixo. E o brilho animado."""
    r=random.Random(tema); im=Image.new('RGBA',(32,32)); d=ImageDraw.Draw(im)
    for q,tom in enumerate(TEMAS[tema]):
        ox,oy=q%2*16,q//2*16
        for x in range(16):
            for y in range(16):
                v=tom+r.randint(-7,7)+(14 if x in(0,1) else -14 if x>13 else 0)
                if q==2 and (x+y)%5<2: v+=34  # fita enrolada no cabo
                d.point((ox+x,oy+y),fill=(max(0,min(255,v)),)*3+(255,))
    def risco(p,v,l=1): d.line([(16+x,16+y) for x,y in p],fill=(v,v,v,255),width=l)
    if tema=='infernal':
        for x in (2,7,12): risco([(x,0),(x+2,4),(x-1,8),(x+2,12),(x,15)],235)
    if tema=='floresta':
        for x in (2,6,11,14): risco([(x,0),(x+1,6),(x,10),(x+1,15)],64)
        for p in ((4,3),(9,11)): d.ellipse((16+p[0],16+p[1],18+p[0],17+p[1]),fill=(200,200,200,255))
    if tema=='vazio':
        for _ in range(14): d.point((16+r.randrange(16),16+r.randrange(16)),fill=(r.choice((140,200,255)),)*3+(255,))
    if tema=='sakura':
        for x,y in ((3,3),(11,6),(5,12),(13,13)):
            for dx,dy in ((0,-1),(1,0),(0,1),(-1,0)): d.point((16+x+dx,16+y+dy),fill=(132,132,132,255))
    if tema=='trovao':
        for x in (4,11): risco([(x,0),(x-2,5),(x+2,6),(x-1,11),(x+1,15)],250)
    if tema=='almas':
        for x in (4,11):
            risco([(x,15),(x+2,10),(x-1,6),(x+1,1)],232); d.point((16+x+1,16),fill=(255,)*4)
    if tema=='gelo':
        for a,b in (((0,4),(9,0)),((2,15),(15,3)),((7,15),(15,9)),((0,9),(6,15))): risco([a,b],255)
    if tema=='dragao':
        for y in (2,6,10,14): risco([(0,y),(7,y+1),(15,y)],112)
    for (x,y) in ((0,0),(16,0)):  # borda escura nas peças de metal
        d.line((x,y+15,x+15,y+15),fill=(20,20,20,255))
    im.save(F/f'textures/item/n/pz_{tema}.png')
    g=Image.new('RGBA',(16,128)); dg=ImageDraw.Draw(g)
    base=max(150,TEMAS[tema][1]-20)
    for q in range(8):
        for y in range(16):
            for x in range(16):
                perto=max(0,1-abs(((x+y)/2-q*2)%16-8)/3)
                v=min(255,int(base+perto*105+r.randint(-5,5))); dg.point((x,q*16+y),fill=(v,v,v,255))
    g.save(F/f'textures/item/n/pz_{tema}_brilho.png')
    (F/f'textures/item/n/pz_{tema}_brilho.png.mcmeta').write_text('{"animation":{"frametime":3}}')

QUAD=dict(corpo=(0,0),fio=(8,0),cabo=(0,8),det=(8,8))
def caixa(x0,y0,x1,y1,mat,d=1.4,ang=0,z=8):
    """Peça no plano XY; mat é corpo, fio, cabo, det ou brilho."""
    w,h=x1-x0,y1-y0; tex='#1' if mat=='brilho' else '#0'
    def uv(a,b):
        if mat=='brilho': return [0,0,min(16,max(1,a*2)),min(16,max(1,b*2))]
        u,v=QUAD[mat]; return [u,v,u+min(8,max(1,a)),v+min(8,max(1,b))]
    e={'from':[round(x0,3),round(y0,3),round(z-d/2,3)],'to':[round(x1,3),round(y1,3),round(z+d/2,3)],
       'faces':{f:{'uv':uv(*s),'texture':tex} for f,s in dict(north=(w,h),south=(w,h),east=(d,h),west=(d,h),up=(w,d),down=(w,d)).items()}}
    if ang: e['rotation']={'angle':ang,'axis':'z','origin':[round((x0+x1)/2,3),round((y0+y1)/2,3),z]}
    return e
def centro(cx,y0,y1,w,mat,**k): return caixa(cx-w/2,y0,cx+w/2,y1,mat,**k)
def losango(x,y,l,mat,d=1.8): return caixa(x-l/2,y-l/2,x+l/2,y+l/2,mat,d=d,ang=45)
def cabo(y0,y1,tema,pomo=True,w=1.4):
    e=[centro(8,y0,y1,w,'cabo',d=w)]
    if pomo: e+=[losango(8,y0-.6,1.8,'corpo'),losango(8,y0-.6,.8,'brilho',d=2.1)]
    return e
def lamina(y0,y1,w,cx=8,passo=0,curva=0,fio=True):
    """Lâmina em fatias: afina para a ponta e pode curvar."""
    e=[]; n=7
    for i in range(n):
        t=i/n; a=y0+(y1-y0)*t; b=y0+(y1-y0)*(i+1)/n; larg=w*(1-.45*t**2)+(passo if i%2 else 0); x=cx+curva*t*t
        e.append(centro(x,a,b,larg,'corpo',d=1))
        if fio: e+=[caixa(x-larg/2-.45,a,x-larg/2,b,'fio',d=.6),caixa(x+larg/2,a,x+larg/2+.45,b,'fio',d=.6)]
        e.append(centro(x,a+.1,b-.1,.45,'brilho' if i%2==0 else 'det',d=1.2))
    x=cx+curva
    e+=[centro(x,y1,y1+1.2,w*.4,'fio',d=.8),centro(x,y1+1.2,y1+2.2,w*.18,'fio',d=.5)]
    return e

def espada_infernal(): return cabo(-5,2,'infernal')+[centro(8,2,3.6,7,'corpo',d=2),caixa(2.8,3,5,4.4,'det',ang=-45),caixa(11,3,13.2,4.4,'det',ang=45),losango(8,2.8,1.6,'brilho',d=2.4)]+lamina(3.6,23,3,passo=.9)
def machado_das_brasas():
    e=cabo(-6,22,'infernal',w=1.6)+[centro(8,17,23,3,'corpo',d=2.2),losango(8,20,1.8,'brilho',d=2.6),centro(8,23,25.5,1,'fio',d=1)]
    for s in (-1,1):
        for dx,a,b in ((2.2,17.8,22.2),(3.8,16.6,23.4),(5.4,15.4,24.6)): e.append(centro(8+s*dx,a,b,1.6,'corpo',d=1))
        e+=[centro(8+s*6.6,15,25,.8,'fio',d=.6),centro(8+s*3.4,19.6,20.4,3,'brilho',d=1.3)]
    return e
def lanca_da_mata():
    e=cabo(-9,21,'floresta',w=1.2)+[centro(8,y,y+.8,1.8,'det',d=1.8) for y in (3,13,19)]
    e+=[losango(8,24,3.4,'corpo',d=1),losango(8,26.6,2.2,'fio',d=.8),centro(8,27.6,30,.6,'fio',d=.5),centro(8,21.5,27,.5,'brilho',d=1.3)]
    return e+[caixa(5,19.5,7.4,20.7,'det',d=.6,ang=45),caixa(8.6,19.5,11,20.7,'det',d=.6,ang=-45),caixa(4.6,17.6,6.4,18.6,'fio',d=.5,ang=22.5)]
def enxada_da_raiz():
    e=cabo(-6,21,'floresta',w=1.5)+[centro(8,19,22,2.6,'det',d=2.2),losango(8,20.5,1.1,'brilho',d=2.6)]
    return e+[caixa(3,19.8,7,21.8,'corpo'),caixa(1,18.4,3.6,21,'corpo'),caixa(.6,15.8,2.2,18.8,'fio',d=.8),caixa(9,19.6,11.4,21,'det',ang=22.5),caixa(10.6,20.2,12.4,21,'det',ang=45,d=.8)]
def adaga_do_vazio():
    return cabo(-3,3,'vazio')+[centro(8,3,4,4.6,'corpo',d=1.8),losango(5.4,4.2,1.4,'fio'),losango(10.6,4.2,1.4,'fio'),losango(8,3.5,1.3,'brilho',d=2.2)]+lamina(4,13,2.6,curva=1.6)
def foice_do_vazio():
    e=cabo(-8,23,'vazio',w=1.4)+[centro(8,22,25,2.4,'corpo',d=2.2),losango(8,23.5,1.4,'brilho',d=2.6),centro(9.8,22.6,24.6,1.6,'det')]
    for x0,x1,y0,y1 in ((3.5,7,22.8,26),(0,3.5,21.8,25.2),(-3,0,20,23.8),(-5,-3,17.4,21.6),(-6,-5,14.6,19)):
        e+=[caixa(x0,y0,x1,y1,'corpo',d=1),caixa(x0,y1,x1,y1+.5,'fio',d=.6),caixa(x0,y0-.5,x1,y0,'brilho',d=.6)]
    return e
def katana_das_petalas():
    e=cabo(-6,3,'sakura',pomo=False)+[centro(8,-6.8,-6,1.9,'corpo',d=1.9),centro(8,3,3.8,4,'corpo',d=2.6),losango(8,3.4,1.2,'brilho',d=2.9)]
    for i in range(10): e+= [centro(8+1.7*(i/10)**2,3.8+i*2.3,6.1+i*2.3,1.7,'corpo',d=.8),centro(7+1.7*(i/10)**2,3.8+i*2.3,6.1+i*2.3,.45,'brilho',d=.5)]
    return e+[centro(9.9,26.8,28,1.1,'fio',d=.6),centro(10.2,28,29,.5,'fio',d=.4),losango(6.4,-7.6,1.1,'det',d=.8),losango(5.6,-9,1,'fio',d=.6)]
def adaga_sakura():
    e=cabo(-3,3,'sakura',pomo=False)+[losango(8,-4,2.2,'det',d=1),losango(8,-4,.8,'brilho',d=1.3),centro(8,3,3.9,3.4,'corpo',d=2)]
    for dx,dy in ((-1.9,0),(1.9,0),(0,1.2),(0,-1.2)): e.append(losango(8+dx,3.5+dy,1.1,'det',d=1.2))
    return e+lamina(4.6,13.5,2,curva=.9)
def martelo_do_trovao():
    e=cabo(-6,17,'trovao',w=1.7)+[centro(8,y,y+.7,2.3,'det',d=2.3) for y in (2,14)]
    e+=[centro(8,16,24,9,'corpo',d=5),caixa(1.6,15.4,3.6,24.6,'fio',d=5.6),caixa(12.4,15.4,14.4,24.6,'fio',d=5.6),centro(8,24,25.4,2,'det',d=2)]
    return e+[caixa(5,20.6,8.4,21.4,'brilho',d=5.3,ang=45),centro(8,19.6,20.4,2.6,'brilho',d=5.4),caixa(7.6,18.6,11,19.4,'brilho',d=5.3,ang=45)]
def picareta_do_raio():
    e=cabo(-6,21,'trovao',w=1.5)+[centro(8,19,23.4,3,'det',d=2.4),losango(8,21.2,1.6,'brilho',d=2.8)]
    for s in (-1,1):
        for dx,y,h,m in ((2.6,20.4,2.6,'corpo'),(4.6,19.2,2.4,'corpo'),(6.4,17.6,2.2,'fio'),(7.8,15.8,2,'fio')): e.append(centro(8+s*dx,y,y+h,2,m,d=1.2))
        e.append(centro(8+s*3.4,21.4,22,3,'brilho',d=1.5))
    return e
def pa_das_almas():
    e=cabo(-6,17,'almas',w=1.4)+[centro(8,16,18,2.6,'det',d=1.8),centro(8,18,23,6,'corpo',d=1.1),centro(8,23,24.4,4.8,'corpo',d=1),centro(8,24.4,25.6,2.8,'fio',d=.8)]
    return e+[caixa(4.5,18,5,23,'fio',d=.8),caixa(11,18,11.5,23,'fio',d=.8),losango(8,21,2,'brilho',d=1.5),centro(8,17.6,19.8,.6,'brilho',d=1.5),centro(8,22.2,24,.6,'brilho',d=1.3)]
def espada_das_almas():
    e=cabo(-5,2,'almas')+[centro(8,2,3.4,6,'det',d=2),centro(4.6,.4,3,1,'corpo'),centro(11.4,.4,3,1,'corpo'),losango(4.6,0,1.2,'brilho'),losango(11.4,0,1.2,'brilho')]
    e+=lamina(3.4,22,3.2)
    return e+[losango(x,y,.9,'brilho',d=.6) for x,y in ((4.8,9),(11.4,13),(5,18),(10.8,22))]
def picareta_glacial():
    e=cabo(-6,21,'gelo',w=1.4)+[losango(8,21,3.6,'corpo',d=2.4),losango(8,21,1.6,'brilho',d=2.8),centro(8,23,26,1,'fio',d=1)]
    for s in (-1,1):
        for dx,y,l,m in ((3,21,2.8,'corpo'),(5.2,20,2.2,'det'),(6.8,18.6,1.7,'fio'),(7.9,17.2,1.2,'fio')): e.append(losango(8+s*dx,y,l,m,d=1.2))
        e.append(caixa(8+s*3.2-.6,22,8+s*3.2+.6,24,'fio',d=.8,ang=-s*22.5))
    return e
def espada_de_osso():
    e=cabo(-7,2,'dragao',w=1.7)+[centro(8,2,4.4,5,'det',d=2.4),caixa(2.4,3,5.6,4.6,'fio',ang=45),caixa(10.4,3,13.6,4.6,'fio',ang=-45),losango(8,3.2,1.5,'brilho',d=2.8)]
    for i in range(7):
        a=4.4+i*3.2; w=3.6-i*.25
        e+=[centro(8,a,a+3.2,w,'corpo'),caixa(8+w/2-.2,a+1,8+w/2+1.2,a+2.4,'fio',d=.7,ang=45),centro(8,a+.4,a+2.6,.8,'det',d=1.8)]
    return e+[centro(8,26.8,28.4,1.3,'fio',d=.9),centro(8,28.4,29.6,.5,'fio',d=.5),centro(8,4.4,14,.35,'brilho',d=2)]
def machado_de_osso():
    e=cabo(-6,22,'dragao',w=1.7)+[centro(8,y,y+.8,2.4,'det',d=2.4) for y in (4,9)]
    e+=[centro(8,17,23,3,'det',d=2.4),losango(8,20,1.6,'brilho',d=2.8),centro(4.6,17.6,22.4,3.8,'corpo'),centro(2,16,23.6,1.8,'corpo'),centro(.6,14.6,25,1,'fio',d=.8)]
    return e+[caixa(-.4,24,1.6,25.4,'fio',d=.6,ang=45),caixa(-.4,14.2,1.6,15.6,'fio',d=.6,ang=-45),caixa(9.6,19,12.6,21,'corpo'),caixa(12,19.4,14,20.6,'fio',d=.8),centro(8,23,26,.8,'fio')]

def girar(e,g=-45):
    """Leva a peça para a diagonal, girando o centro em torno do meio do bloco."""
    c=[(e['from'][i]+e['to'][i])/2 for i in range(3)]; m=[(e['to'][i]-e['from'][i])/2 for i in range(3)]
    a=math.radians(g); x,y=c[0]-8,c[1]-8; c[0],c[1]=8+x*math.cos(a)-y*math.sin(a),8+x*math.sin(a)+y*math.cos(a)
    return {**e,'from':[round(c[i]-m[i],3) for i in range(3)],'to':[round(c[i]+m[i],3) for i in range(3)],'rotation':{'angle':g,'axis':'z','origin':[round(v,3) for v in c]}}
def linha(a,b,mat,l=.45,d=.5,passo=.45):
    n=max(1,int(math.dist(a,b)/passo))
    return [centro(a[0]+(b[0]-a[0])*i/n,a[1]+(b[1]-a[1])*i/n-l/2,a[1]+(b[1]-a[1])*i/n+l/2,l,mat,d=d) for i in range(n+1)]
def flecha(x0,x1,y=8): return [caixa(x0,y-.3,x1,y+.3,'det',d=.6),losango(x0,y,1.3,'fio',d=.5),caixa(x1-1.6,y+.3,x1,y+1.1,'fio',d=.3),caixa(x1-1.6,y-1.1,x1,y-.3,'fio',d=.3)]
def arco_da_mata(puxada=None):
    """De pé no plano local (corda para +x); depois gira 45 graus, como os arcos do jogo."""
    curva=(0,0,.8,1.6)[0 if puxada is None else puxada+1]
    e=[centro(4,5.5,10.5,1.8,'cabo',d=2),losango(3.2,8,1.2,'brilho',d=2.4),centro(4,10.5,11.3,2.2,'det',d=2.3),centro(4,4.7,5.5,2.2,'det',d=2.3)]
    pontas=[]
    for s in (-1,1):
        for dx,dy,m in ((4.3,3.9,'corpo'),(4.9,5.1,'corpo'),(5.8,6.2,'corpo'),(7,7.2,'det'),(8.5,8,'fio')):
            x=dx+curva*(dy-3.9)/4.1; e.append(centro(x,8+s*dy-.8,8+s*dy+.8,1.3,m,d=1.4))
        e.append(losango(5.2+curva*.3,8+s*6.6,1,'brilho',d=1.7)); pontas.append((8.5+curva,8+s*8.4))
    nock=(pontas[0][0]+(0 if puxada is None else (1.5,3.2,5)[puxada]),8)
    e+=linha(pontas[0],nock,'fio')+linha(nock,pontas[1],'fio')
    if puxada is not None: e+=flecha(nock[0]-12,nock[0])
    return [girar(x) for x in e]
def besta_glacial(puxada=None,carregada=False):
    e=[centro(8,-1,3,3,'cabo',d=2),losango(8,-1.6,1.8,'det'),centro(8,3,13,2,'corpo',d=1.8),centro(8,4,12,.6,'brilho',d=2.1),centro(8,13,15.2,3.4,'det',d=2.4),losango(8,14.1,1.4,'brilho',d=2.8),losango(8,16.2,1.6,'fio',d=1.2),caixa(9,3.4,10,5.4,'fio',d=.8,ang=-22.5)]
    pontas=[]
    for s in (-1,1):
        for dx,y in ((2.7,13.6),(4.2,13),(5.6,12),(6.8,10.8)): e.append(centro(8+s*dx,y-.8,y+.8,1.7,'corpo' if dx<5 else 'det',d=1.2))
        e.append(losango(8+s*7.4,10,1.2,'fio')); pontas.append((8+s*7.4,10))
    y=10 if puxada is None and not carregada else 6.5 if carregada else (9,7.8,6.5)[puxada]
    e+=linha(pontas[0],(8,y),'fio',l=.4,d=.4)+linha((8,y),pontas[1],'fio',l=.4,d=.4)
    if carregada: e+=[centro(8,6.5,19.5,1,'cabo',d=.8,z=10),losango(8,20,2.2,'brilho',d=.8),caixa(6.9,6.5,9.1,8,'det',d=.3,z=9.4)]
    return [girar(x) for x in e]

# id: (grupo na lista, tema, função). Grupos: 1 lâminas, 2 picaretas/martelos/pás, 3 machados/enxadas, 5 arco, 6 besta
ARMAS={f.__name__:(g,t,f) for g,t,f in (
 (1,'infernal',espada_infernal),(3,'infernal',machado_das_brasas),(1,'floresta',lanca_da_mata),(3,'floresta',enxada_da_raiz),(5,'floresta',arco_da_mata),
 (1,'vazio',adaga_do_vazio),(1,'vazio',foice_do_vazio),(1,'sakura',katana_das_petalas),(1,'sakura',adaga_sakura),(2,'trovao',martelo_do_trovao),(2,'trovao',picareta_do_raio),
 (2,'almas',pa_das_almas),(1,'almas',espada_das_almas),(2,'gelo',picareta_glacial),(6,'gelo',besta_glacial),(1,'dragao',espada_de_osso),(3,'dragao',machado_de_osso))}

def mostrar(rot,t,s): return {'rotation':rot,'translation':t,'scale':[s,s,s]}
def limites(els):
    """Caixa que envolve as peças já giradas."""
    p=[]
    for e in els:
        r=e.get('rotation')
        for x in (e['from'][0],e['to'][0]):
            for y in (e['from'][1],e['to'][1]):
                if r:
                    a=math.radians(r['angle']); ox,oy=r['origin'][:2]; p.append((ox+(x-ox)*math.cos(a)-(y-oy)*math.sin(a),oy+(x-ox)*math.sin(a)+(y-oy)*math.cos(a)))
                else: p.append((x,y))
    return min(a for a,_ in p),min(b for _,b in p),max(a for a,_ in p),max(b for _,b in p)
def tela(els,gui_rot):
    """Escala e posição para caber no espaço de 16x16 do inventário."""
    a=math.radians(gui_rot); p=[]
    for e in els:
        x0,y0,x1,y1=limites([e])
        p+=[((x-8)*math.cos(a)-(y-8)*math.sin(a),(x-8)*math.sin(a)+(y-8)*math.cos(a)) for x in (x0,x1) for y in (y0,y1)]
    xs,ys=[v[0] for v in p],[v[1] for v in p]; s=min(1,15.5/max(max(xs)-min(xs),max(ys)-min(ys)))
    return mostrar([0,0,gui_rot],[round(-(max(xs)+min(xs))/2*s,2),round(-(max(ys)+min(ys))/2*s,2),0],round(s,3))
def display(els,grupo):
    if grupo<5:
        gui=tela(els,-45)
        return dict(thirdperson_righthand=mostrar([0,-90,0],[0,7,1.5],.85),thirdperson_lefthand=mostrar([0,90,0],[0,7,1.5],.85),
          firstperson_righthand=mostrar([0,-90,0],[1.5,4,.5],.55),firstperson_lefthand=mostrar([0,90,0],[1.5,4,.5],.55),
          ground=mostrar([0,0,0],[0,2,0],.4),gui=gui,fixed=gui,head=mostrar([0,0,0],[0,10,0],.8))
    ref=json.loads((F/f"models/item/w/nova_{'arco_do_trovao' if grupo==5 else 'besta_das_almas'}.json").read_text())['display']
    gui=tela(els,0); return {**ref,'gui':gui,'fixed':gui}

def gerar():
    for d in ('models/item/w','textures/item/n','textures/guarda'): (F/d).mkdir(parents=True,exist_ok=True)
    for t in TEMAS: textura(t)
    nomes=[]
    for nome,(grupo,tema,f) in ARMAS.items():
        estagios=[('',{})]
        if grupo>=5: estagios+=[(f'_{i}',dict(puxada=i)) for i in range(3)]
        if grupo==6: estagios.append(('_carregada',dict(carregada=True)))
        tex={k:Image.open(F/f'textures/item/n/pz_{tema}{s}.png').convert('RGBA').crop((0,0,w,w)) for k,s,w in (('0','',32),('1','_brilho',16))}
        parado=None
        for suf,args in estagios:
            els=f(**args); ident=f'nova_{nome}{suf}'
            disp=display(els,grupo) if parado is None else parado; parado=disp
            m=dict(credit='Peaceful Client - arsenal original',gui_light='front',textures={'0':f'fallen:item/n/pz_{tema}','1':f'fallen:item/n/pz_{tema}_brilho','particle':f'fallen:item/n/pz_{tema}'},elements=els,display=disp)
            (F/f'models/item/w/{ident}.json').write_text(json.dumps(m,separators=(',',':')))
            _,y0,_,y1=limites(els); miniaturas(m,tex,ident,(y0+y1)/2)
        nomes.append(f'nova_{nome} {grupo}')
    lista=R/'peaceful/guarda_novas.txt'; meus={l.split()[0] for l in nomes}
    outras=[l for l in lista.read_text().split('\n') if l and l.split()[0] not in meus] if lista.exists() else []
    lista.write_text('\n'.join(outras+nomes))
    print(len(nomes),'armas;',len(outras+nomes),'na lista')
if __name__=='__main__': gerar()
