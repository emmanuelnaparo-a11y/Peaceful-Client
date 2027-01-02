'use strict';
// Sem dependências do Electron. A mesma lógica roda no teste offline.
function memoria(total,livre,limite,mods=0){
  const teto=Math.max(2,Math.min(limite,Math.floor(total*.5),Math.floor(livre-1.5)));
  const alvo=(total>=24?6:total>=12?4:total>=8?3:2)+(mods>=80?2:0);
  return Math.min(alvo,teto);
}
function causa(log){
  if(require('./grafico').amd(log))return 'Falha nativa no driver OpenGL da AMD (atio6axx.dll). Clique em Jogar novamente para testar em janela, sem shaders do Iris e sem Ixeris. Se continuar, atualize o driver AMD e confira o relatório hs_err_pid do jogo.';
  const casos=[
    [/OutOfMemoryError: Java heap space|GC overhead limit exceeded/i,'A memória do Java esgotou. Confira a RAM da instância e os pacotes de textura.'],
    [/Could not reserve enough space|native memory allocation|unable to create native thread/i,'Faltou memória livre no Windows. Feche outros programas ou reduza a RAM do jogo.'],
    [/UnsupportedClassVersionError|class file version|requires (?:version .* of )?java/i,'Java incompatível. Selecione Java automático em Ajustes.'],
    [/Duplicate (?:versions of )?mod|duplicate mods|duplicated mod/i,'Há cópias do mesmo mod. Abra Conflitos e confira as versões.'],
    [/Incompatible mods|ModResolutionException|requires version .*which is missing/i,'Dependência ausente ou incompatível. Confira o Fabric e as versões dos mods.'],
    [/MixinApplyError|InvalidInjectionException|Mixin transformation|InjectionError/i,'Falha ao aplicar um mixin. Confira o mod citado em Caused by e a versão do Minecraft.'],
    [/GLFW error 65542|OpenGL.*not supported|Pixel format not accelerated/i,'A placa de vídeo não iniciou o OpenGL necessário. Confira o driver e a GPU usada.'],
    [/no space left|ENOSPC/i,'O disco está sem espaço.'],
    [/UnknownHostException|ETIMEDOUT|ECONNRESET/i,'A conexão falhou. Confira a rede antes de tentar baixar novamente.'],
    [/Invalid session|InvalidCredentials|invalid_grant/i,'Sessão expirada. Entre novamente com a conta Microsoft.']
  ];
  return casos.find(([p])=>p.test(log))?.[1]||'Causa não identificada. Abra o registro e procure a primeira linha Caused by.';
}
function conflitos(mods,satisfaz){
  const grupos=new Map(),erros=new Set();
  for(const m of mods){
    if(!m?.id||typeof m.id!=='string')continue;
    if(!grupos.has(m.id))grupos.set(m.id,[]);
    grupos.get(m.id).push(m);
  }
  for(const [id,grupo] of grupos){
    if(grupo.length>1)erros.add(id+' duplicado · '+grupo.map(m=>m.file).join(', '));
    for(const m of grupo)for(const tipo of ['breaks','conflicts','depends']){
      for(const [outro,regra] of Object.entries(m[tipo]||{})){
        // Dependências embutidas e aliases podem não aparecer na lista.
        if(!grupos.has(outro))continue;
        for(const alvo of grupos.get(outro)){
          const match=satisfaz(alvo.version,regra);
          if(match==null||match===(tipo==='depends'))continue;
          erros.add(id+' · '+(tipo==='depends'?'requer ':tipo==='breaks'?'incompatível com ':'alerta para ')+outro+' '+String(regra)+' (ativo '+alvo.version+')');
        }
      }
    }
  }
  return [...erros];
}
function perfil(code){
  return typeof code==='string'&&/^PAZ1-[a-zA-Z0-9_+/-]{2,7995}={0,2}$/.test(code)&&code.length<=8000;
}
function tempo(ms){const min=Math.floor(ms/60000);return Math.floor(min/60)+'h '+String(min%60).padStart(2,'0')+'min'}
module.exports={memoria,causa,conflitos,perfil,tempo};
