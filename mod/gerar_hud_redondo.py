#!/usr/bin/env python3
"""Gera a barra de itens e os avisos com cantos redondos (sprites da 1.20.2 em diante). Só textura: nada de mixin."""
import pathlib,json
from PIL import Image,ImageDraw
G=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/minecraft/textures/gui/sprites'
K,S=4,4  # textura 4x, desenhada 4x maior e reduzida para alisar a borda
def nova(w,h): return Image.new('RGBA',(w*K*S,h*K*S))
def box(im,x,y,w,h,r,fill,line=None,esp=1):
    l=Image.new('RGBA',im.size); z=K*S
    ImageDraw.Draw(l).rounded_rectangle((x*z,y*z,(x+w)*z-1,(y+h)*z-1),r*z,fill=fill,outline=line,width=int(esp*z) if line else 0)
    im.alpha_composite(l)
def salva(nome,im,borda=None):
    f=G/f'{nome}.png'; f.parent.mkdir(parents=True,exist_ok=True)
    w,h=im.width//S,im.height//S; im.resize((w,h),Image.LANCZOS).save(f,optimize=True)
    if borda: f.with_name(f.name+'.mcmeta').write_text(json.dumps({'gui':{'scaling':{'type':'nine_slice','width':w//K,'height':h//K,'border':borda}}}))
ESCURO,LINHA=(11,12,14,205),(255,255,255,70)
im=nova(182,22); box(im,0,0,182,22,9,ESCURO,LINHA,.5)
for i in range(9): box(im,2+20*i,2,18,18,6,(255,255,255,20))
salva('hud/hotbar',im)
im=nova(24,23); box(im,0,0,24,23,8,(255,255,255,34),(255,255,255,255),1.25); salva('hud/hotbar_selection',im)
for nome,x in (('left',0),('right',7)):
    im=nova(29,24); box(im,x,1,22,22,9,ESCURO,LINHA,.5); box(im,x+2,3,18,18,6,(255,255,255,20)); salva(f'hud/hotbar_offhand_{nome}',im)
# receita e tutorial escrevem em preto no jogo: fundo claro
for nome,claro in (('advancement',0),('system',0),('now_playing',0),('recipe',1),('tutorial',1)):
    im=nova(160,32); box(im,0,0,160,32,11,(238,239,240,245) if claro else (11,12,14,235),(120,122,126,255) if claro else LINHA,.5)
    salva(f'toast/{nome}',im,11)
# barras finas (XP, pulo, localizador e chefe): cápsulas em preto e branco
CHEFE=('pink','blue','red','green','yellow','purple','white')
def barra(nome,fill,line=None):
    im=nova(182,5); box(im,0,0,182,5,2.4,fill,line,.5); salva(nome,im)
for n in ('experience_bar','jump_bar'):
    barra(f'hud/{n}_background',ESCURO,LINHA); barra(f'hud/{n}_progress',(244,244,244,255))
barra('hud/jump_bar_cooldown',(140,142,146,255)); barra('hud/locator_bar_background',ESCURO,LINHA)
for c in CHEFE:
    barra(f'boss_bar/{c}_background',ESCURO,LINHA); barra(f'boss_bar/{c}_progress',(244,244,244,255))
print(len(list(G.glob('hud/*.png'))),'peças da barra,',len(list(G.glob('toast/*.png'))),'avisos')

# 1.19.2 a 1.20.1 não têm sprites: as mesmas peças nas posições de widgets.png e toasts.png (usadas por HudAntigo.java)
A=G.parents[3]/'peaceful/textures/antigo'; A.mkdir(parents=True,exist_ok=True)
def peca(n): return Image.open(G/f'{n}.png').convert('RGBA')
for nome,lista in (('widgets',(('hud/hotbar',0,0,22),('hud/hotbar_selection',0,22,22),('hud/hotbar_offhand_left',24,22,24),('hud/hotbar_offhand_right',53,22,24))),
                   ('toasts',(('toast/advancement',0,0,32),('toast/recipe',0,32,32),('toast/system',0,64,32),('toast/tutorial',0,96,32))),
                   ('icons',tuple((f'hud/{n}',0,y,5) for n,y in (('experience_bar_background',64),('experience_bar_progress',69),('jump_bar_cooldown',74),('jump_bar_background',84),('jump_bar_progress',89)))),
                   ('bars',tuple((f'boss_bar/{c}_{t}',0,i*10+j*5,5) for i,c in enumerate(CHEFE) for j,t in enumerate(('background','progress'))))):
    atlas=Image.new('RGBA',(256*K,256*K))
    for n,x,y,h in lista:
        p=peca(n)
        if p.height!=h*K: p=p.resize((p.width,h*K),Image.LANCZOS)  # a seleção antiga tem 22 de altura
        atlas.paste(p,(x*K,y*K))
    atlas.save(A/f'{nome}.png',optimize=True)
