from pathlib import Path
import sys, json, re, tempfile, shutil

base=Path(sys.argv[1].strip('"')).resolve()
mod=base/'mod'
s=mod/'src/main'
enum=s/'java/peaceful/Module.java'
adapter=mod/'adaptar.py'
lang=s/'resources/assets/peaceful/idiomas.tsv'
gui=lang.parent/'textures/gui'
news=base/'NOVIDADES.md'
def read(f):return f.read_text(encoding='utf-8-sig')
if not all(f.is_file() for f in (enum,adapter,lang,news,s/'resources/peaceful.mixins.json',base/'package.json')):
 sys.exit('Escolha a pasta do projeto que contem mod, package.json e NOVIDADES.md. Nada foi alterado.')
if 'ELYTRADISABLE' in read(enum) or 'ElytraDisableMixin' in read(adapter):
 sys.exit('Modulo ja presente ou instalacao incompleta. Nenhuma alteracao.')
if not all(x in read(adapter) for x in ('root=', 'J=', 'mc=', 'json')) or 'active()' not in read(enum):
 sys.exit('Adaptador ou modulo diferente. Nada foi alterado.')
description='Oculta a elytra dos outros jogadores'
updates={}
def change(f,t):
 sep='\r\n' if b'\r\n' in f.read_bytes() else '\n'
 updates[f]=t.replace('\n',sep).encode('utf8')
s0=read(enum)
i=s0.index(';',s0.index('public enum Module {'))
if not s0[:i].rstrip().endswith(')'):sys.exit('Enum diferente. Nada foi alterado.')
change(enum,s0[:i]+',\n    ELYTRADISABLE("Elytra Disable", "Visual", "'+description+'", false, 0, 0)'+s0[i:])
change(lang,read(lang).rstrip('\n')+'\nElytra Disable\tElytra Disable\tElytra Disable\n'+description+'\tHides other players’ elytras\tOculta las élitras de los demás jugadores\n')
for ext in ('.png','.png.mcmeta'):
 icon=gui/('elytradisable'+ext)
 if icon.exists():sys.exit('Icone ja existente. Nada foi alterado.')
 updates[icon]=(gui/('visual'+ext)).read_bytes()
change(adapter,read(adapter).rstrip()+'''

# Elytra Disable: gerar o mixin depois das demais conversões de versão.
def _add_elytra_disable():
    version=tuple(map(int,mc.split('.')))
    states=version >= (1,21,2)
    sink=('net.minecraft.client.render.command.OrderedRenderCommandQueue'
          if version >= (1,21,9) else 'net.minecraft.client.render.VertexConsumerProvider')
    entity=('net.minecraft.client.render.entity.state.BipedEntityRenderState'
            if states else 'net.minecraft.entity.LivingEntity')
    player=('net.minecraft.client.render.entity.state.PlayerEntityRenderState'
            if states else 'net.minecraft.entity.player.PlayerEntity')
    angles=['a','b'] if states else ['a','b','c','d','e','f']
    args=', '.join('float '+x for x in angles)
    other='remote.id != local.getId()' if states else 'remote != local'
    desc=('render(Lnet/minecraft/client/util/math/MatrixStack;L'+sink.replace('.','/')+
          ';IL'+entity.replace('.','/')+';'+'F'*len(angles)+')V')
    java=f"""package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ElytraFeatureRenderer.class)
abstract class ElytraDisableMixin {{
    @Inject(method = "{desc}", at = @At("HEAD"), cancellable = true)
    private void peaceful$hideRemoteWings(MatrixStack matrices, {sink} output,
            int light, {entity} subject, {args}, CallbackInfo ci) {{
        if (!peaceful.Module.ELYTRADISABLE.active() || !(subject instanceof {player} remote)) return;
        var local = MinecraftClient.getInstance().player;
        if (local != null && {other}) ci.cancel();
    }}
}}
"""
    (J/'mixin/ElytraDisableMixin.java').write_text(java,encoding='utf-8')
    path=root/'src/main/resources/peaceful.mixins.json'
    cfg=json.loads(path.read_text(encoding='utf-8'))
    if 'ElytraDisableMixin' not in cfg['client']:
        cfg['client'].append('ElytraDisableMixin')
    path.write_text(json.dumps(cfg),encoding='utf-8')
_add_elytra_disable()
''')
compile(updates[adapter],str(adapter),'exec')
old=read(news)
change(news,'# Peaceful 13d.111\n\n- 🪽 **Elytra Disable** — Em Visual, esconda as elytras dos outros jogadores durante o PvP. Sua elytra e o voo continuam iguais.\n'+re.sub(r'^# [^\n]*\n','',old))
backup=Path(tempfile.mkdtemp(prefix='Peaceful-antes-111-'))
print('Backup:',backup)
for f in updates:
 if f.is_file():
  b=backup/f.relative_to(base);b.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(f,b)
for f,data in updates.items(): f.write_bytes(data)
print('Elytra Disable instalado. Revise os seis arquivos no GitHub Desktop.')
