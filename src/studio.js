'use strict';
const kit101=(()=>{
 const action=(label,fn)=>{const b=el('button','btn',label);b.type='button';b.onclick=async()=>{b.disabled=true;try{await fn()}catch(e){if($('#painel98').open)$('#painel98 article').prepend(el('small','',e.message));else toast(e.message)}finally{b.disabled=false}};return b};
 const call=async(kind,action='list',name,id=sel)=>{
  const r=await api.studio({kind,action,id,name});if(r?.error)throw Error(r.error);return r;
 };
 const range=(label,x,a,b,fn)=>{
  const box=el('label'),s=el('span'),input=el('input');
  input.type='range';input.min=a;input.max=b;input.value=x;
  input.oninput=()=>{s.textContent=label+' · '+input.value;fn(+input.value)};
  s.textContent=label+' · '+x;box.append(s,input);return box;
 };
 const select=(items,fn)=>{
  const s=el('select');items.forEach((k,i)=>s.add(new Option(k,i)));s.onchange=()=>fn(+s.value);return s;
 };
 const media=row=>{
  const video=/\.(mp4|webm)$/i.test(row.name),e=el(video?'video':'img');
  if(video){e.loop=e.muted=e.autoplay=e.playsInline=true}
  e.src=row.url;e.onerror=()=>{if(e.isConnected)toast('Formato indisponível')};return e;
 };
 function look(node,p){node.style.filter='brightness('+p.light+'%) blur('+p.blur+'px)';if(node.tagName==='VIDEO')node.playbackRate=p.speed/100}
 function mountWall(host,node,p){
  host.replaceChildren();
  const fill=p.fit==='cover'||(node.tagName==='VIDEO'&&!p.fit);
  node.style.objectFit=fill?'cover':'contain';
  if(!fill&&node.tagName==='IMG'){
   const edge=node.cloneNode(false);
   edge.className='wallEdge';edge.removeAttribute('style');edge.alt='';
   host.append(edge);
  }
  host.append(node);look(node,p);
 }
 let files,token=0;
 async function wallpaper(){
  const n=++token,bg=$('#bg'),p=S.cfg?.wall;
  for(const v of bg.querySelectorAll('video')){v.pause();v.removeAttribute('src');v.load()}
  bg.replaceChildren();document.body.classList.remove('personal');
  if(!p?.name||busy||document.hidden||!S.name)return;
  try{
   files??=await call('wallpaper');
   const row=files.find(x=>x.name===p.name);if(!row||n!==token)return;
   const m=media(row);mountWall(bg,m,p);document.body.classList.add('personal');
  }catch{files=null}
 }
 window.addEventListener('resize',()=>$('.wallPreview')?.style.setProperty('--ratio',innerWidth/innerHeight));
 document.addEventListener('visibilitychange',wallpaper);
 function library(kind,title){
  const id=sel,body=mostrar98(title),bar=el('div','tools101'),list=el('div','grid101'),view=el('div','stage101');
  const wall=kind==='wallpaper',packs=['resourcepack','shader'].includes(kind);
  body.append(bar,view,list);
  const current=()=>body.contains(list)&&$('#painel98').open;
  async function load(op='list',file){
   const rows=await call(kind,op,file,id);if(!current())return;
   if(wall)files=rows;
   list.replaceChildren();view.replaceChildren();
   if(!rows.length)list.append(el('small','','Nenhum arquivo nesta pasta'));
   for(const row of rows){
    if(packs){
     const off=/\.disabled$/i.test(row.name);
     list.append(linha(row.name.replace(/\.disabled$/i,''),'',[[off?'Ativar':'Desativar',!off,()=>load('toggle',row.name).catch(e=>view.textContent=e.message)]]));continue;
    }
    const b=action(row.name,()=>{
     view.replaceChildren();
     if(/\.mcpr$/i.test(row.name)){view.append(el('small','','Abra o arquivo no ReplayMod'));return}
     const e=media(row);e.controls=true;view.append(e);
     if(wall){
      const p={name:row.name,light:65,blur:0,speed:100};
      if(S.cfg.wall?.name===row.name)Object.assign(p,S.cfg.wall);
      const frame=el('div','wallPreview');
      frame.style.setProperty('--ratio',innerWidth/innerHeight);
      const fit=select(['Foto inteira','Preencher com corte'],i=>{
       p.fit=i?'cover':'contain';mountWall(frame,e,p);
      });
      fit.setAttribute('aria-label','Wallpaper');
      fit.selectedIndex=p.fit==='cover'||(!p.fit&&e.tagName==='VIDEO')?1:0;
      view.replaceChildren(frame,fit);mountWall(frame,e,p);
      const control=(text,key,min,max)=>range(text,p[key],min,max,x=>{p[key]=x;look(e,p)});
      view.append(control('Brilho','light',20,130),control('Desfoque','blur',0,18));
      if(e.tagName==='VIDEO')view.append(control('Velocidade','speed',25,200));
      view.append(action('Aplicar',async()=>{await salvar('wall',p);$('#painel98').close()}));
     }
    });
    if(kind==='screens'){const img=el('img');img.loading='lazy';img.src=row.url;b.prepend(img)}
    list.append(b);
   }
  }
  bar.append(action('Abrir pasta',async()=>{const e=await call(kind,'folder',null,id);if(e)throw Error(e)}));
  if(packs)bar.append(action('Pesquisar no Modrinth',()=>{$('#painel98').close();go('explore');$('#type').value=kind;$('#target').value=id;find()}));
  else if(kind!=='screens')bar.append(action('Importar',()=>load('import')));
  if(wall)bar.append(action('Restaurar original',async()=>{await salvar('wall',null);await salvar('tema','original');$('#painel98').close()}));
  if(kind==='replay')bar.append(action('Vídeos',()=>library('videos','Vídeos')));
  load().catch(e=>view.textContent=e.message);
 }
 async function bench(){
  const id=sel,b=mostrar98('FPS Benchmark'),hint=el('small','','Na próxima abertura, jogue 35 segundos seguidos com o HUD visível. Compare a mesma cena.');
  b.append(hint,action('Agendar medição',async()=>{await call('benchmark','arm',null,id);hint.textContent='Medição agendada'}));
  try{for(const r of await call('benchmark','history'))b.append(linha(r.name+' · '+r.version,new Date(r.at).toLocaleString()+' · '+r.fps+' FPS · '+r.peak+' ms',[]))}catch(e){hint.textContent=e.message}
 }
 function skin(){
  const body=mostrar98('Skin Studio'),controls=el('div','tools101'),wrap=el('div','skin101'),pad=el('canvas'),model=el('canvas');
  pad.width=pad.height=64;model.width=440;model.height=500;
  const pen=pad.getContext('2d',{willReadFrequently:true}),c=model.getContext('2d'),paint=el('input'),file=el('input');
  paint.type='color';paint.value='#b6daff';file.type='file';file.accept='image/png';file.hidden=true;
  // Base de demonstração original, editável no mesmo mapa UV da skin importada.
  function fill(color,...rect){pen.fillStyle='#'+color;pen.fillRect(...rect)}
  for(const [x,y,w] of [[0,16,16],[16,16,24],[40,16,16],[16,48,16],[32,48,16]]){
   fill('222636',x,y,w,16);fill('313449',x,y+5,w,4);fill('151928',x,y+12,w,4);
   fill('9ea7c3',x,y+14,w,1);
  }
  fill('241f32',0,0,32,16);fill('453448',0,8,32,2);fill('362940',0,10,32,3);
  fill('e4ad97',8,10,8,6);fill('f4c6ac',9,11,6,4);
  for(const x of [9,13]){fill('fff0db',x,12,2,1);fill('23243a',x===9?10:13,12,1,2)}
  fill('cc887e',11,14,2,1);fill('211d32',40,8,8,2);
  for(const [x,l] of [[40,4],[41,2],[43,1],[44,2],[47,4]])fill('30243c',x,10,1,l);
  fill('f0e9dd',23,20,2,11);fill('b18653',20,21,8,1);
  for(const x of [40,32]){let y=x===40?16:48;fill('b18653',x,y+6,16,1);fill('dac6bd',x,y+12,16,1)}
  let angle=.32,erase=false,drag,undo=[],kind=0,style=0,clock=0,zoom=1;
  const cats=Object.keys(MESH),layers=new Map();
  const frame=c.createImageData(440,500),pixels=new Uint32Array(frame.data.buffer),depth=new Float32Array(pixels.length);
  let texture;
  function draw(){
   const C=Math.cos(angle),S=Math.sin(angle),scale=(kind===6||layers.has(6)?139:kind===0||layers.has(0)?151:181)*zoom;
   const tilt=kind===6?.63:.165,up=Math.sqrt(1-tilt*tilt);
   if(!texture)texture=pen.getImageData(0,0,64,64).data;
   pixels.fill(0);depth.fill(-Infinity);
   function project(x,y,z){
    const d=z*C+x*S;
    return [220+scale*(x*C-z*S),(kind===6?213:250)-scale*((y-1)*up-d*tilt),d*up+(y-1)*tilt];
   }
   // Orthographic z-buffer for overlapping feathers, translucent skin cutouts and jewels.
   function tri(a,b,d,col,uv,shade=1){
    const X=b[0]-a[0],Y=b[1]-a[1],U=d[0]-a[0],V=d[1]-a[1],det=X*V-Y*U;
    if(Math.abs(det)<.002)return;
    const x0=Math.max(0,Math.floor(Math.min(a[0],b[0],d[0]))),x1=Math.min(439,Math.ceil(Math.max(a[0],b[0],d[0])));
    const y0=Math.max(0,Math.floor(Math.min(a[1],b[1],d[1]))),y1=Math.min(499,Math.ceil(Math.max(a[1],b[1],d[1])));
    let packed=0xff000000|(col&255)<<16|(col&65280)|(col>>16);
    for(let y=y0;y<=y1;y++)for(let x=x0;x<=x1;x++){
     const dx=x+.5-a[0],dy=y+.5-a[1],s=(dx*V-dy*U)/det,t=(dy*X-dx*Y)/det;
     if(s<-.00001||t<-.00001||s+t>1.00001)continue;
     const k=440*y+x,z=a[2]+s*(b[2]-a[2])+t*(d[2]-a[2]);if(z<depth[k])continue;
     if(uv){
      const u=a[3]+s*(b[3]-a[3])+t*(d[3]-a[3]),v=a[4]+s*(b[4]-a[4])+t*(d[4]-a[4]);
      const p=4*((uv[0]+Math.min(uv[2]-1,Math.max(0,u*uv[2]|0)))+64*(uv[1]+Math.min(uv[3]-1,Math.max(0,v*uv[3]|0))));
      if(texture[p+3]<20)continue;
      packed=0xff000000|(texture[p+2]*shade<<16)|(texture[p+1]*shade<<8)|(texture[p]*shade|0);
     }
     depth[k]=z;pixels[k]=packed;
    }
   }
   function quad(v,col,uv,shade){
    tri(v[0],v[1],v[2],col,uv,shade);tri(v[0],v[2],v[3],col,uv,shade);
   }
   function box(x,y,z,w,h,d,color,uv){
    const pts=Array.from({length:8},(_,i)=>project(x+((i&1)-.5)*w,y+((i>>1&1)-.5)*h,z+((i>>2&1)-.5)*d));
    const idx=[[6,7,5,4],[3,2,0,1],[2,6,4,0],[7,3,1,5],[2,3,7,6],[4,5,1,0]];
    idx.forEach((indices,i)=>{
     const v=indices.map((n,j)=>[...pts[n],j===1||j===2?1:0,j>1?1:0]),[a,b,,e]=v;
     if((b[0]-a[0])*(e[1]-a[1])-(b[1]-a[1])*(e[0]-a[0])<=0)return;
     quad(v,color,uv[i],[1,.91,.73,.8,1,.58][i]);
    });
   }
   function part(x,y,w,h,d,u,v,U,V,bodyHeight=h/16){
    const map=(u,v)=>[[u+d,v+d,w,h],[u+d+w+d,v+d,w,h],[u,v+d,d,h],[u+d+w,v+d,d,h],[u+d,v,w,d],[u+d+w,v,w,d]];
    box(x,y,0,w/16,bodyHeight,d/16,0,map(u,v));
    box(x,y,0,w/16+.02,bodyHeight+.02,d/16+.02,0,map(U,V));
   }
   part(0,1.65,8,8,8,0,0,32,0);part(0,1.025,8,12,4,16,16,16,32);
   part(-.375,1.025,4,12,4,40,16,40,32);part(.375,1.025,4,12,4,32,48,48,48);
   part(-.125,.325,4,12,4,0,16,0,32,.65);part(.125,.325,4,12,4,16,48,0,48,.65);
   function accessory(k,i){
    const rows=MESH[cats[k]][i];
    if(k===7){
     rows[Math.floor(clock/.11)%8].forEach((color,n)=>{
      const p=(u,v)=>project((4-u)/16,1.36-v/16,-.18-.012*v);
      const x=n>>4,y=n%16;quad([p(x,y),p(x+1,y),p(x+1,y+1),p(x,y+1)],color);
     });return;
    }
    const turn=k===1?clock*.65:k===5?clock*1.3:0,cs=Math.cos(turn),sn=Math.sin(turn);
    const flap=.28+.24*Math.sin(clock*(2.3+i*.12)),cf=Math.cos(flap),sf=Math.sin(flap);
    for(let n=k===6?3:1;n>0;n--)for(const f of rows){
     const v=[];
     for(let j=1;j<=10;j+=3){
      let x=f[j],y=f[j+1],z=f[j+2];
      if(k===0){const u=Math.abs(x)-.12,b=z+.19;x=Math.sign(x)*(.12+u*cf+b*sf);z=-.19+b*cf-u*sf}
      if(k===6){x+=n%2?.14:-.14;z+=n*.36}
      if(k===1||k===5)y+=.035*Math.sin(clock*3);
      v.push(project(x*cs-z*sn,y,z*cs+x*sn));
     }
     quad(v,f[0]);
    }
   }
   for(const [k,i] of layers)if(k!==kind)accessory(k,i);
   accessory(kind,style);
   c.putImageData(frame,0,0);
  }
  model.onwheel=e=>{e.preventDefault();zoom=Math.max(.65,Math.min(2.5,zoom*Math.exp(-e.deltaY*.001)));draw()};
  if(typeof requestAnimationFrame==='function'){
   let last=0;
   function tick(t){
    if(!model.isConnected||!$('#painel98').open)return;
    if(t-last>49&&!document.hidden&&!busy&&[kind,...layers.keys()].some(k=>[0,1,5,7].includes(k))){
     last=t;clock=t/1000;draw();
    }
    requestAnimationFrame(tick);
   }
   requestAnimationFrame(tick);
  }
  controls.append(action('Fixar na prévia',()=>{layers.set(kind,style);draw()}),action('Limpar conjunto',()=>{layers.clear();zoom=1;draw()}));

  const save=()=>{if(undo.length>=32)undo.shift();undo.push(pen.getImageData(0,0,64,64))};
  const stroke=e=>{const r=pad.getBoundingClientRect(),x=Math.floor((e.clientX-r.left)*64/r.width),y=Math.floor((e.clientY-r.top)*64/r.height);pen.fillStyle=paint.value;if(erase)pen.clearRect(x,y,1,1);else pen.fillRect(x,y,1,1);texture=null;draw()};
  pad.onpointerdown=e=>{save();pad.setPointerCapture(e.pointerId);stroke(e)};pad.onpointermove=e=>{if(e.buttons===1)stroke(e)};
  model.onpointerdown=e=>{drag=e.clientX;model.setPointerCapture(e.pointerId)};
  model.onpointermove=e=>{if(e.buttons===1&&drag!=null){angle+=(e.clientX-drag)*.018;drag=e.clientX;draw()}};
  file.onchange=async()=>{if(!file.files[0])return;try{const img=await createImageBitmap(file.files[0]);if(img.width!==64||img.height!==64)throw Error();save();pen.clearRect(0,0,64,64);pen.drawImage(img,0,0);img.close();texture=null;draw()}catch{body.prepend(el('small','','Use PNG 64 × 64'))}};
  controls.append(file,action('Importar PNG',()=>file.click()),paint,select(['Pincel','Borracha'],i=>erase=!!i),action('Desfazer',()=>{if(undo.length){pen.putImageData(undo.pop(),0,0);texture=null;draw()}}),action('Salvar PNG',()=>{const a=el('a');a.href=pad.toDataURL();a.download='peaceful-skin.png';a.click()}));
  wrap.append(pad,model);body.append(controls,wrap,el('small','','Arraste para girar. Use a roda para o zoom. Equipe pelo Click GUI.'),select(['Asas','Auréola','Máscara','Coroa','Roupa','Aura','Pegadas','Capa'],i=>{kind=i;zoom=1;angle=i===7?3.45:i===0?-.18:.35;draw()}),select(STYLES,i=>{style=i;draw()}));draw();
 }
 function cape(){
  const id=sel,body=mostrar98('Cape Studio'),bar=el('div','tools101'),stage=el('div','tools101'),paint=el('input'),status=el('small');
  let index=0,t=0,erase=false;
  const make=()=>{const a=el('canvas','cape101');a.width=10;a.height=16;return a};
  const frames=Array.from({length:8},make),live=make();
  function seed(style){
   frames.forEach((a,f)=>{
    const c=a.getContext('2d');
    MESH.cape[style][f].forEach((b,n)=>{c.fillStyle='#'+b.toString(16).padStart(6,'0');c.fillRect(n>>4,n&15,1,1)});
   });
  }
  seed(0);
  paint.type='color';paint.value='#ffffff';
  frames.forEach(a=>{
   const mark=e=>{const r=a.getBoundingClientRect(),x=Math.floor((e.clientX-r.left)*10/r.width),y=Math.floor((e.clientY-r.top)*16/r.height),c=a.getContext('2d');c.fillStyle=paint.value;if(erase)c.clearRect(x,y,1,1);else c.fillRect(x,y,1,1)};
   a.onpointerdown=e=>{a.setPointerCapture(e.pointerId);mark(e)};a.onpointermove=e=>{if(e.buttons===1)mark(e)};
  });
  const show=()=>stage.replaceChildren(frames[index],live);
  const reset=select(STYLES,()=>{});bar.append(reset,action('Usar modelo',()=>seed(+reset.value)),paint,select(['Pincel','Borracha'],i=>erase=!!i),select(frames.map((_,i)=>String(i+1)+'/8'),i=>{index=i;show()}),action('Copiar anterior',()=>{const c=frames[index].getContext('2d');c.clearRect(0,0,10,16);c.drawImage(frames[(index+7)%8],0,0)}));
  body.append(bar,el('small','','Edite à esquerda. Salvar substitui a capa Studio desta instância.'),stage,action('Salvar na instância',async()=>{
   const images=frames.map(a=>{const b=el('canvas');b.width=64;b.height=32;const c=b.getContext('2d');c.drawImage(a,1,1);c.drawImage(a,12,1);return b.toDataURL()});
   await call('cape','save',images,id);status.textContent='Selecione Studio em Cape Studio no jogo';
  }),status);
  show();
  const timer=setInterval(()=>{if(!stage.isConnected||!$('#painel98').open){clearInterval(timer);return}
   if(!document.hidden){const c=live.getContext('2d');c.clearRect(0,0,10,16);c.drawImage(frames[t++%8],0,0)}
  },110);
 }
 return {skin,cape,library,bench,wallpaper};
})();
