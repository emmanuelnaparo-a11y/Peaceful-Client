#!/usr/bin/env python3
"""Corações, fome, armadura e ar lisos nas 22 versões: sprites (1.20.2+) e icons.png para HudAntigo (1.19.2-1.20.1).
As cores de estado do jogo ficam (veneno, decomposição, absorção, congelado). Rode depois de gerar_hud_redondo.py."""
import pathlib,math
from PIL import Image,ImageDraw,ImageChops
R=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets'
G=R/'minecraft/textures/gui/sprites/hud'; K,S=4,4; Z=K*S
def nova(): return Image.new('RGBA',(9*Z,9*Z))
def mascara(forma):
    m=Image.new('L',(9*Z,9*Z)); forma(ImageDraw.Draw(m)); return m
def p(*v): return [x*Z for x in v]
def coracao(d,f=1.0):
    pts=[]
    for i in range(200):
        t=i/200*2*math.pi; x=16*math.sin(t)**3; y=13*math.cos(t)-5*math.cos(2*t)-2*math.cos(3*t)-math.cos(4*t)
        pts.append(((4.5+x*.25*f)*Z,(4.3-(y+2.5)*.27*f)*Z))
    d.polygon(pts,fill=255)
def coxa(d): d.ellipse(p(.6,.6,6.4,6.4),fill=255); d.line(p(5,5,7.3,7.3),fill=255,width=int(1.3*Z)); d.ellipse(p(6.2,7,7.9,8.7),fill=255); d.ellipse(p(7,6.2,8.7,7.9),fill=255)
def peito(d): d.polygon([(x*Z,y*Z) for x,y in ((.6,1.6),(3,.8),(3.6,2.2),(5.4,2.2),(6,.8),(8.4,1.6),(8.4,4.2),(7,4.4),(7,8),(4.5,8.6),(2,8),(2,4.4),(.6,4.2))],fill=255)
def metade(m,direita=False):
    c=Image.new('L',m.size); ImageDraw.Draw(c).rectangle((4.5*Z,0,9*Z,9*Z) if direita else (0,0,4.5*Z,9*Z),fill=255); return ImageChops.multiply(m,c)
def pinta(base,m,cor): base.paste(Image.new('RGBA',base.size,cor),(0,0),m)
def fim(im): return im.resize((9*K,9*K),Image.LANCZOS)
def fundo(forma,borda=(14,15,18,235)):
    im=nova(); m=mascara(forma); pinta(im,m,borda)
    dentro=m.resize((int(9*Z*.78),)*2); n=Image.new('L',m.size); n.paste(dentro,((9*Z-dentro.width)//2,)*2); pinta(im,n,(58,60,66,235)); return im
def cheio(forma,cor,meio=None):
    im=nova(); m=mascara(forma)
    miolo=m.resize((int(9*Z*.8),)*2); n=Image.new('L',m.size); n.paste(miolo,((9*Z-miolo.width)//2,)*2)
    if meio is not None: n=metade(n,meio)
    pinta(im,n,cor); d=ImageDraw.Draw(im)
    if meio is not True: d.ellipse(p(2.1,2.2,3.3,3.4),fill=(255,255,255,200))
    return im
CORES={'':(232,52,60,255),'poisoned_':(132,158,40,255),'withered_':(52,44,44,255),'absorbing_':(236,196,40,255),'frozen_':(130,200,245,255)}
def clara(c): return tuple(int(v+(255-v)*.45) for v in c[:3])+(255,)
pecas={}
def guarda(nome,im,antigo=None):
    pecas[nome]=fim(im); f=G/f'{nome}.png'; f.parent.mkdir(parents=True,exist_ok=True); pecas[nome].save(f,optimize=True)
    if antigo: antigos.append((antigo,pecas[nome]))
antigos=[]
# posições em icons.png: u = 16 + (tipo*2 + meio/piscando)*9; v = 45 no hardcore
U={'':52,'poisoned_':88,'withered_':124,'absorbing_':160,'frozen_':178}
for hard,v in (('',0),('hardcore_',45)):
    for pisca,suf in ((False,''),(True,'_blinking')):
        guarda(f'heart/container_{hard}blinking'.replace('__','_') if pisca else ('heart/container_hardcore' if hard else 'heart/container'),
               fundo(coracao,(255,255,255,255) if pisca else (14,15,18,235)),(25 if pisca else 16,v))
        for pref,cor in CORES.items():
            for meio,nm,desl in ((None,'full',0),(False,'half',1)):
                tem=pref not in('absorbing_','frozen_')
                u=U[pref]+desl*9+(18 if pisca and tem else 0)
                guarda(f'heart/{pref}{hard}{nm}{suf}',cheio(coracao,clara(cor) if pisca else cor,meio),(u,v) if tem or not pisca else None)
guarda('heart/vehicle_container',fundo(coracao),(52,9)); guarda('heart/vehicle_full',cheio(coracao,(240,130,60,255)),(88,9)); guarda('heart/vehicle_half',cheio(coracao,(240,130,60,255),False),(97,9))
FOME,ENJOO=(196,128,66,255),(132,150,60,255)
for suf,cor,ue,uf,uh in (('',FOME,16,52,61),('_hunger',ENJOO,133,88,97)):
    guarda('food_empty'+suf,fundo(coxa),(ue,27)); guarda('food_full'+suf,cheio(coxa,cor),(uf,27)); guarda('food_half'+suf,cheio(coxa,cor,True),(uh,27))
antigos.append(((25,27),fim(fundo(coxa,(255,255,255,255)))))
guarda('armor_empty',fundo(peito),(16,9))
def junta(a,b): a=a.copy(); a.alpha_composite(b); return a
PRATA=(226,229,234,255)
guarda('armor_half',junta(fundo(peito),cheio(peito,PRATA,False)),(25,9)); guarda('armor_full',junta(fundo(peito),cheio(peito,PRATA)),(34,9))
def bolha(estourando):
    im=nova(); d=ImageDraw.Draw(im)
    if estourando:
        for x,y in ((1.5,1.5),(6,1.2),(7,5.5),(2,6.5),(4.5,4)): d.ellipse(p(x,y,x+1.4,y+1.4),fill=(150,205,255,255))
    else:
        d.ellipse(p(.8,.8,8.2,8.2),fill=(90,160,235,120),outline=(170,215,255,255),width=Z); d.ellipse(p(2.4,2.3,3.9,3.8),fill=(255,255,255,230))
    return im
guarda('air',bolha(False),(16,18)); guarda('air_bursting',bolha(True),(25,18))
# 1.19.2-1.20.1: acrescenta os ícones ao atlas que HudAntigo usa
A=R/'peaceful/textures/antigo/icons.png'; atlas=Image.open(A).convert('RGBA')
for (u,v),im in antigos: atlas.paste(im,(u*K,v*K))
atlas.save(A,optimize=True)
areas=sorted({(u,v) for (u,v),_ in antigos})
f=pathlib.Path(__file__).resolve().parent/'novo19/HudAntigo.java'; s=f.read_text(encoding='utf-8')
if '{52, 0, 9, 9}' not in s:
    a='private static final int[][] ICONS = {'; assert a in s
    f.write_text(s.replace(a,a+''.join(f'{{{u}, {v}, 9, 9}}, ' for u,v in areas),1),encoding='utf-8')
print(len(pecas),'sprites,',len(areas),'posições no icons.png')
