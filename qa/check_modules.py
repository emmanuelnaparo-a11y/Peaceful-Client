"""Teste de módulos dos JARs oficiais compilados. Sem acesso à conta ou aos mundos."""
from pathlib import Path
import json,csv,subprocess as sp,os,re,sys,tempfile,zipfile
src=Path(__file__).resolve().parents[1]
versions=json.loads((src/'versions.json').read_text())
jars=Path(sys.argv[1]).resolve() if len(sys.argv)>1 else src/'saida'
output=Path(sys.argv[2]) if len(sys.argv)>2 else src/'audit.csv'
rows=[]
with tempfile.TemporaryDirectory() as temp:
 classes=Path(temp)
 sp.run(['javac','-encoding','UTF-8','-proc:none','-d',temp,'-cp',str(jars/'peaceful-1.19.2.jar'),str(src/'qa/Audit.java')],check=True)
 for v in versions:
  jar=jars/f'peaceful-{v}.jar'
  if not jar.exists() and '--partial' in sys.argv:continue
  lines=sp.check_output(['java','-ea','-Dstdout.encoding=UTF-8','-cp',temp+os.pathsep+str(jar),'peaceful.Audit'],encoding='utf8').splitlines()
  with zipfile.ZipFile(jar) as z:
   assert json.loads(z.read('fabric.mod.json'))['depends']['minecraft']==v
   assert len(lines)==96
   ids={line.split('\t')[0] for line in lines}
   assert not ids.intersection({'REVENGE','VICTORY','RIVAL','MILESTONE','CINEMA','HANDGLOW','ISLAND','WATERMARK','HISTORY'})
   assert {'MEDIA','KILLFX','NSTUFF','SHULKERTIPS','INVANIM'}<=ids
   assert b'pf_totems' in z.read('peaceful/Totems.class')
   assert b'remaining' in z.read('peaceful/Hud.class')
   assert b'peaceful/Media' in z.read('peaceful/mixin/MouseMixin.class')
   assert b'GpuBudget' in z.read('peaceful/Visual.class')
   assert b'peaceful.gpu' in z.read('peaceful/GpuBudget.class')
   for sprite in ('play','pause','empty'):
    assert 'assets/peaceful/textures/gui/player_'+sprite+'.png' in z.namelist()
   assert b'Set-PeaceSpotifyVolume' in z.read('assets/peaceful/media.txt')
   assert b'GetTimelineProperties' in z.read('assets/peaceful/media.txt')
   assert b'finish' in z.read('peaceful/Combat.class')
   assert b'TARGETRING' in z.read('peaceful/ClickGui.class')
   assert b'listFiles' in z.read('peaceful/Inventario.class')
   assert b'ClickGui' in z.read('peaceful/ClickGui.class')
   hud=z.read('peaceful/Hud.class')
   assert b'peaceful/Duel' in hud and b'Combat HUD' in z.read('peaceful/Module.class'),v
   assert b'Santos' not in hud and b'Manel' not in hud,v
   packet=z.read('peaceful/mixin/TotemMixin.class')
   assert b'peaceful/Duel' in packet and b'peaceful/Duel' in z.read('peaceful/Combat.class'),v
   if v in ('1.19.2','1.19.3'):
    assert b'hurt' in packet and b'class_8143' not in packet,v
   else:
    assert b'class_8143' in packet and b'damage' in packet,v
   assert b'peaceful$feed' in packet and b'peaceful/Match' in packet,v
   assert 'DropMixin' in json.loads(z.read('peaceful.mixins.json'))['client'],v
   assert b'PHYSICS' in z.read('peaceful/mixin/DropMixin.class'),v
   assert b'peaceful/Benchmark' in z.read('peaceful/Peaceful.class'),v
   assert b'GLINT' in z.read('peaceful/Inventario.class') and b'INVPHOTO' in z.read('peaceful/Inventario.class'),v
   assert b'HANDGLOW' in z.read('peaceful/HandGlow.class')
   assert b'HandGlowFeature' in z.read('peaceful/Peaceful.class')
   for hook in ['GlowArmMixin','GlowItemMixin']:
    assert hook in json.loads(z.read('peaceful.mixins.json'))['client']
    assert b'peaceful/HandGlow' in z.read('peaceful/mixin/'+hook+'.class')
   resources=set(z.namelist())
   symbols={}
   for name in resources:
    if not name.startswith('peaceful/') or not name.endswith('.class') or name.startswith(('peaceful/Module','peaceful/ClickGui$')):continue
    for sym in set(re.findall(rb'(?<![A-Za-z_0-9])[A-Z][A-Z0-9_]{2,}(?![A-Za-z_0-9])',z.read(name))):
     symbols.setdefault(sym.decode(),set()).add(name[9:-6].split('$')[0])
   for line in lines:
    k,title,cat,n,s,hud=line.split('\t')
    icon='assets/peaceful/textures/gui/'+k.lower()+'.png'
    assert icon in resources,(v,k,icon)
    references=sorted(symbols.get(k,[]))
    assert references,(v,k)
    rows.append([v,k,title,cat,n,s,'Sim' if hud=='true' else 'Não','OK','OK',' | '.join(references)])
   if v=='1.19.2':
    assert 'assets/minecraft/font/default.json' not in resources
    assert b'peaceful$move' in z.read('peaceful/mixin/PopMixin.class')
   print(v,len(lines),'OK',flush=True)
with output.open('w',encoding='utf-8-sig',newline='') as f:
 w=csv.writer(f,delimiter=';');w.writerow(['Versão','ID','Módulo','Categoria','Opções','Controles deslizantes','HUD móvel','Ícone','Ativação e opções','Referências no bytecode']);w.writerows(rows)
print(len(rows),'OK')
