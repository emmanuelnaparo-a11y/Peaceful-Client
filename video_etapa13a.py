"""Launcher real (src/index.html) no Chromium, 960x540, com dados de exemplo. Uso: python3 video_etapa13a.py SAIDA"""
import pathlib,subprocess,sys,base64,tempfile
from playwright.sync_api import sync_playwright
S=pathlib.Path(__file__).parent.resolve();out=pathlib.Path(sys.argv[1]);out.mkdir(exist_ok=True)
MOCK="""let M=[{file:'fabric-api.jar',name:'fabric-api',on:true},{file:'sodium.jar',name:'sodium',on:true},{file:'iris.jar',name:'iris',on:true}];
const I=[{id:'1',name:'Survival',version:'1.21.1',ram:4,foto:'img/icone.png'},{id:'2',name:'PvP',version:'1.20.4',ram:4,foto:'img/fundo.png'},{id:'3',name:'Criativo',version:'1.19.2',ram:2}];
window.peace={state:async()=>({name:'Jogador',instances:I,versions:['1.21.1','1.20.4','1.19.2'],maxRam:8}),servers:async()=>['exemplo.net','pvp.exemplo.net','fora.exemplo.net'],
ping:ip=>new Promise(r=>setTimeout(()=>r(ip[0]=='f'?{ok:false}:{ok:true,online:ip[0]=='e'?128:42,max:500,ms:ip[0]=='e'?38:71,motd:'Exemplo'}),ip[0]=='e'?1500:2100)),
mods:async()=>M,modChange:async({file,action})=>{M=action=='remove'?M.filter(m=>m.file!=file):M.map(m=>m.file==file?{...m,on:!m.on}:m);return{mods:M}},on(f){this.f=f},edit:async e=>{Object.assign(I.find(i=>i.id==e.id),e);return{name:'Jogador',instances:I,versions:['1.21.1','1.20.4','1.19.2'],maxRam:8}},play(){const f=this.f;[[200,{phase:'Preparando'}],[600,{phase:'Baixando Java 21'}],[1200,{phase:'Preparando Fabric'}],[1800,{phase:'Baixando assets',pct:35}],[2300,{phase:'Baixando assets',pct:90}],[2800,{running:true}],[3800,{ready:true}]].forEach(([t,m])=>setTimeout(()=>f(m),t))},cancel(){},del:async()=>({instances:I,versions:[]})};
addEventListener('DOMContentLoaded',()=>{const d=document.createElement('div');d.textContent='Simulação · dados de exemplo';d.style.cssText='position:fixed;top:4px;left:50%;translate:-50%;z-index:99;font:10px sans-serif;opacity:.7';document.body.append(d)})"""
tmp=tempfile.mkdtemp()
with sync_playwright() as p:
    b=p.chromium.launch();c=b.new_context(viewport={'width':960,'height':540},record_video_dir=tmp,record_video_size={'width':960,'height':540})
    g=c.new_page();g.add_init_script(MOCK);g.route('**/fonts.googleapis.com/**',lambda r:r.abort());g.goto((S/'src/index.html').as_uri());w=g.wait_for_timeout
    w(1500);g.screenshot(path=str(out/'intro.png'));w(3200);g.click('nav button[data-p=inst]');w(1800);g.screenshot(path=str(out/'inst.png'))
    g.locator('.ic .btn:text("Editar")').nth(2).click();w(900);g.set_input_files('#file',str(S/'src/img/sigla.png'));w(900);g.fill('#nm','');g.type('#nm','Meu mundo',delay=90);w(700);g.screenshot(path=str(out/'editar.png'));print('NOME',g.input_value('#nm'));g.click('#add');w(1600);g.screenshot(path=str(out/'fim.png'))
    v=g.video.path();c.close();b.close()
mp4=out/'etapa13a3-video.mp4'
subprocess.run(['ffmpeg','-y','-loglevel','error','-i',v,'-vf','setpts=1.0*PTS','-c:v','libx264','-pix_fmt','yuv420p','-crf','28','-r','24',str(mp4)],check=True)
(out/'etapa13a3-video.html').write_text('<!doctype html><meta charset=utf-8><title>Etapa 13a</title><body style="margin:0;background:#000"><video autoplay loop muted controls playsinline style="width:100%;height:100vh" src="data:video/mp4;base64,'+base64.b64encode(mp4.read_bytes()).decode()+'"></video>')
