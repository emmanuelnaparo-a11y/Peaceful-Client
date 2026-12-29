# Vídeo 13d.51: o index.html real no navegador, com respostas de exemplo (não é o Electron). Confere que nada sai da tela.
import sys,json,pathlib,subprocess,tempfile,base64
from playwright.sync_api import sync_playwright
raiz=pathlib.Path(__file__).resolve().parent; out=pathlib.Path(sys.argv[1]); out.mkdir(parents=True,exist_ok=True)
html=pathlib.Path(sys.argv[2]) if len(sys.argv)>2 else raiz/'src/index.html'
diag=[{'nivel':'ok','texto':'Mod Peaceful 1.21.1 conferido.'},{'nivel':'reparar','texto':'Fabric API duplicada: fabric-api-0.100.0+1.21.1.jar. Será desativada.'},{'nivel':'ok','texto':'Perfil do Fabric válido.'},{'nivel':'ok','texto':'3812 arquivos do jogo conferidos.'}]
demo={'state':{'name':'Jogador','instances':[{'id':'demo','name':'PvP','version':'1.21.1','ram':4}],'versions':json.loads((raiz/'versions.json').read_text()),'maxRam':8,'cfg':{'intro':False}},'diag':diag,'fix':[diag[0],{'nivel':'ok','texto':'Cópia extra da Fabric API desativada.'},*diag[2:]]}
mock="const D=%s;window.peace=new Proxy({},{get:(_,n)=>n==='on'?()=>{}:async()=>D[n]??(n==='servers'||n==='installed'||n==='mods'?[]:null)});"%json.dumps(demo)
FORA="""()=>[...document.querySelectorAll('#dlg h2,#dlg>.foto,#nm,#ver,#ram,#manut .btn,#dlg>.acts .btn')].filter(e=>{const r=e.getBoundingClientRect();return r.top<0||r.bottom>innerHeight||r.left<0||r.right>innerWidth}).map(e=>e.id||e.textContent)"""
tmp=pathlib.Path(tempfile.mkdtemp()); n=0
with sync_playwright() as p:
    b=p.chromium.launch(); g=b.new_page(viewport={'width':960,'height':540}); erros=[]; g.on('pageerror',lambda e:erros.append(str(e)))
    g.add_init_script(mock); g.goto(html.resolve().as_uri()); g.wait_for_timeout(1500)
    def grava(seg):
        global n
        for _ in range(int(seg*10)): g.screenshot(path=str(tmp/f'{n:04}.png')); n+=1; g.wait_for_timeout(60)
    g.evaluate("editar(S.instances[0])"); grava(2.5); g.click('#ver1'); grava(3.5)
    print('fora da tela:',g.evaluate(FORA)); g.screenshot(path=str(out/'etapa13d51-foto.png'))
    g.click('#diag button'); grava(3)
    for w,h in ((960,540),(1280,720),(860,500)):
        g.set_viewport_size({'width':w,'height':h}); g.wait_for_timeout(300); print(w,h,'fora:',g.evaluate(FORA))
    b.close(); print('erros:',erros)
m=out/'etapa13d51-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate','10','-i',str(tmp/'%04d.png'),'-pix_fmt','yuv420p','-crf','28',str(m)],check=True)
(out/'etapa13d51-video.html').write_text('<!doctype html><meta charset="utf-8"><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;max-height:100vh" src="data:video/mp4;base64,'+base64.b64encode(m.read_bytes()).decode()+'"></video>',encoding='utf-8')
