"""Verificação de arquivos, Discord e aviso de atualização na tela real do launcher, no navegador, com dados simulados (não é o Electron). Uso: python3 video_etapa13d16.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil,tempfile
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent.resolve(); out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True)
fr=pathlib.Path(tempfile.mkdtemp())
MOCK="""let c={aoAbrir:'manter',intro:true,ram:4,tela:'janela',tamanho:'854x480',java:'',discord:false};let ev=()=>{};
const s=()=>({name:'Jogador',instances:[{id:'a',name:'Sobrevivência',version:'1.21.1',ram:4}],versions:['1.21.1'],maxRam:8,cfg:{...c},versao:'0.3.0',temRepo:true});
window.peace=new Proxy({on:f=>ev=f,atualizacao:async()=>({nova:'0.4.0',url:'x'}),
verify:async()=>{for(let p=0;p<=100;p+=10){ev({verificando:p});await new Promise(r=>setTimeout(r,200))}return'2 com defeito apagado(s). Serão baixados de novo ao jogar.'},state:async()=>s(),cfg:async({k,v})=>{c[k]=v;return{...c}},cfgPadrao:async()=>(c={aoAbrir:'manter',intro:true,ram:4,tela:'janela',tamanho:'854x480',java:''}),
javaAuto:async()=>({...c,java:''}),pasta:async()=>''},{get:(t,k)=>t[k]||(async()=>[])});"""
erros=[]; n=0
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.on('pageerror',lambda e:erros.append(str(e)))
    g.add_init_script(MOCK); g.goto((S/'src/index.html').as_uri()); g.wait_for_timeout(5800)
    def grava(seg):
        global n
        for _ in range(int(seg*10)):
            g.screenshot(path=str(fr/f'{n:04}.jpg'),type='jpeg',quality=85); n+=1; g.wait_for_timeout(50)
    grava(1.8); g.click('nav button[data-p=inst]'); grava(.8); g.click('#cards >> text=Editar'); grava(1.5); g.click('#ver1'); grava(3.6)
    g.click('nav button[data-p=cfg]'); grava(1); g.click('#ops >> button:text-is("Ligado")'); grava(1.5)
    g.screenshot(path=str(out/'discord.png'))
    g.click('#cats button:text-is("Sobre")'); grava(.8); g.click('#ops >> button:text-is("Procurar atualização")'); grava(1.4)
    g.click('nav button[data-p=home]'); grava(1.4); g.screenshot(path=str(out/'inicio.png')); b.close()
mp4=out/'etapa13d16-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','10','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d16-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.16</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
shutil.rmtree(fr); print('erros na página:',erros,'quadros:',n)
