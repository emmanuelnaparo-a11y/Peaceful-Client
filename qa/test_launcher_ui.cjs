const {JSDOM}=require('jsdom'),fs=require('fs'),assert=require('node:assert/strict')
const html=fs.readFileSync('src/index.html','utf8')
const dom=new JSDOM(html,{url:'https://example.invalid/',runScripts:'outside-only',pretendToBeVisual:true}),w=dom.window,d=w.document
const evaluate=code=>require('vm').runInContext(code,dom.getInternalVMContext());let deletes=0
const state={name:'QA',versions:['1.19.2'],instances:[{id:'qa',version:'1.19.2',name:'Boxpvp'}],maxRam:8,cfg:{intro:false,idioma:'en',tela:'janela'},versao:'dev'}
w.HTMLCanvasElement.prototype.getContext=()=>new Proxy({},{get:()=>()=>{}})
w.HTMLDialogElement.prototype.showModal=function(){this.open=true}
w.HTMLDialogElement.prototype.close=function(){this.open=false}
w.requestAnimationFrame=()=>{}
w.peace={state:async()=>state,on(){},servers:async()=>['a.test','b.test'],ping:async()=>({ok:false}),perfil:async()=>({name:'QA'}),del:async()=>{deletes++;return state},cfg:async({k,v})=>{state.cfg[k]=v;return state.cfg},studio:async({action})=>action==='stats'?[{name:'QA',version:'1.19.2',ms:120000,kills:3,best:2,days:1,deaths:1,fps:120,ram:512,samples:[[120,512]],crashes:0}]:action==='packs'?[{name:'PvP.zip',format:9,rank:-1,desc:'Test'}]:action==='bench'?[['1234567890123','119','75','30','1280x720']]:action==='crashInfo'?[{name:'latest.log',time:1234567890123,title:'Memória insuficiente',tip:'Teste',evidence:'OutOfMemoryError'}]:action==='media'?[]:''}
for(const f of ['src/studio.js','src/i18n.js'])evaluate(fs.readFileSync(f,'utf8'))
evaluate(html.split('<script>')[1].split('</script>')[0]+';window.showTab=i=>{go("cfg");aba=i;telaCfg()}')
const wait=()=>new Promise(r=>setTimeout(r,30))
;(async()=>{
 await wait()
 const q=x=>d.querySelector(x)
 assert.match(q('.nova').textContent,/New instance/)
 const probe=d.createElement('div')
 d.body.append(probe)
 probe.textContent='✓ Mod Peaceful 1.19.2 conferido.';await wait();assert.equal(probe.textContent,'✓ Peaceful mod 1.19.2 verified.')
 probe.textContent='! Cópia extra do Peaceful: old.jar. Será desativada.';await wait();assert.equal(probe.textContent,'! Extra copy of Peaceful: old.jar. It will be disabled.')
 probe.textContent='! 4 arquivo(s) do jogo com defeito. Serão baixados de novo.';await wait();assert.equal(probe.textContent,'! 4 damaged game files will be downloaded again.')
 probe.remove()
 const del=q('.acts button:last-child');del.click();await wait();assert.equal(deletes,0);del.click();await wait();assert.equal(deletes,1)
 for(let i=0;i<5;i++){
  w.showTab(i);await wait()
  const text=q('#ops').textContent
  assert(text.length>15)
  assert(!/Não|Abrir|Restaurar|Idioma|Nova instância|Memória|Pasta do jogo/.test(text))
 }
 for(const [action,expected] of [['packs','Enable'],['photo','Choose photo'],['bench','119 FPS'],['crashInfo','Out of memory']]){
  await w.plusPanel(action);await wait()
  assert(q('#painel98').textContent.includes(expected),q('#painel98').textContent)
 }
 await w.wrapped(true);await wait()
 assert.equal(d.querySelectorAll('.perfBars').length,2)
 await w.galleryClips();await wait();assert.match(q('#painel98').textContent,/No data/)
 q('.sv:last-child .pin').click();await wait();assert.equal(q('.sv b').textContent,'b.test')
 q('.sv .noicon').click();await wait();q('#painel98 input').value='Ranked'
 Array.from(d.querySelectorAll('#painel98 article button')).find(b=>b.textContent==='Save').click();await wait();assert.equal(q('.sv b').textContent,'Ranked')
 w.showTab(0);await wait()
 for(const lang of ['Portuguese','English']){
  Array.from(d.querySelectorAll('#ops button')).find(b=>b.textContent===lang).click();await wait()
  assert(q('.nova').textContent.includes(lang==='English'?'New instance':'Nova instância'))
 }
 console.log('UI OK')
})().catch(e=>{console.error(e);process.exitCode=1}).finally(()=>w.close())

