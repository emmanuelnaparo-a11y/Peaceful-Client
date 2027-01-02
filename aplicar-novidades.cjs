const fs=require('node:fs'),path=require('node:path');
process.chdir(__dirname);
const root=['.','source'].find(d=>['package.json','main.js','preload.js','src/index.html'].every(f=>fs.existsSync(path.join(d,f))));
if(!root)throw Error('Extraia os arquivos junto do package.json do launcher e tente novamente.');
const notes=fs.readFileSync('NOVIDADES.md','utf8');
process.chdir(root);
const read=f=>fs.readFileSync(f,'utf8');
let main=read('main.js'),pre=read('preload.js'),html=read('src/index.html'),pkg=JSON.parse(read('package.json'));
if(!main.includes('const rota=')||!pre.includes('Object.fromEntries([')||!html.includes('id="cfg"')||!Array.isArray(pkg.build?.files))throw Error('Fonte diferente da esperada. Nenhum arquivo alterado.');
if(!main.includes("rota('novidades'"))main+="\nrota('novidades',()=>({versao:app.getVersion(),texto:fs.readFileSync(path.join(__dirname,'NOVIDADES.md'),'utf8')}));\n";
if(!pre.includes("'novidades'"))pre=pre.replace('Object.fromEntries([',"Object.fromEntries(['novidades',");
if(!pkg.build.files.includes('NOVIDADES.md'))pkg.build.files.push('NOVIDADES.md');
if(!html.includes('id="dnov"')){
const ui=String.raw`
<dialog id="dnov" style="width:min(480px,92vw);max-height:82vh;padding:22px;border-radius:20px">
<div style="display:flex;justify-content:space-between;align-items:center"><h2>Novidades</h2><form method="dialog"><button class="btn" aria-label="Fechar">✕</button></form></div>
<small class="release" style="opacity:.68"></small><div class="lista" style="display:grid;gap:8px"></div>
</dialog>
<script>
(()=>{
 const d=document.getElementById('dnov'),button=document.createElement('button');
 let loaded=false,key='';
 async function start(){
  if(loaded||!document.body.classList.contains('on')||!window.peace?.novidades)return;
  loaded=true;
  const n=await window.peace.novidades().catch(()=>null);if(!n?.texto){loaded=false;return}
  const title=n.texto.match(/^# (.+)$/m)?.[1]||n.versao;
  d.querySelector('.release').textContent=title;
  for(const [,icon,label,desc] of n.texto.matchAll(/^- (\S+) \*\*(.+?)\*\* — (.+?)\r?$/gm)){
   const row=document.createElement('div'),b=document.createElement('b'),p=document.createElement('p');
   row.style.cssText='padding:12px 14px;background:#ffffff0b;border-radius:13px';
   b.textContent=icon+'  '+label;p.textContent=desc;p.style.cssText='margin-top:5px;opacity:.75;line-height:1.45';
   row.append(b,p);d.querySelector('.lista').append(row)
  }
  if(!d.querySelector('.lista').children.length)return;
  key='pf-notes:'+title;
  const open=()=>{if(d.open)return;d.showModal();try{localStorage.setItem(key,'1')}catch{}};
  button.className='btn';button.textContent='Novidades';button.onclick=open;
  document.querySelector('#cfg>div').append(button);
  try{if(localStorage.getItem(key))return}catch{}
  const show=()=>{if(!document.body.classList.contains('on'))return;
   if(document.querySelector('dialog[open]')){document.querySelector('dialog[open]').addEventListener('close',show,{once:true});return}
   try{if(localStorage.getItem(key))return}catch{}open()};
  setTimeout(show,1500)
 }
 new MutationObserver(start).observe(document.body,{attributes:true,attributeFilter:['class']});start()
})();
</script>`;
if(!html.includes('</html>'))throw Error('HTML desconhecido.');
html=html.replace('</html>',()=>ui+'\n</html>');
}
for(const [file,data] of Object.entries({'main.js':main,'preload.js':pre,'src/index.html':html,'package.json':JSON.stringify(pkg,null,1)+'\n','NOVIDADES.md':notes})){
 if(fs.existsSync(file)&&read(file)===data)continue;
 if(fs.existsSync(file)){
 const backup=path.join('.backup-novidades',file);
 if(!fs.existsSync(backup)){fs.mkdirSync(path.dirname(backup),{recursive:true});fs.copyFileSync(file,backup)}
 }
 fs.writeFileSync(file,data)
}
console.log('Novidades aplicadas. Inclua NOVIDADES.md na raiz do launcher ao enviar ao GitHub.');
