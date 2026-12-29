"""Miniaturas do guarda-roupa: desenha os modelos em 8 ângulos. Usado por armas_novas.py e arsenal.py."""
import math,pathlib
from PIL import Image,ImageDraw
F=pathlib.Path(__file__).parent/'mod/src/main/resources/assets/fallen'
def rot(p,eixo,g,o=(8,8,8)):
    a=math.radians(g); v=[p[i]-o[i] for i in range(3)]; i,j={'x':(1,2),'y':(2,0),'z':(0,1)}[eixo]
    v[i],v[j]=v[i]*math.cos(a)-v[j]*math.sin(a),v[i]*math.sin(a)+v[j]*math.cos(a)
    return [v[k]+o[k] for k in range(3)]
# cantos de cada face: cima-esq, cima-dir, baixo-dir, baixo-esq (0 = from, 1 = to)
FACES=dict(north=('110','010','000','100',.8),south=('011','111','101','001',.8),west=('010','011','001','000',.6),
 east=('111','110','100','101',.6),up=('010','110','111','011',1),down=('001','101','100','000',.5))
def quads(m,tex):
    for e in m['elements']:
        r=e.get('rotation')
        for nome,f in e['faces'].items():
            im=tex.get(f.get('texture','').lstrip('#'))
            if im is None: continue
            c=[[e['to' if b[i]=='1' else 'from'][i] for i in range(3)] for b in FACES[nome][:4]]
            if r and 'axis' in r: c=[rot(p,r['axis'],r['angle'],r['origin']) for p in c]
            u1,v1,u2,v2=f.get('uv',[0,0,16,16]); uvs=[(u1,v1),(u2,v1),(u2,v2),(u1,v2)]; k=f.get('rotation',0)//90; uvs=uvs[-k:]+uvs[:-k] if k else uvs
            def mix(q,s,t):
                a=[q[0][i]+(q[1][i]-q[0][i])*s for i in range(len(q[0]))]; b=[q[3][i]+(q[2][i]-q[3][i])*s for i in range(len(q[0]))]
                return [a[i]+(b[i]-a[i])*t for i in range(len(a))]
            w,h=im.size; n=max(1,min(24,round(abs(u2-u1)*w/16))); o=max(1,min(24,round(abs(v2-v1)*h/16)))
            for x in range(n):
                for y in range(o):
                    u,v=mix(uvs,(x+.5)/n,(y+.5)/o); px=im.getpixel((min(w-1,int(u*w/16)),min(h-1,int(v*h/16))))
                    if px[3]<30: continue
                    yield [mix(c,(x+i)/n,(y+j)/o) for i,j in ((0,0),(1,0),(1,1),(0,1))],tuple(int(a*FACES[nome][4]) for a in px[:3])+(px[3],)
def miniaturas(m,tex,nome,cy=8):
    if 'elements' not in m:
        base=tex['layer0'].resize((104,104),Image.NEAREST)
        for q in range(8):
            im=Image.new('RGBA',(128,128)); w=max(8,int(104*abs(math.cos(q*math.pi/8)))); im.paste(base.resize((w,104),Image.NEAREST),((128-w)//2,12)); im.save(F/f'textures/guarda/{nome}_{q}.png')
        return
    gui=m.get('display',{}).get('gui',{}).get('rotation',[0,0,0]); base=list(quads(m,tex)); todos=[]
    for q in range(8):
        lista=[]
        for c,cor in base:
            for eixo,g in zip('zyx',(gui[2],gui[1],gui[0])): c=[rot(p,eixo,g) for p in c]
            lista.append(([rot(p,'y',q*45) for p in c],cor))
        todos.append(lista)
    raio=max(max(abs(p[0]-8),abs(p[1]-cy)) for l in todos for c,_ in l for p in c); k=120/raio
    for q,lista in enumerate(todos):
        im=Image.new('RGBA',(256,256)); d=ImageDraw.Draw(im)
        for c,cor in sorted(lista,key=lambda t:sum(p[2] for p in t[0])): d.polygon([(128+(p[0]-8)*k,128-(p[1]-cy)*k) for p in c],fill=cor)
        im.resize((128,128),Image.LANCZOS).save(F/f'textures/guarda/{nome}_{q}.png')
