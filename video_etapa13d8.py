"""A tela real do launcher no navegador, com dados simulados (não é o Electron). Uso: python3 video_etapa13d8.py SAIDA"""
import pathlib,sys,subprocess,base64,shutil
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent.resolve(); out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True)
fr=pathlib.Path('/tmp/frd8'); shutil.rmtree(fr,ignore_errors=True); fr.mkdir()
MOCK="""const L=[{id:'a',name:'Sobrevivência',version:'1.21.1',ram:4}];const s=()=>({name:'Jogador',instances:[...L],versions:['1.21.1'],maxRam:8});
window.peace=new Proxy({on:()=>{},state:async()=>s(),dup:async()=>{L.push({id:'b',name:'Sobrevivência (cópia)',version:'1.21.1',ram:4});return{...s(),msg:'Instância duplicada'}},
backup:async()=>'Backup guardado (ficam os 3 últimos)',import:async()=>'12 mods importados, 2 pulados. Confira se são da versão 1.21.1.',expPerfil:async()=>'Perfil exportado',impPerfil:async()=>'Perfil aplicado. Vale na próxima vez que abrir o jogo.',restore:async()=>'Restaurado o backup de 28/12/2026, 14:02'},{get:(t,k)=>t[k]||(async()=>[])});"""
erros=[]; n=0
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); g.on('pageerror',lambda e:erros.append(str(e)))
    g.add_init_script(MOCK); g.goto((S/'src/index.html').as_uri()); g.wait_for_timeout(5500)
    def grava(seg):
        global n
        for _ in range(int(seg*10)):
            g.screenshot(path=str(fr/f'{n:04}.jpg'),type='jpeg',quality=85); n+=1; g.wait_for_timeout(60)
    g.click('nav button[data-p=inst]'); grava(1.5)
    g.click('#cards >> text=Editar'); grava(3)
    g.click('#pexp'); grava(2.5)
    g.click('#cards >> text=Editar'); grava(1.5); g.click('#pimp'); grava(3); b.close()
mp4=out/'etapa13d8-video.mp4'
subprocess.run(['ffmpeg','-v','error','-y','-framerate','10','-i',str(fr/'%04d.jpg'),'-c:v','libx264','-crf','28','-pix_fmt','yuv420p','-movflags','+faststart',str(mp4)],check=True)
(out/'etapa13d8-video.html').write_text('<!doctype html><meta charset=utf-8><title>13d.8</title><body style="margin:0;background:#000"><video src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'" autoplay loop muted controls playsinline style="width:100vw;height:100vh"></video>')
print('erros na página:',erros)
