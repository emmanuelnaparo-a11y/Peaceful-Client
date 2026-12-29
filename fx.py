# Fonte única dos efeitos: gera Fx.java e o vídeo. Unidades em blocos, origem nos pés.
def abismo(t,f):
    for i in range(112):
        r=.2+(i//8)*.13; a=(i%8)*PI/4+sin(r*7+i%8)*.15
        if r<min(1,t)*2:
            dot(cos(a)*r,.02,sin(a)*r,.04,1,f)
    o=max(0,min(1,t-.5))*f
    for i in range(48):
        a=i*PI/24; r=sqrt(i/48.0)*o*.72
        dot(cos(i*2.4)*r,.02,sin(i*2.4)*r,.14*o,0,f); dot(cos(a)*o,.04,sin(a)*o,.06*o,1,f)
    h=max(0,min(1,(t-1)/1.5))*1.6*min(1,5-t)
    if t>1:
        for i in range(16):
            dot(sin(i*.6+t*3)*.06,i*h/16.0,0,.08,0,f)
        line(0,h+.2,0,0,h+1.1,0,.2,0,f); dot(0,h+1.45,0,.22,0,f)
        for i in range(14):
            p=(t+i/14.0)%1; a=i*2.4
            dot(cos(a)*(.4+p*.6),h+p,sin(a)*(.4+p*.6),.06*(1-p),i%2,f)
def raio(t,f):
    o=max(0,1-abs(t-.5)*1.3)
    line(0,0,0,0,3,0,.2*o,1,o*.35); line(0,0,0,0,3,0,.07*o,1,o)
    for i in range(40):
        a=i*PI/20; r=t*1.3
        dot(cos(a)*r,.03,sin(a)*r,.05,1,max(0,1-t/2.0)*f)
        p=(t*.35+i/40.0)%1; r=.3+(i%5)*.15; a=i*2.4+t
        if t>.6:
            line(cos(a)*r,p*2.4,sin(a)*r,cos(a)*r+.1,p*2.4+.07,sin(a)*r,.025,1,f*(1-p))
def petalas(t,f):
    for i in range(110):
        p=max(0,t-(i%9)*.1); a=i*2.4+p*1.6; r=.15+(i%5)*.05+p*p*.1
        dot(cos(a)*r+p*p*.1,.1+(i%37)*.046+sin(p*3+i)*.12*p,sin(a)*r,.035+(i%4)*.008,.65+(i%3)*.17,f)
def buraco(t,f):
    if t<2.2:
        dot(0,1,0,.34*min(1,t),0,f)
        for i in range(90):
            p=(i/90.0+t*.7)%1; r=(1-p)*1.6+.3; a=i*2.4+p*6
            dot(cos(a)*r,1+sin(i)*(1-p)*.8,sin(a)*r,.05*p+.01,1,f*p)
    if t>2.2:
        p=min(1,(t-2.2)/1.6); q=1-(1-p)*(1-p)
        for i in range(70):
            y=1-2*(i+.5)/70.0; r=sqrt(1-y*y)*q*1.8; a=i*2.4
            dot(cos(a)*r,1+y*q*1.3,sin(a)*r,.08*(1-p),1,1-p)
def almas(t,f):
    for i in range(7):
        p=max(0,min(1,(t-i*.2)/2.5))
        for j in range(12):
            q=p-j*.025; a=i*.9+t*1.8-j*.16; r=.8-q*.4
            if q>0 and p<1:
                dot(cos(a)*r,q*2.6,sin(a)*r,.12*(1-j/12.0),1,(1-j/12.0)*f)
def laminas(t,f):
    for i in range(8):
        a=i*PI/4; p=max(0,min(1,(t-i*.12)/.5)); y=(1-p*p)*2; x=cos(a)*1.1; z=sin(a)*1.1
        if p>0:
            line(x,y+.05,z,x,y+1,z,.035,1,f*p); line(x-.16,y+.75,z,x+.16,y+.75,z,.03,1,f*p)
        if p>=1:
            r=min(.4,(t-i*.12-.5)*.8); dot(x,.03,z,r,1,max(0,.5-r)*f)
def galaxia(t,f):
    for i in range(150):
        r=.15+(i%50)/50.0*1.4; a=(i%3)*2.09+r*2.5+t*2; r=r*min(1,t)
        dot(cos(a)*r+sin(i*7)*.07,1+cos(a)*r*.4,sin(a)*r,.02+(i%7)*.006,1,f)
def orbita(t,f):
    cor(t*.2)
    for i in range(32):
        k=i//2; a=t*3+(i%2)*PI-k*.14
        dot(cos(a)*.7,1+sin(a*2)*.25,sin(a)*.7,.1*(1-k/18.0),1,1-k/16.0)
def anel(t,f):
    cor(t*.2)
    for i in range(200):
        k=i//40; a=i*PI/20
        dot(cos(a)*.65,.9+sin(t*2.5-k*.15)*.85,sin(a)*.65,.035,1,1-k/5.0)
def quadrado(t,f):
    cor(t*.2)
    for i in range(8):
        k=i//4; a=t*(1.5-k*3)+i*PI/2; r=.95-k*.28
        line(cos(a)*r,.04,sin(a)*r,cos(a+PI/2)*r,.04,sin(a+PI/2)*r,.03,1,1-k*.4)
def losango(t,f):
    cor(t*.2)
    y=2.25+sin(t*3)*.1
    for i in range(4):
        a=t*2.5+i*PI/2; x=cos(a)*.22; z=sin(a)*.22
        line(0,y+.3,0,x,y,z,.025,1,1); line(x,y,z,0,y-.3,0,.025,1,1); line(x,y,z,cos(a+PI/2)*.22,y,sin(a+PI/2)*.22,.025,1,1)
def espiral(t,f):
    cor(t*.2)
    for i in range(70):
        p=i/70.0; a=p*12-t*4
        dot(cos(a)*.62,p*1.9,sin(a)*.62,.045,1,sin(p*PI))
def bolinha(t,f):
    for i in range(24):
        a=t*2.8-i*.09; cor(t*.25)
        dot(cos(a)*.75,1+sin(a*.7)*.55,sin(a)*.75,.12*(1-i/26.0),1,(1-i/24.0)*.6)
    a=t*2.8; bola(cos(a)*.75,1+sin(a*.7)*.55,sin(a)*.75,.18,t*.25)
def trio(t,f):
    for i in range(36):
        q=i%3; k=i//3; a=t*2.5+q*2.094-k*.1; cor(t*.2+q*.33)
        dot(cos(a)*.75,1+sin(a*2)*.2,sin(a)*.75,.09*(1-k/13.0),1,(1-k/12.0)*.6)
        if k==0:
            bola(cos(a)*.75,1+sin(a*2)*.2,sin(a)*.75,.12,t*.2+q*.33)
def atomo(t,f):
    for i in range(42):
        q=i%3; k=i//3; a=t*3+q*2.1-k*.09; r=cos(a)*.8; cor(t*.2+q*.12)
        dot(r*cos(q*1.05),1+sin(a)*.85,r*sin(q*1.05),.08*(1-k/15.0),1,(1-k/14.0)*.7)
        if k==0:
            bola(r*cos(q*1.05),1+sin(a)*.85,r*sin(q*1.05),.11,t*.2+q*.12)
def sobe(t,f):
    for i in range(26):
        p=t*2-i*.05; a=p*2.8; cor(t*.25)
        dot(cos(a)*.65,1+sin(p*.8)*.9,sin(a)*.65,.11*(1-i/28.0),1,(1-i/26.0)*.6)
    a=t*5.6; bola(cos(a)*.65,1+sin(t*1.6)*.9,sin(a)*.65,.16,t*.25)
def vagalumes(t,f):
    for i in range(8):
        a=i*2.4+t*(.6+(i%3)*.35)
        bola(cos(a)*.8,1+sin(t*1.7+i*2)*.85,sin(a)*.8,.07,t*.15+i/8.0)
def gelo(t,f):
    o=min(1,t*1.4)
    if t<2.2:
        for i in range(6):
            a=i*PI/3+.3; x=cos(a)*.55*o; z=sin(a)*.55*o
            line(x,0,z,x,1.3*o,z,.035,1,.75*f); line(x,1.3*o,z,0,2.2*o,0,.035,1,.75*f); line(x,0,z,0,0,0,.02,1,.5*f)
        if t>1.3:
            p=min(1,(t-1.3)/.7)
            for i in range(5):
                a=i*1.9+.4; y=.4+i*.3
                line(cos(a)*.56,y,sin(a)*.56,cos(a+.5*p)*.56,y+.4*p*sin(i*2.3),sin(a+.5*p)*.56,.014,1,f)
    if t>2.2:
        p=t-2.2
        for i in range(70):
            a=i*2.4; r=.5+p*(.6+(i%5)*.22); y=max(.03,.15+(i%11)*.18+p*(i%4)*.5-p*p*1.4)
            line(cos(a)*r,y,sin(a)*r,cos(a)*r+sin(i)*.12,y+cos(i)*.14,sin(a)*r,.028,1,f*max(0,1-p/1.7))
def inferno(t,f):
    o=min(1,t*2)*max(0,min(1,(3-t)*1.5))
    for i in range(130):
        p=(t*(.8+(i%5)*.12)+i/130.0)%1; a=i*2.4+p*4; r=(.12+(i%7)*.06)*(1-p*.6)
        dot(cos(a)*r,p*2.7*o,sin(a)*r,(.13*(1-p)+.015)*o,.55+(1-p)*.45,f*o)
    for i in range(48):
        a=i*PI/24; r=min(1,t*1.5)*(.95+sin(i*5)*.09)
        dot(cos(a)*r,.02,sin(a)*r,.07,.6,f); dot(cos(a*3)*r*(i%6)/6.0,.02,sin(a*3)*r*(i%6)/6.0,.09,.2,f*min(1,t))
    for i in range(24):
        p=(t*.45+i/24.0)%1; a=i*2.4+p*2
        dot(cos(a)*(.3+p*.8),p*3,sin(a)*(.3+p*.8),.025,1,f*(1-p))
def glitch(t,f):
    q=max(0,t-1.6)
    for i in range(22):
        y=i*.085+.05; h=sin(i*9.7+sin(t*13+i)*7)*(.06+min(t,1.6)*.16); r=.14+(i%4)*.07
        x=h*(1+q*2); o=.45+(i%3)*.27; a=f*max(0,1-q*(.45+(i%5)*.1))
        line(x-r,y,sin(i*3.1)*q*.6,x+r,y,sin(i*3.1)*q*.6,.032,o,a)
    for i in range(50):
        p=(t*1.7+i*.137)%1
        x=sin(i*12.9+sin(t*9)*3)*(.3+p*.6); y=.1+(i%19)*.1
        line(x,y,cos(i*4.7)*.4,x+.07,y,cos(i*4.7)*.4,.018,1,f*(1-p)*min(1,t*2))
