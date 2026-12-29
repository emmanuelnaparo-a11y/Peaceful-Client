import base64,pathlib
R=pathlib.Path(__file__).parent
h=(R/'src/index.html').read_text()
for n in ('fundo','icone','sigla'):
    h=h.replace('img/'+n+'.png','data:image/png;base64,'+base64.b64encode((R/'src/img'/(n+'.png')).read_bytes()).decode())
# vídeo: o app com um roteiro automático e dados SIMULADOS
h=h.replace('<script>',"""<script>(()=>{let f,s={name:null,instances:[],versions:['1.21.11','1.20.4','1.19.2'],maxRam:8};const c=()=>({...s,instances:[...s.instances]});
let sv=['exemplo.servidor.net'];window.peace={servers:async()=>sv,addServer:async i=>sv=[...sv,i],delServer:async i=>sv=sv.filter(s=>s!=i),discord(){},install:async a=>((window.demoHave||=[]).push(a.project),''),installed:async id=>[...(window.demoHave||=[])],search:async a=>{try{const r=await fetch('https://api.modrinth.com/v2/search?limit=24&offset='+a.offset+'&query='+encodeURIComponent(a.q)+'&facets='+encodeURIComponent(JSON.stringify([['project_type:'+a.type],['versions:'+a.version]])));if(!r.ok)throw 0;return await r.json()}catch{return{error:'Sem acesso ao Modrinth agora'}}},state:async()=>c(),on:x=>f=x,login:async()=>{f({code:'DEMO-CODE'});await new Promise(r=>setTimeout(r,1500));s.name='Jogador_Demo';return c()},logout:async()=>(s.name=null,c()),save:async i=>(s.instances.push({...i,id:'d'+s.instances.length}),c()),del:async()=>c(),cancel(){},
play(){let p=0;const t=setInterval(()=>{p+=4;f(p>100?{running:true}:{phase:'Simulação: baixando',pct:p});if(p>100)clearInterval(t)},100)}}})()</script><script>""",1)
demo='''<div style="position:fixed;z-index:20;left:50%;top:6px;transform:translateX(-50%);opacity:.6;font-size:11px">busca do Modrinth ao vivo · login, jogo e instalação simulados · clique para assumir</div><script>
const T=[[0,()=>{go('home');intro()}],[8,()=>$('#acc').click()],[11,()=>go('inst')],[12,()=>{$('#nm').value='Sobrevivência';$('#add').click()}],[14,()=>{go('explore');find()}],[16,()=>document.querySelector('.res button')?.click()],[20,()=>go('home')]];
let t0=performance.now(),n=0;
let stop=false;addEventListener('pointerdown',e=>{if(e.isTrusted)stop=true});
setInterval(()=>{if(stop)return;let t=(performance.now()-t0)/1000;if(t>24){t0=performance.now();n=0;t=0}while(n<T.length&&t>=T[n][0])T[n++][1]()},100)
</script>'''
pathlib.Path('/mnt/user-data/outputs/etapa3-v2-video.html').write_text(h.replace('</html>',demo+'</html>'))
