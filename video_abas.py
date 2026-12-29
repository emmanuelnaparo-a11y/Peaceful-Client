# Vídeo: abas de Criar mundo (simulação, GUI 2, 960x540)
import sys,subprocess,pathlib,tempfile
from PIL import Image,ImageDraw,ImageFont,ImageEnhance
raiz=pathlib.Path(__file__).parent; out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True)
bg=ImageEnhance.Brightness(Image.open(raiz/'mod/src/main/resources/assets/peaceful/textures/menu/fundo.png').convert('L').resize((960,540))).enhance(.45).convert('RGBA')
F=ImageFont.truetype('DejaVuSans.ttf',16); P=ImageFont.truetype('DejaVuSans.ttf',11)
tmp=pathlib.Path(tempfile.mkdtemp()); glow=[1,0,0]
for f in range(120):
    t=f/15; sel=int(t//2.7)%3; im=bg.copy(); d=ImageDraw.Draw(im,'RGBA')
    for i,n in enumerate(('Jogo','Mundo','Mais')):
        glow[i]+=((1 if i==sel else 0)-glow[i])*.35; g=glow[i]; x=90+i*262
        d.rounded_rectangle((x,8,x+254,40),16,fill=(18,20,22,216))
        d.rounded_rectangle((x,8,x+254,40),16,fill=(244,244,244,int(g*255)))
        d.text((x+127,24),n,font=F,anchor='mm',fill='#101114' if g>.5 else '#f4f4f4')
    for j,n in enumerate((('Nome do mundo: Novo Mundo','Modo de jogo: Sobrevivência','Dificuldade: Normal'),('Tipo de mundo: Padrão','Semente: aleatória','Gerar estruturas: sim'),('Regras do jogo','Experimentos','Pacotes de dados'))[sel]):
        y=120+j*56; d.rounded_rectangle((270,y,690,y+40),20,fill=(18,20,22,216),outline=(255,255,255,52)); d.text((480,y+20),n,font=F,anchor='mm',fill='#f4f4f4')
    for x,n in ((170,'Criar novo mundo'),(490,'Cancelar')):
        d.rounded_rectangle((x,488,x+300,528),20,fill=(18,20,22,216),outline=(255,255,255,52)); d.text((x+150,508),n,font=F,anchor='mm',fill='#f4f4f4')
    d.text((950,534),'Simulação · GUI 2 · não é o jogo',font=P,anchor='rd',fill='#b4b4b4')
    im.convert('RGB').save(tmp/f'{f:04d}.png')
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate','15','-i',str(tmp/'%04d.png'),'-c:v','libx264','-pix_fmt','yuv420p','-crf','30',str(out/'abas-criar-mundo.mp4')],check=True)
