"""Prévia visual do launcher com a animação original. Sem Electron ou login."""
from pathlib import Path
import base64, sys, json
root=Path(__file__).resolve().parent
s=(root/'src/index.html').read_text('utf8')
for f in (root/'src/img').glob('*.png'):
    s=s.replace('img/'+f.name,'data:image/png;base64,'+base64.b64encode(f.read_bytes()).decode())
demo="""const api={
  state:async()=>({name:'Manel',instances:[{id:'demo',name:'PvP',version:'1.21.1',ram:4}],
    versions:VERSOES,maxRam:8,cfg:{intro:true}}),
  on(){},servers:async()=>[]
};
document.addEventListener('click',e=>{
  if(e.target.closest('#intro'))return;
  e.stopImmediatePropagation();e.preventDefault();
  if(document.body.classList.contains('on'))toast('Prévia visual · F5 para rever a abertura');
},true);
""".replace('VERSOES',json.dumps(json.loads((root/'versions.json').read_text())))
s=s.replace('const api=window.peace;',demo).replace('try{sel=localStorage.sel}catch{}','')
s=s.replace('await window.peace?.perfil()','null')
assert 'window.peace' not in s and 'intro:true' in s and 'timer=setTimeout(skip,4200)' in s
Path(sys.argv[1]).write_text(s,'utf8')

