from pathlib import Path
from base64 import b64encode
import sys
assets=Path(__file__).parent/'mod/src/main/resources/assets'
def embed(f,t='image/png'):
    return 'data:'+t+';base64,'+b64encode(f.read_bytes()).decode()
hud=assets/'minecraft/textures/gui/sprites/hud'
page='''<!doctype html><html lang="pt-BR"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Peaceful · HUD · 13d.98</title>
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
header{top:65px;font-size:12px}
#focus,#chart{position:absolute;border-radius:19px;background:#090b0fda;padding:9px 22px;color:var(--ink)}
#focus{top:20px;left:50%;transform:translateX(-50%);animation:enter 3.6s ease-in-out infinite}
#chart{right:16px;bottom:54px;padding:8px;width:176px;height:76px;border-radius:14px}
svg{display:block;color:var(--ink)}#spark{position:absolute;left:320px;top:182px}
#accent{position:absolute;bottom:2px;height:4px;width:28px;background:white;border-radius:4px;transition:left .14s ease-out}
@keyframes enter{0%,100%{top:-45px}10%,90%{top:20px}}
</style>
<main><header>PEACEFUL　 /　 13d.98　 ·　 Simulação em GUI 2</header>
<p>Abates  3</p><p>Ping  26 ms</p><p>CPS  5 | 0</p>
<aside><b>W</b><b>A</b><b>S</b><b>D</b></aside><i></i><footer><b>LMB</b><b>RMB</b></footer>
<img src="BAR" alt="Hotbar Peaceful"><img id="selected" src="SLOT" alt="Seleção"><div id="focus">Abates　·　3</div><div id="chart">Pico 26 ms<svg width="160" height="40" id="plot"></svg></div>
<svg id="spark" width="320" height="260"><ellipse cx="160" cy="216" rx="129" ry="29" stroke="currentColor" stroke-width="3" stroke-dasharray="2 6" fill="none"><animate attributeName="rx" values="15;129;130" dur="1.6s" repeatCount="indefinite"/><animate attributeName="opacity" values="1;0;0" dur="1.6s" repeatCount="indefinite"/></ellipse><text x="160" y="55" text-anchor="middle" fill="currentColor" font-size="24">4.5<animate attributeName="y" values="90;25;25" dur="1.6s" repeatCount="indefinite"/><animate attributeName="opacity" values="1;0;0" dur="1.6s" repeatCount="indefinite"/></text></svg>
<div id="accent"></div></main>
<script>
const main=document.querySelector("main"),keys=document.querySelectorAll("b"),slot=document.querySelector("#selected");
const chart=document.querySelector('#plot'),accent=document.querySelector('#accent');
for(let i=0;i<80;i++){let v=i%31===5?26:4+Math.round(5*Math.abs(Math.sin(i*17)));chart.innerHTML+='<rect x="'+i*2+'" y="'+(38-v)+'" width="2" height="'+v+'" fill="currentColor"/>'}
function draw(t){
 const h=(t%4000)/4000*6, a=.35, f=h%1, v=1-.65*f,u=.35+.65*f;
 const rgb=[[1,u,a],[v,1,a],[a,1,u],[a,v,1],[u,a,1],[1,a,v]][Math.floor(h)].map(n=>Math.round(n*255));
 const y=(rgb[0]*54+rgb[1]*183+rgb[2]*19)>>8,k=y<165?(165-y)/(255-y):0;
 main.style.setProperty("--tone","rgba("+rgb.join(",")+",.88)");
 main.style.setProperty("--ink","rgb("+rgb.map(n=>Math.round(n+(255-n)*k)).join(",")+")");
 keys.forEach((b,i)=>b.classList.toggle("down",Math.floor(t/560)%8===i));
 slot.style.left=(296+40*(Math.floor(t/850)%9))+"px";
 accent.style.left=(306+40*(Math.floor(t/850)%9))+"px";
 requestAnimationFrame(draw)
}
requestAnimationFrame(draw)
</script></html>'''
for k,v in [('FONT',embed(assets/'peaceful/font/semi.ttf','font/ttf')),('BAR',embed(hud/'hotbar.png')),('SLOT',embed(hud/'hotbar_selection.png')),('BACK',embed(Path(__file__).parent/'src/img/fundo.png'))]:
    page=page.replace(k,v,1)
Path(sys.argv[1]).write_text(page,'utf8')
