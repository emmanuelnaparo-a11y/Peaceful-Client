"""1.21.9+: entrada do Click GUI, guarda-roupa e editor de HUD (Click, KeyInput, CharInput).
Parcial: skin, mão e efeitos no mundo ainda não foram portados."""
import re
C='net.minecraft.client.gui.Click'; M='net.minecraft.client.input.MouseInput'
K='net.minecraft.client.input.KeyInput'; H='net.minecraft.client.input.CharInput'
CLICK=f'new {C}({{0}}, {{1}}, new {M}({{2}}, 0))'
# método: (parâmetros novos, argumentos para o método antigo, objeto para o super)
METODOS={
 'mouseClicked':(f'{C} c, boolean dbl','c.x(), c.y(), c.button()',lambda a:CLICK.format(*a)+', false'),
 'mouseReleased':(f'{C} c','c.x(), c.y(), c.button()',lambda a:CLICK.format(*a)),
 'mouseDragged':(f'{C} c, double dx, double dy','c.x(), c.y(), c.button(), dx, dy',lambda a:CLICK.format(*a[:3])+f', {a[3]}, {a[4]}'),
 'keyPressed':(f'{K} i','i.key(), i.scancode(), i.modifiers()',lambda a:f'new {K}({", ".join(a)})'),
 'charTyped':(f'{H} i','i.asString().charAt(0), 0',None),
}
def aplicar(J, n):
    for p in J.glob('*.java'):
        s=antes=p.read_text(encoding='utf-8')
        for nome,(novos,passa,sup) in METODOS.items():
            alvo=re.compile(r'(?:@Override\s+)?public boolean '+nome+r'\(((?:double|int|char) [^)]*)\)')
            if not alvo.search(s): continue
            if sup: s=re.sub(r'super\.'+nome+r'\(([^()]*)\)',lambda m:f'super.{nome}({sup([x.strip() for x in m[1].split(",")])})',s)
            s=alvo.sub(lambda m:f'@Override\n    public boolean {nome}({novos}) {{ return antigo_{nome}({passa}); }}\n\n    private boolean antigo_{nome}({m[1]})',s,count=1)
        s=s.replace('hasControlDown()','(modifiers & 2) != 0').replace('ctx.drawBorder(','ctx.drawStrokedRectangle(')
        if p.name=='Peaceful.java':
            marca='private static KeyBinding key('
            if marca not in s or 'code, "Peaceful")' not in s: raise SystemExit('Adaptador desatualizado: teclas 1.21.9')
            s=s.replace('code, "Peaceful")','code, CATEGORIA)').replace(marca,
              'private static final KeyBinding.Category CATEGORIA = KeyBinding.Category.create(net.minecraft.util.Identifier.of("peaceful", "main"));\n\n    '+marca)
        if s!=antes: p.write_text(s,encoding='utf-8')
    jogo(J, n)

def troca(J, arq, a, b):
    p=J/arq; s=p.read_text(encoding='utf-8')
    if a not in s: raise SystemExit(f'Adaptador desatualizado: "{a}" não existe em {arq}')
    p.write_text(s.replace(a,b),encoding='utf-8')

def jogo(J, n):
    m='mixin/MouseMixin.java'
    troca(J,m,'long window, int button, int action, int mods, CallbackInfo ci','long window, net.minecraft.client.input.MouseInput input, int action, CallbackInfo ci')
    troca(J,m,'Game.click(button)','Game.click(input.button())')
    for arq,a in (('Waypoints.java','p.getPos()'),('Combat.java','mc.player.getPos()'),('Combat.java','victim.getPos()'),('World.java','e.getPos()')):
        troca(J,arq,a,a.replace('getPos','getEntityPos'))
    troca(J,'Game.java','target.getWorld()','target.getEntityWorld()')
    troca(J,'Online.java','mc.getSessionService()','mc.getApiServices().sessionService()')
    troca(J,'MenuFx.java','import net.minecraft.client.gui.screen.DownloadingTerrainScreen;\n','')
    troca(J,'MenuFx.java',' || s instanceof DownloadingTerrainScreen','')
    h='mixin/HeldItemMixin.java'   # a mão passou a desenhar por uma fila de comandos
    troca(J,h,'VertexConsumerProvider consumers,','net.minecraft.client.render.command.OrderedRenderCommandQueue queue,')
    i='mixin/ItemRendererMixin.java'   # o dono do item agora vem em HeldItemContext
    troca(J,i,'Lnet/minecraft/entity/LivingEntity;I)V','Lnet/minecraft/util/HeldItemContext;I)V')
    troca(J,i,'LivingEntity entity, int seed','net.minecraft.util.HeldItemContext owner, int seed')
    troca(J,i,'if (entity != null &&','var entity = owner == null ? null : owner.getEntity();\n        if (entity != null &&')
    troca(J,'MainMenu.java','() -> client.getSkinProvider().getSkinTextures(client.getGameProfile())',
          'client.getSkinProvider().supplySkinTextures(client.getGameProfile(), false)')
    troca(J,'mixin/MenuButtonMixin.java','b.drawMessage(ctx, MinecraftClient.getInstance().textRenderer, text);',
          'ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, b.getMessage(), x + w / 2, y + (h - 8) / 2, text);')
    if n==9: preparar9(J)  # a Fabric API da 1.21.9 não tem eventos de mundo
    mundo(J, n)

def mundo(J, n):
    base='net.fabricmc.fabric.api.client.rendering.v1.'
    for arq in ('Peaceful.java','World.java','Combat.java','Waypoints.java'):
        p=J/arq; s=p.read_text(encoding='utf-8')
        for c in ('WorldRenderEvents','WorldRenderContext'): s=s.replace(f'import {base}{c};',f'import {base}world.{c};' if n>=10 else '')
        s=re.sub(r'\b(context|ctx)\.matrixStack\(\)',r'\1.matrices()',s)
        s=re.sub(r'\b(context|ctx)\.camera\(\)',r'\1.gameRenderer().getCamera()',s)
        s=re.sub(r'\b(context|ctx)\.tickCounter\(\)','net.minecraft.client.MinecraftClient.getInstance().getRenderTickCounter()',s)
        if n>=11:
            s=re.sub(r'\b(camera|getCamera\(\))\.getPos\(\)',r'\1.getCameraPos()',s)
            for a,b in (('getDebugFilledBox','debugFilledBox'),('getDebugQuads','debugQuads')):
                s=s.replace(f'RenderLayer.{a}()',f'net.minecraft.client.render.RenderLayers.{b}()')
        p.write_text(s,encoding='utf-8')
    if n>=10:
        troca(J,'Peaceful.java','AFTER_TRANSLUCENT','END_MAIN')
        troca(J,'Peaceful.java','WorldRenderEvents.BLOCK_OUTLINE.','WorldRenderEvents.BEFORE_BLOCK_OUTLINE.')
    w='World.java'
    troca(J,w,'WorldRenderContext.BlockOutlineContext block','net.minecraft.client.render.state.OutlineRenderState block')
    troca(J,w,'var pos = block.blockPos();','var pos = block.pos();')
    troca(J,w,'var shape = block.blockState().getOutlineShape(context.world(), pos, ShapeContext.of(context.gameRenderer().getCamera().getFocusedEntity()));','var shape = block.shape();')
    # renderFilledBox saiu do jogo: desenha as 6 faces direto, em quads
    p=J/w; s=p.read_text(encoding='utf-8')
    s=s.replace('getDebugFilledBox','getDebugQuads').replace('debugFilledBox','debugQuads')
    s,k=re.subn(r'(?:net\.minecraft\.client\.render\.)?(?:WorldRenderer\.renderFilledBox|VertexRendering\.drawFilledBox)\(m, buffer, [^;]*\);',
        """float x0 = (float) b.minX, y0 = (float) b.minY, z0 = (float) b.minZ, x1 = (float) b.maxX, y1 = (float) b.maxY, z1 = (float) b.maxZ;
        float[][] v = {
            {x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z1}, {x0,y1,z0, x0,y1,z1, x1,y1,z1, x1,y1,z0},
            {x0,y0,z0, x0,y1,z0, x1,y1,z0, x1,y0,z0}, {x0,y0,z1, x1,y0,z1, x1,y1,z1, x0,y1,z1},
            {x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y1,z0}, {x1,y0,z0, x1,y1,z0, x1,y1,z1, x1,y0,z1}};
        for (float[] f : v) for (int i = 0; i < 12; i += 3)
            buffer.vertex(m.peek(), f[i], f[i + 1], f[i + 2]).color(c, c, c, alpha);""",s)
    if k!=1: raise SystemExit('Adaptador desatualizado: caixa preenchida')
    p.write_text(s,encoding='utf-8')

def preparar9(J):
    """1.21.9: contexto próprio e mixin no WorldRenderer no lugar dos eventos da Fabric."""
    import json, pathlib, shutil
    aqui=pathlib.Path(__file__).parent/'novo9x'
    shutil.copy(aqui/'WorldRenderContext.java', J/'WorldRenderContext.java')
    shutil.copy(aqui/'Mundo9.java', J/'Mundo9.java')
    shutil.copy(aqui/'Mundo9Mixin.java', J/'mixin/Mundo9Mixin.java')
    p=J.parents[1]/'resources/peaceful.mixins.json'; d=json.loads(p.read_text(encoding='utf-8'))
    d['client'].append('Mundo9Mixin'); p.write_text(json.dumps(d),encoding='utf-8')
    p=J/'Peaceful.java'; s=p.read_text(encoding='utf-8')
    s,k=re.subn(r'[ \t]*WorldRenderEvents\.\w+\.register\([^\n]*\n','',s)
    if k!=4: raise SystemExit('Adaptador desatualizado: eventos de mundo 1.21.9')
    p.write_text(s.replace('import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;\n',''),encoding='utf-8')
