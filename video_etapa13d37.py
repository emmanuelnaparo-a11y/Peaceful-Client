# Vídeo 13d.37: HUD, chat e menu com a fonte lisa. Simulação em GUI 2, pixels reais (1 unidade = 2 pixels).
import sys,subprocess,base64,pathlib,tempfile
from PIL import Image,ImageDraw,ImageFont,ImageEnhance
raiz=pathlib.Path(__file__).parent; out=pathlib.Path(sys.argv[1]); out.mkdir(exist_ok=True,parents=True)
A=raiz/'mod/src/main/resources/assets/peaceful'
bg=ImageEnhance.Brightness(Image.open(A/'textures/menu/fundo.png').convert('L').resize((960,540))).enhance(.6).convert('RGB')
F=ImageFont.truetype(str(A/'font/medium.ttf'),16)   # size 8 x oversample 2
tmp=pathlib.Path(tempfile.mkdtemp())
def caixa(im,x,y,w,h,r,a=140):
    m=Image.new('L',(w*4,h*4),0); ImageDraw.Draw(m).rounded_rectangle((0,0,w*4-1,h*4-1),r*4,fill=a)
    im.paste((8,9,9),(x,y),m.resize((w,h),Image.LANCZOS))
def texto(d,x,y,s,c='#f4f6f5',anchor='la'): d.text((x+2,y+2),s,font=F,fill='#202223',anchor=anchor); d.text((x,y),s,font=F,fill=c,anchor=anchor)
chat=['<Ana> alguém vai para as ilhas?','<Bruno> já estou indo, me espera','<Lia> construí uma ponte nova','Jogador entrou na partida']
for f in range(120):
    t=f/15; im=bg.copy(); d=ImageDraw.Draw(im)
    if t<4.5:
        for i,s in enumerate(['FPS 144','Ping 42 ms','XYZ 128  64  -310','14:32']):
            y=16+i*40; caixa(im,16,y,int(F.getlength(s))+24,32,8); texto(d,28,y+7,s)
        for i,s in enumerate(chat[:1+int(t*1.2)]):
            y=360+i*32; caixa(im,8,y,460,32,4,100); texto(d,20,y+7,s)
        texto(d,480,190,'Ana','#f4f6f5','ma')
        d.line((470,270,490,270),fill='white',width=2); d.line((480,260,480,280),fill='white',width=2)
    else:
        texto(d,480,70,'Menu do jogo',anchor='ma')
        for i,s in enumerate(['Voltar ao jogo','Progressos','Estatísticas','Opções','Abrir para LAN','Salvar e sair do mundo']):
            y=130+i*52; caixa(im,280,y,400,40,8,170); texto(d,480,y+11,s,anchor='ma')
    texto(d,948,512,'Simulação em GUI 2 · não é o jogo','#b4b4b4','ra')
    im.save(tmp/f'{f:04d}.png')
    if f in (60,100): im.save(out/f"etapa13d37-foto-{'hud' if f==60 else 'menu'}.png")
m=out/'etapa13d37-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate','15','-i',str(tmp/'%04d.png'),'-pix_fmt','yuv420p','-crf','22',str(m)],check=True)
(out/'etapa13d37-video.html').write_text('<!doctype html><meta charset="utf-8"><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;max-height:100vh" src="data:video/mp4;base64,'+base64.b64encode(m.read_bytes()).decode()+'"></video>',encoding='utf-8')
