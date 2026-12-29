# Foto do diagnóstico: o index.html real no navegador, com respostas de exemplo (não é o Electron)
import sys,json,pathlib
from playwright.sync_api import sync_playwright
raiz=pathlib.Path(__file__).resolve().parent
demo={'state':{'name':'Jogador','instances':[{'id':'demo','name':'PvP','version':'1.21.1','ram':4}],'versions':json.loads((raiz/'versions.json').read_text()),'maxRam':8,'cfg':{'intro':False}},
 'diag':[{'nivel':'ok','texto':'Mod Peaceful 1.21.1 conferido.'},{'nivel':'reparar','texto':'Fabric API duplicada: fabric-api-0.100.0+1.21.1.jar. Será desativada.'},{'nivel':'ok','texto':'Perfil do Fabric válido.'},{'nivel':'ok','texto':'3812 arquivos do jogo conferidos.'}]}
mock="const D=%s;window.peace=new Proxy({},{get:(_,n)=>n==='on'?()=>{}:async()=>D[n]??(n==='servers'||n==='installed'||n==='mods'?[]:null)});"%json.dumps(demo)
with sync_playwright() as p:
    b=p.chromium.launch();g=b.new_page(viewport={'width':960,'height':540});g.on('pageerror',lambda e:print('ERRO',e))
    g.add_init_script(mock);g.goto((raiz/'src/index.html').as_uri());g.wait_for_timeout(6000)
    g.evaluate("""()=>{editing={id:'demo'};const d=document.querySelector('#dlg');document.querySelector('#manut').style.display='flex';document.querySelector('#nm').value='PvP';const v=document.querySelector('#ver');v.value='1.21.1';d.showModal();document.querySelector('#ver1').click()}""")
    g.wait_for_timeout(800);g.evaluate("document.querySelector('#diag').scrollIntoView({block:'end'})")
    g.screenshot(path=sys.argv[1]);b.close()
