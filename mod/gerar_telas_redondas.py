#!/usr/bin/env python3
"""Inventário, baús, bancada, shulker, ejetor e funil com cantos redondos. Só textura, vale nas 22 versões."""
import pathlib
from PIL import Image,ImageDraw
G=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/minecraft/textures/gui'
K,S=4,2
PAINEL,BORDA,SLOT,FUNDO=(236,237,240,250),(128,130,136,255),(200,202,207,255),(14,15,18,255)
def nova(w=256,h=256): return Image.new('RGBA',(w*K*S,h*K*S))
def box(im,x,y,w,h,r,fill,line=None):
    z=K*S; ImageDraw.Draw(im).rounded_rectangle((x*z,y*z,(x+w)*z-1,(y+h)*z-1),r*z,fill=fill,outline=line,width=z if line else 0)
def slot(im,x,y,n=18): box(im,x+.5,y+.5,n-1,n-1,5,SLOT)
def grade(im,x,y,c,l):
    for j in range(l):
        for i in range(c): slot(im,x+18*i,y+18*j)
def seta(im,x,y): ImageDraw.Draw(im).polygon([(a*K*S,b*K*S) for a,b in ((x,y+5),(x+10,y+5),(x+10,y+1),(x+17,y+7),(x+10,y+13),(x+10,y+9),(x,y+9))],fill=BORDA)
def painel(h,jogador):
    im=nova(); box(im,0,0,176,h,8,PAINEL,BORDA); grade(im,7,jogador,9,3); grade(im,7,jogador+58,9,1); return im
def salva(nome,im):
    f=G/f'{nome}.png'; f.parent.mkdir(parents=True,exist_ok=True); im.resize((im.width//S,im.height//S),Image.LANCZOS).save(f,optimize=True)
im=painel(166,83)
for j in range(4): slot(im,7,7+18*j)
box(im,26,8,49,70,7,FUNDO); slot(im,76,61); grade(im,97,17,2,2); seta(im,134,28); slot(im,153,27)
box(im,0,166,120,32,8,PAINEL,BORDA); box(im,0,198,32,32,8,PAINEL,BORDA)  # fundos de efeito até a 1.20.1
salva('container/inventory',im)
im=painel(222,139); grade(im,7,17,9,6); salva('container/generic_54',im)
im=painel(166,83); grade(im,29,16,3,3); seta(im,93,35); slot(im,119,30,26); salva('container/crafting_table',im)
im=painel(167,83); grade(im,7,17,9,3); salva('container/shulker_box',im)
im=painel(166,83); grade(im,61,16,3,3); salva('container/dispenser',im)
im=painel(133,50); grade(im,43,19,5,1); salva('container/hopper',im)
# destaque do slot (sprites da 1.21.2 em diante)
for n,cor in (('back',(255,255,255,255)),('front',(255,255,255,70))):
    im=nova(24,24); box(im,4.5,4.5,15,15,5,cor); salva(f'sprites/container/slot_highlight_{n}',im)
# fornalhas, poções, bigorna, encantamento e criativo
ESC,MEIO,CLARO=(70,72,78,255),(176,178,184,255),(222,223,227,255)
def poli(im,pts,cor): ImageDraw.Draw(im).polygon([(a*K*S,b*K*S) for a,b in pts],fill=cor)
def chama(im,x,y,cor): poli(im,[(x+7,y),(x+11,y+5),(x+12,y+9),(x+10,y+13),(x+4,y+13),(x+2,y+9),(x+3,y+5),(x+5,y+7)],cor)
def flecha(im,x,y,cor): poli(im,[(x,y+6),(x+13,y+6),(x+13,y+2),(x+22,y+8),(x+13,y+15),(x+13,y+11),(x,y+11)],cor)
def sprite(nome,w,h,des):
    im=nova(w,h); des(im); salva('sprites/container/'+nome,im)
for nome in ('furnace','blast_furnace','smoker'):
    im=painel(166,83); slot(im,55,16); slot(im,55,52); slot(im,111,30,26); chama(im,56,36,MEIO); flecha(im,79,34,MEIO)
    chama(im,176,0,ESC); flecha(im,176,14,ESC); salva('container/'+nome,im)
    sprite(nome+'/lit_progress',14,14,lambda i:chama(i,0,0,ESC)); sprite(nome+'/burn_progress',24,16,lambda i:flecha(i,0,-1,ESC))
# poções
def bolhas(i,x,y):
    for a,b,r in ((2,22,4),(5,14,3),(3,7,2),(6,1,1.5)): box(i,x+a,y+b,2*r,2*r,r,ESC)
def desce(i,x,y): poli(i,[(x+3,y),(x+6,y),(x+6,y+20),(x+9,y+20),(x+4.5,y+27),(x,y+20),(x+3,y+20)],ESC)
im=painel(166,83)
for x,y in ((16,16),(78,16),(55,50),(78,57),(101,50)): slot(im,x,y)
box(im,60,44,18,4,2,MEIO); desce(im,176,0); bolhas(im,185,0); box(im,176,29,18,4,2,ESC); salva('container/brewing_stand',im)
sprite('brewing_stand/brew_progress',9,28,lambda i:desce(i,0,0)); sprite('brewing_stand/bubbles',12,29,lambda i:bolhas(i,0,0))
sprite('brewing_stand/fuel_length',18,4,lambda i:box(i,0,0,18,4,2,ESC))
# bigorna
def campo(i,x,y,cor): box(i,x,y,110,16,6,cor,BORDA)
def erro(i,x,y):
    for a in ((3,4),(4,3),(25,17),(24,18)),((24,3),(25,4),(4,18),(3,17)): poli(i,[(x+c,y+d) for c,d in a],ESC)
im=painel(166,83)
for x in (26,75,133): slot(im,x,46)
box(im,54,53,14,3,1,BORDA); box(im,59.5,47.5,3,14,1,BORDA); seta(im,103,48)
campo(im,0,166,ESC); campo(im,0,182,MEIO); erro(im,176,0); salva('container/anvil',im)
sprite('anvil/text_field',110,16,lambda i:campo(i,0,0,ESC)); sprite('anvil/text_field_disabled',110,16,lambda i:campo(i,0,0,MEIO)); sprite('anvil/error',28,21,lambda i:erro(i,0,0))
# encantamento
def opcao(i,x,y,cor,l=BORDA): box(i,x+.5,y+.5,107,18,7,cor,l)
def nivel(i,x,y,n,cor):
    box(i,x+1,y+1,14,14,7,cor)
    for k in range(n): box(i,x+8-n*2+k*4+.5,y+5,3,6,1.5,(255,255,255,255))
im=painel(166,83); slot(im,14,46); slot(im,34,46)
for j in range(3): opcao(im,60,14+19*j,MEIO)
opcao(im,0,166,MEIO); opcao(im,0,185,CLARO); opcao(im,0,204,(248,248,250,255),ESC)
for k in range(3): nivel(im,16*k,223,k+1,ESC); nivel(im,16*k,239,k+1,BORDA)
salva('container/enchanting_table',im)
for n,cor in (('',CLARO),('_highlighted',(248,248,250,255)),('_disabled',MEIO)):
    sprite('enchanting_table/enchantment_slot'+n,108,19,lambda i:opcao(i,0,0,cor,ESC if n=='_highlighted' else BORDA))
# criativo: painéis, abas e rolagem
def criativo(): im=nova(); box(im,0,0,195,136,8,PAINEL,BORDA); grade(im,8,111,9,1); return im
for nome in ('tab_items','tab_item_search'):
    im=criativo(); grade(im,8,17,9,5); box(im,174,17,14,112,7,MEIO)
    if nome=='tab_item_search': box(im,80,3,90,13,6,ESC)
    salva('container/creative_inventory/'+nome,im)
im=criativo(); grade(im,8,53,9,3)
for x,y in ((53,5),(53,32),(107,5),(107,32),(34,19),(172,111)): slot(im,x,y)
box(im,72,5,34,45,6,FUNDO); salva('container/creative_inventory/tab_inventory',im)
def aba(i,x,y,sel): box(i,x+.5,y+.5,25,31,7,PAINEL if sel else MEIO,BORDA)
def rolo(i,x,y,cor): box(i,x+.5,y+.5,11,14,5,cor)
abas=nova()
for l,(pos,sel) in enumerate((('top',0),('top',1),('bottom',0),('bottom',1))):
    for c in range(7):
        aba(abas,26*c,32*l,sel)
        sprite(f'creative_inventory/tab_{pos}_{"selected" if sel else "unselected"}_{c+1}',26,32,lambda i:aba(i,0,0,sel))
rolo(abas,232,0,ESC); rolo(abas,244,0,BORDA); salva('container/creative_inventory/tabs',abas)
sprite('creative_inventory/scroller',12,15,lambda i:rolo(i,0,0,ESC)); sprite('creative_inventory/scroller_disabled',12,15,lambda i:rolo(i,0,0,BORDA))
# rebolo, ferraria, cortador, tear, sinalizador, aldeão, cavalo e livro
def bt(nome,w,h,cor,des=None):
    def f(i):
        box(i,.5,.5,w-1,h-1,min(w,h)*.3,cor,BORDA)
        if des: des(i)
    sprite(nome,w,h,f)
SEL,HOV=(150,153,160,255),(248,248,250,255)
im=painel(166,83)
for x,y in ((48,18),(48,39),(128,33)): slot(im,x,y)
seta(im,92,35); erro(im,176,0); salva('container/grindstone',im); sprite('grindstone/error',28,21,lambda i:erro(i,0,0))
for nome,pos,sx in (('smithing',(7,25,43,97),68),('legacy_smithing',(26,75,133),102)):
    im=painel(166,83)
    for x in pos: slot(im,x,47)
    seta(im,sx,49); erro(im,176,0); salva('container/'+nome,im)
sprite('smithing/error',28,21,lambda i:erro(i,0,0))
im=painel(166,83); slot(im,19,32); slot(im,138,28,26); box(im,51,14,66,56,5,MEIO); box(im,119,15,12,54,5,MEIO)
rolo(im,176,0,ESC); rolo(im,188,0,BORDA)
for k,(n,cor) in enumerate((('recipe',CLARO),('recipe_selected',SEL),('recipe_highlighted',HOV))):
    box(im,.5,166.5+18*k,15,17,4,cor,BORDA); bt('stonecutter/'+n,16,18,cor)
salva('container/stonecutter',im)
sprite('stonecutter/scroller',12,15,lambda i:rolo(i,0,0,ESC)); sprite('stonecutter/scroller_disabled',12,15,lambda i:rolo(i,0,0,BORDA))
im=painel(166,83)
for x,y in ((12,25),(32,25),(22,44)): slot(im,x,y)
slot(im,139,53,26); box(im,60,13,56,56,4,MEIO); box(im,119,13,12,56,5,MEIO); rolo(im,232,0,ESC); rolo(im,244,0,BORDA)
for k,(n,cor) in enumerate((('pattern',CLARO),('pattern_selected',SEL),('pattern_highlighted',HOV))):
    box(im,.5,166.5+14*k,13,13,4,cor,BORDA); bt('loom/'+n,14,14,cor)
salva('container/loom',im)
sprite('loom/scroller',12,15,lambda i:rolo(i,0,0,ESC)); sprite('loom/scroller_disabled',12,15,lambda i:rolo(i,0,0,BORDA))
def visto(i,x,y): poli(i,[(x+3,y+9),(x+5,y+7),(x+8,y+10),(x+13,y+4),(x+15,y+6),(x+8,y+14)],ESC)
def xis(i,x,y):
    for a in ((4,5),(5,4),(14,13),(13,14)),((13,4),(14,5),(5,14),(4,13)): poli(i,[(x+c,y+d) for c,d in a],ESC)
im=nova(); box(im,0,0,230,219,8,PAINEL,BORDA); box(im,8,8,214,122,7,(52,54,60,255)); grade(im,35,136,9,3); grade(im,35,194,9,1); slot(im,135,109)
for k,(n,cor) in enumerate((('button',CLARO),('button_selected',SEL),('button_disabled',BORDA),('button_highlighted',HOV))):
    box(im,22*k+.5,219.5,21,21,6,cor,BORDA); bt('beacon/'+n,22,22,cor)
visto(im,90,220); xis(im,112,220); salva('container/beacon',im)
sprite('beacon/confirm',18,18,lambda i:visto(i,0,0)); sprite('beacon/cancel',18,18,lambda i:xis(i,0,0))
im=nova(512,256); box(im,0,0,276,166,8,PAINEL,BORDA); grade(im,107,83,9,3); grade(im,107,141,9,1)
slot(im,135,36); slot(im,161,36); slot(im,215,33,26); seta(im,187,39); box(im,4,17,95,142,6,MEIO)
def barra_xp(i,x,y,cor): box(i,x,y,102,5,2.4,cor)
def certa(i,x,y,riscada):
    poli(i,[(x,y+3),(x+5,y+3),(x+5,y+1),(x+10,y+4.5),(x+5,y+8),(x+5,y+6),(x,y+6)],ESC)
    if riscada: poli(i,[(x+1,y+8),(x+8,y+1),(x+9,y+2),(x+2,y+9)],(255,255,255,255))
barra_xp(im,0,186,MEIO); barra_xp(im,0,191,ESC); barra_xp(im,0,181,SEL); certa(im,15,171,0); certa(im,25,171,1); erro(im,311,0)
box(im,0,199,6,27,3,ESC); box(im,6,199,6,27,3,BORDA); salva('container/villager2',im)
for n,cor in (('background',MEIO),('current',ESC),('result',SEL)): sprite('villager/experience_bar_'+n,102,5,lambda i:barra_xp(i,0,0,cor))
sprite('villager/scroller',6,27,lambda i:box(i,0,0,6,27,3,ESC)); sprite('villager/scroller_disabled',6,27,lambda i:box(i,0,0,6,27,3,BORDA))
sprite('villager/trade_arrow',10,9,lambda i:certa(i,0,0,0)); sprite('villager/trade_arrow_out_of_stock',10,9,lambda i:certa(i,0,0,1)); sprite('villager/out_of_stock',28,21,lambda i:erro(i,0,0))
im=painel(166,83); slot(im,7,17); slot(im,7,35); box(im,26,17,52,54,6,FUNDO); grade(im,0,166,5,3)
for x in (0,18,36): slot(im,x,220)
salva('container/horse',im)
sprite('horse/chest_slots',90,54,lambda i:grade(i,0,0,5,3))
for n in ('horse/saddle_slot','horse/armor_slot','horse/llama_armor_slot','slot'): sprite(n,18,18,lambda i:slot(i,0,0))
im=nova(); box(im,20,1,146,180,10,PAINEL,BORDA)
for u,v,d,c in ((0,192,1,MEIO),(23,192,1,ESC),(0,205,-1,MEIO),(23,205,-1,ESC)): poli(im,[(u+11-6*d,v+2),(u+11+7*d,v+6.5),(u+11-6*d,v+11)],c)
G2=G; salva('book',im)
# cartografia e progressos
PAPEL=(246,246,248,255)
def folha(i,x,y,w,h): box(i,x+.5,y+.5,w-1,h-1,6,PAPEL,BORDA)
im=painel(166,83)
for x,y in ((14,14),(14,51),(144,38)): slot(im,x,y)
box(im,19.5,35,7,14,2,BORDA); seta(im,45,38)
for v in (0,66,132): folha(im,176,v,66 if v<132 else 50,66)
salva('container/cartography_table',im)
for n,w in (('map',66),('scaled_map',66),('duplicated_map',50)): sprite('cartography_table/'+n,w,66,lambda i:folha(i,0,0,w,66))
im=nova(); box(im,0,0,252,140,8,PAINEL,BORDA)
ImageDraw.Draw(im).rounded_rectangle((9*K*S,18*K*S,243*K*S-1,131*K*S-1),4*K*S,fill=(0,0,0,0))
salva('advancements/window',im)
print(len(list((G/'container').rglob('*.png'))),'telas')
