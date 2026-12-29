"""Login antes de tudo, abertura e client: tela real no navegador, com conta simulada (não é o Electron). Uso: python3 video_etapa13d17.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil,tempfile,time
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent.resolve(); out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True)
fr=pathlib.Path(tempfile.mkdtemp())
MOCK="""let ev=()=>{},nome=null;window.chamadas=[];
const s=()=>({name:nome,instances:nome?[{id:'a',name:'Sobrevivência',version:'1.21.1',ram:4}]:[],versions:['1.21.1'],maxRam:8,cfg:{intro:true},versao:'0.3.0'});
window.peace=new Proxy({on:f=>ev=f,state:async()=>s(),perfil:async()=>null,logout:async()=>{nome=null;return s()},
login:async()=>{await new Promise(r=>setTimeout(r,600));ev({code:'KQ7M-X2FA'});await new Promise(r=>setTimeout(r,2600));nome='Jogador';return s()}},
{get:(t,k)=>t[k]||(async()=>{chamadas.push(k);return[]})});"""
erros=[]
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.on('pageerror',lambda e:erros.append(str(e)))
    g.route('https://fonts.googleapis.com/**',lambda r:r.abort())
    quadros=[]; ini=time.time()
    def grava(seg):
        fim=time.time()+seg
        while time.time()<fim:
            f=fr/f'{len(quadros):04}.jpg'; t=time.time(); g.screenshot(path=str(f),type='jpeg',quality=80); quadros.append((f,t))
    visivel=lambda sel:g.evaluate(f"getComputedStyle(document.querySelector('{sel}')).visibility!='hidden'&&getComputedStyle(document.querySelector('{sel}')).display!='none'")
    g.add_init_script(MOCK); g.goto((S/'src/index.html').as_uri()); g.wait_for_timeout(300)
    g.keyboard.press('Escape'); g.wait_for_timeout(100)
    assert visivel('#gate') and not visivel('#intro') and g.evaluate("!document.body.classList.contains('on')"),'entrou sem login'
    assert g.evaluate('chamadas.length')==0,'pediu dados sem login'
    grava(1.6); g.click('#gentrar'); grava(3); g.screenshot(path=str(out/'codigo.png')); grava(.6); grava(5.4)
    assert not visivel('#gate') and g.evaluate("document.body.classList.contains('on')"),'não entrou'
    g.screenshot(path=str(out/'client.png')); g.click('#acc'); grava(1.6)
    assert visivel('#gate') and g.evaluate("!document.body.classList.contains('on')"),'sair não voltou ao login'
    # entra de novo: a abertura tem que tocar outra vez
    g.click('#gentrar'); g.wait_for_timeout(3900); assert visivel('#intro') and visivel('#word'),'abertura não repetiu'
    b.close()
# cada quadro dura o tempo real até o próximo
lista=fr/'l.txt'; lista.write_text(''.join(f"file '{f}'\nduration {(quadros[i+1][1]-t) if i+1<len(quadros) else .2:.3f}\n" for i,(f,t) in enumerate(quadros)))
mp4=out/'etapa13d17-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-f','concat','-safe','0','-i',str(lista),'-vf','fps=20','-c:v','libx264','-crf','29','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d17-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.17</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
shutil.rmtree(fr); print('erros na página:',erros,'quadros:',len(quadros))
