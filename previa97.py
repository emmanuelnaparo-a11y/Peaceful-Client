from pathlib import Path
from base64 import b64encode
import sys
assets=Path(__file__).parent/'mod/src/main/resources/assets'
def embed(f,t='image/png'):
    return 'data:'+t+';base64,'+b64encode(f.read_bytes()).decode()
hud=assets/'minecraft/textures/gui/sprites/hud'
page='''<!doctype html><html lang="pt-BR"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Peaceful · HUD · 13d.97</title>
<style>
@font-face{font-family:p;src:url(FONT)}
*{box-sizing:border-box}body{margin:0;min-height:100vh;background:#080a0f;display:grid;place-items:center;font:16px p;color:white}
main{position:relative;isolation:isolate;width:960px;height:540px;overflow:hidden;background:#27363c}
main:before{content:"";position:absolute;inset:0;background:linear-gradient(#0006,#0004),url(BACK) center/cover;z-index:-1}
header{position:absolute;right:20px;top:18px;font-size:13px;opacity:.85}
p,b{display:grid;place-items:center;background:#08090b80;color:var(--ink);text-shadow:1px 2px #0008;border-radius:10px;font-weight:normal}
p{margin:6px 8px;padding:0 15px;height:30px;width:max-content;border-radius:18px;white-space:pre}
aside{position:absolute;left:8px;bottom:98px;width:136px;display:grid;grid-template-columns:repeat(3,44px);gap:2px}
b{height:40px}b:first-child{grid-column:2}b:nth-child(2){grid-column:1}
i{position:absolute;left:8px;bottom:76px;display:grid;place-items:center;width:136px;height:20px;background:#08090b80;border-radius:10px}
i:before{content:"";background:var(--ink);width:60px;height:4px;border-radius:4px}
footer{position:absolute;bottom:40px;left:8px;display:flex;gap:4px}footer b{width:66px;height:32px}
.down{background:var(--tone);color:#0a0b0c;text-shadow:none}
img{position:absolute;bottom:0;width:364px;height:44px;left:298px}#selected{width:48px;height:46px;left:296px;bottom:-2px}
</style>
<main><header>PEACEFUL　 /　 13d.97　 ·　 Simulação em GUI 2</header>
<p>FPS  305</p><p>Ping  0 ms</p><p>CPS  0 | 0</p>
<aside><b>W</b><b>A</b><b>S</b><b>D</b></aside><i></i><footer><b>LMB</b><b>RMB</b></footer>
<img src="BAR" alt="Hotbar Peaceful"><img id="selected" src="SLOT" alt="Seleção"></main>
<script>
const main=document.querySelector("main"),keys=document.querySelectorAll("b"),slot=document.querySelector("#selected");
function draw(t){
 const h=(t%4000)/4000*6, a=.35, f=h%1, v=1-.65*f,u=.35+.65*f;
 const rgb=[[1,u,a],[v,1,a],[a,1,u],[a,v,1],[u,a,1],[1,a,v]][Math.floor(h)].map(n=>Math.round(n*255));
 const y=(rgb[0]*54+rgb[1]*183+rgb[2]*19)>>8,k=y<165?(165-y)/(255-y):0;
 main.style.setProperty("--tone","rgba("+rgb.join(",")+",.88)");
 main.style.setProperty("--ink","rgb("+rgb.map(n=>Math.round(n+(255-n)*k)).join(",")+")");
 keys.forEach((b,i)=>b.classList.toggle("down",Math.floor(t/560)%8===i));
 slot.style.left=(296+40*(Math.floor(t/850)%9))+"px";
 requestAnimationFrame(draw)
}
requestAnimationFrame(draw)
</script></html>'''
for k,v in [('FONT',embed(assets/'peaceful/font/semi.ttf','font/ttf')),('BAR',embed(hud/'hotbar.png')),('SLOT',embed(hud/'hotbar_selection.png')),('BACK',embed(Path(__file__).parent/'src/img/fundo.png'))]:
    page=page.replace(k,v,1)
Path(sys.argv[1]).write_text(page,'utf8')
