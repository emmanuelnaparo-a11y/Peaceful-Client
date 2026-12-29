"""As 1.19.2 a 1.20.1 em GUI 2 (2 pontos de tela por ponto de GUI); não é o jogo. Uso: python3 video_etapa13d58.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from PIL import Image,ImageDraw,ImageFont,ImageFilter
S=pathlib.Path(__file__).parent; R=S/'mod/src/main/resources/assets'; G=R/'minecraft/textures/gui/sprites'
F=ImageFont.truetype(str(R/'peaceful/font/medium.ttf'),16); out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True)
fr=pathlib.Path('/tmp/fr58'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
bg=Image.open(S/'src/img/fundo.png').convert('L').resize((960,540)).convert('RGBA')
CORTE={'hud/hotbar':('widgets',0,0,182,22),'hud/hotbar_selection':('widgets',0,22,24,22),'hud/hotbar_offhand_left':('widgets',24,22,29,24),
       'toast/advancement':('toasts',0,0,160,32),'toast/recipe':('toasts',0,32,160,32),'toast/system':('toasts',0,64,160,32)}
def spr(n,w,h):  # os pedaços do atlas que o HudAntigo põe no lugar, amostrados como no jogo
    a,x,y,w,h=CORTE[n]; return Image.open(R/f'peaceful/textures/antigo/{a}.png').convert('RGBA').crop((x*4,y*4,(x+w)*4,(y+h)*4)).resize((w*2,h*2),Image.NEAREST)
def icone(n,branco=True):
    a=Image.open(R/f'peaceful/textures/gui/{n}.png').convert('RGBA').resize((28,28),Image.LANCZOS).getchannel('A'); i=Image.new('RGBA',(28,28),(240,240,240,255) if branco else (30,30,34,255)); i.putalpha(a); return i
for n in range(96):
    t=n/12; im=bg.copy(); x,y=480-182,540-44-6; sel=int(t*2)%9
    im.alpha_composite(spr('hud/hotbar',182,22),(x,y)); im.alpha_composite(spr('hud/hotbar_offhand_left',29,24),(x-58,y-2))
    im.alpha_composite(spr('hud/hotbar_selection',24,23),(x-2+sel*40,y-2))
    for i,nm in enumerate(['pvp','armas','fps','ping','coords','clock']): im.alpha_composite(icone(nm),(x+8+i*40,y+8))
    for j,(tipo,a,b,claro) in enumerate((('advancement','Progresso alcançado!','Idade da Pedra',0),('recipe','Novas receitas','Veja no livro de receitas',1),('system','Peaceful','Aviso do sistema',0))):
        e=min(1,max(0,(t-.6-j*1.2)/.35)); tx=960-int(320*(1-(1-e)**3)); ty=8+j*70
        if not e: continue
        im.alpha_composite(spr(f'toast/{tipo}',160,32),(tx-6 if e==1 else tx,ty))
        d=ImageDraw.Draw(im); im.alpha_composite(icone('logo' if 0 else 'armas',not claro),(tx+14,ty+18))
        d.text((tx+56,ty+12),a,font=F,fill=(20,20,24) if claro else (255,255,255)); d.text((tx+56,ty+36),b,font=F,fill=(60,60,66) if claro else (190,192,196))
    ImageDraw.Draw(im).text((10,10),'Simulação em GUI 2 · 1.19.2 a 1.20.1 · não é o jogo',font=F,fill=(200,200,200))
    im.convert('RGB').save(fr/f'{n:04}.jpg',quality=90)
Image.open(fr/'0060.jpg').save(out/'etapa13d58-foto.png',optimize=True)
mp4=out/'etapa13d58-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','12','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','27','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d58-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.58</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>',encoding='utf-8')
