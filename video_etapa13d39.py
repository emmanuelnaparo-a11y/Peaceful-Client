"""Proposta da tela de Amigos em GUI 2 (480x270). A tela ainda NÃO existe no mod. Uso: python3 video_etapa13d39.py SAIDA"""
import pathlib,sys,base64
from PIL import Image,ImageDraw,ImageFont
S=pathlib.Path(__file__).parent; A=S/'mod/src/main/resources/assets/peaceful'; K=4
out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True)
im=Image.open(S/'src/img/fundo.png').convert('L').resize((480*K,270*K)).convert('RGBA')
def box(x,y,w,h,r,fill=None,line=None):
    l=Image.new('RGBA',im.size); ImageDraw.Draw(l).rounded_rectangle((x*K,y*K,(x+w)*K-1,(y+h)*K-1),r*K,fill=fill,outline=line,width=K//2 if line else 0); im.alpha_composite(l)
def text(s,x,y,c=(255,255,255),z=9,a='la'): ImageDraw.Draw(im).text((x*K,(y-1)*K),s,font=ImageFont.truetype(str(A/'font/medium.ttf'),z*K),fill=c,anchor=a)
def botao(s,x,y,w,on=False): box(x,y,w,15,7.5,(244,244,244,255) if on else (30,32,35,255),(255,255,255,52)); text(s,x+w/2,y+4,(16,17,20) if on else (240,240,240),8,'ma')
box(0,0,480,270,0,(0,0,0,150)); box(110,18,260,228,18,(11,12,14,232),(255,255,255,56))
text('Amigos',126,30,z=13); botao('Fechar',316,30,42)
box(126,52,180,17,8.5,(24,26,29,255),(255,255,255,40)); text('Nick do amigo…',136,57,(130,134,136),8); botao('Adicionar',312,53,46,True)
def linha(y,nick,info,on,acao=None):
    box(126,y,232,28,12,(22,24,27,255)); box(134,y+7,16,16,8,(70,72,76,255)); text(nick[0],142,y+10,z=9,a='ma')
    box(146,y+19,6,6,3,(244,244,244,255) if on else (90,92,96,255),(11,12,14,255)); text(nick,158,y+6); text(info,158,y+18,(150,154,156),7)
    if acao: botao(acao,304,y+7.5,46,True)
text('PEDIDOS',128,78,(124,130,128),7); linha(87,'Lia','quer ser sua amiga',False,'Aceitar')
text('AMIGOS',128,125,(124,130,128),7); linha(133,'Ana','Online · jogo.exemplo.com',True,'Entrar'); linha(163,'Bruno','Online',True); linha(193,'Caio','Offline',False)
text('Mostrar meu servidor aos amigos',128,230,(200,203,204),8); box(336,228,22,11,5.5,(70,72,76,255)); box(338,229.5,8,8,4,(210,212,214,255))
text('Proposta · ainda não está no mod · dados de exemplo',474,259,(200,200,200),8,'ra')
p=out/'etapa13d39-amigos.png'; im.convert('RGB').resize((960,540),Image.LANCZOS).save(p,optimize=True)
(out/'etapa13d39-amigos.html').write_text('<!doctype html><meta charset=utf-8><title>Amigos (proposta)</title><body style="margin:0;background:#000"><img style="width:100%" src="data:image/png;base64,'+base64.b64encode(p.read_bytes()).decode()+'">',encoding='utf-8')
