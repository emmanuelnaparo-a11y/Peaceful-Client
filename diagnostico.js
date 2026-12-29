// Diagnóstico por instância. diagnosticar() só lê; reparar() mexe apenas no que o diagnóstico apontou.
// Mundos, configurações e mods pessoais nunca são tocados; jar sobrando é desativado, não apagado.
const fs=require('fs'),path=require('path'),prep=require('./preparar'),verificar=require('./verificar');
const jars=dir=>{try{return fs.readdirSync(path.join(dir,'mods')).filter(f=>/\.jar(\.disabled)?$/i.test(f))}catch{return[]}};
const API=/^fabric-api-.*\.jar(\.disabled)?$/i;
// 'sim': o nome indica esta versão; 'talvez': mesma linha (ex.: +1.21 na 1.21.1); 'nao': outra linha
function serve(file,v){
  const m=file.match(/\+(1\.\d+(?:\.\d+)?)\.jar/i);if(!m)return'talvez';
  if(m[1]===v)return'sim';
  return m[1].split('.')[1]===v.split('.')[1]?'talvez':'nao';
}
const vazio=f=>fs.statSync(f).size===0;
// Fabric API ativa e utilizável já presente na pasta (instalada à mão ou pelo launcher)
function apiAtiva(dir,v){
  return jars(dir).find(f=>API.test(f)&&!f.endsWith('.disabled')&&serve(f,v)!=='nao'&&!vazio(path.join(dir,'mods',f)));
}
function desativar(f){let to=f+'.disabled',n=1;while(fs.existsSync(to))to=f+'.'+ ++n+'.disabled';fs.renameSync(f,to)}
function plano(base,root,inst){
  const v=inst.version;prep.javaFor(v);
  const dir=path.join(root,'instances',inst.id),mods=path.join(dir,'mods'),itens=[];
  const item=(nivel,texto,acao)=>itens.push({nivel,texto,acao});
  try{
    const jar=prep.checkJar(base,v),f=path.join(mods,'peaceful.jar');
    if(fs.existsSync(f)&&fs.readFileSync(f).equals(jar.data))item('ok','Mod Peaceful '+v+' conferido.');
    else item('reparar','Mod Peaceful ausente ou diferente do pacote.',()=>prep.installJar(dir,jar));
  }catch(e){item('manual',e.message)}
  for(const f of jars(dir))if(/^peaceful.*\.jar$/i.test(f)&&f!=='peaceful.jar')
    item('reparar','Cópia extra do Peaceful: '+f+'. Será desativada.',()=>desativar(path.join(mods,f)));
  const apis=jars(dir).filter(f=>API.test(f)),ativas=apis.filter(f=>!f.endsWith('.disabled'));
  const nota=f=>vazio(path.join(mods,f))?0:{sim:2,talvez:1,nao:0}[serve(f.replace(/\.disabled$/,''),v)];
  const melhor=[...ativas].sort((a,b)=>nota(b)-nota(a))[0];
  for(const f of ativas){
    if(!nota(f))item('reparar','Fabric API vazia ou de outra versão: '+f+'. Será desativada.',()=>desativar(path.join(mods,f)));
    else if(f!==melhor)item('reparar','Fabric API duplicada: '+f+'. Será desativada.',()=>desativar(path.join(mods,f)));
    else if(nota(f)===1)item('aviso','Fabric API '+f+': o nome não confirma a versão '+v+'. Mantida.');
    else item('ok','Fabric API: '+f+'.');
  }
  if(!melhor||!nota(melhor)){
    const parada=apis.find(f=>f.endsWith('.jar.disabled')&&nota(f)===2);
    if(parada)item('reparar','Fabric API desativada. Será reativada.',()=>fs.renameSync(path.join(mods,parada),path.join(mods,parada.slice(0,-9))));
    else item('aviso','Sem Fabric API ativa. O launcher baixa ao jogar.');
  }
  const perfil=path.join(root,'versions','fabric-'+v,'fabric-'+v+'.json');
  if(!fs.existsSync(perfil))item('aviso','Perfil do Fabric ainda não criado. Será criado ao jogar.');
  else{
    let ok=false;try{ok=prep.validProfile(JSON.parse(fs.readFileSync(perfil,'utf8')),v)}catch{}
    if(ok)item('ok','Perfil do Fabric válido.');
    else item('reparar','Perfil do Fabric inválido. Será recriado ao jogar.',()=>fs.rmSync(perfil,{force:true}));
  }
  return itens;
}
async function arquivos(root,v,andamento,so){
  try{return await verificar(root,v,andamento,so)}
  catch(e){if(/Abra o jogo/.test(e.message))return null;throw e}
}
async function diagnosticar(base,root,inst,andamento){
  const itens=plano(base,root,inst).map(({nivel,texto})=>({nivel,texto}));
  const r=await arquivos(root,inst.version,andamento,true);
  // o perfil cortado já tem a própria linha: não contar duas vezes
  if(r?.defeito&&itens.some(i=>i.texto.startsWith('Perfil do Fabric inválido'))){r.defeito--;if(!r.defeito&&!r.conferidos)r.vazio=true}
  if(!r||r.vazio)itens.push({nivel:'aviso',texto:'Arquivos do jogo ainda não baixados.'});
  else if(r.defeito)itens.push({nivel:'reparar',texto:r.defeito+' arquivo(s) do jogo com defeito. Serão baixados de novo.'});
  else itens.push({nivel:'ok',texto:r.conferidos+' arquivos do jogo conferidos.'});
  return itens;
}
async function reparar(base,root,inst,andamento){
  // o perfil inválido sai antes: a verificação apagaria o JSON cortado de qualquer forma
  for(const i of plano(base,root,inst))if(i.acao)i.acao();
  await arquivos(root,inst.version,andamento,false);
  return diagnosticar(base,root,inst,andamento);
}
module.exports={diagnosticar,reparar,apiAtiva,serve};
