#!/usr/bin/env python3
"""Ajusta o código (escrito para 1.21.1) para outra versão. Uso: python3 adaptar.py VERSAO [PASTA_DO_MOD]
ALTERA os arquivos no lugar: use no GitHub Actions ou numa cópia."""
import sys,pathlib,json,re
mc=sys.argv[1]; args=[a for a in sys.argv[2:] if a!='--tentar']; root=pathlib.Path(args[0] if args else pathlib.Path(__file__).parent)
GRUPOS={'1.20':['1.20','1.20.1'],'1.20.2':['1.20.2','1.20.3','1.20.4'],'1.21':['1.21','1.21.1'],'1.20.5':['1.20.5','1.20.6'],'1.21.2':['1.21.2','1.21.3','1.21.4','1.21.5']+['1.21.6','1.21.7','1.21.8']}
grupo=next((g for g,v in GRUPOS.items() if mc in v),None)
if not grupo:
    if mc not in ('1.19.2','1.19.3','1.19.4','1.21.9','1.21.10','1.21.11'): sys.exit(f'Versão {mc} ainda não tem adaptador')
    # estas partem do grupo mais próximo e levam ajustes próprios
    grupo='1.20' if mc.startswith('1.19') else '1.21.2' if mc in ('1.21.9','1.21.10','1.21.11') else '1.21'
J=root/'src/main/java/peaceful'
def troca(arq,a,b):
    p=J/arq; s=p.read_text(encoding='utf-8')
    if a not in s: sys.exit(f'Adaptador desatualizado: "{a}" não existe em {arq}')
    p.write_text(s.replace(a,b),encoding='utf-8')
antigo=grupo in ('1.20','1.20.2','1.20.5')  # antes do RenderTickCounter e do novo BufferBuilder
if antigo:
    m='mixin/InGameHudMixin.java'; D='Lnet/minecraft/client/gui/DrawContext;'; T='Lnet/minecraft/client/render/RenderTickCounter;'
    troca(m,'import net.minecraft.client.render.RenderTickCounter;\n','')
    if grupo=='1.20.5':
        troca(m,T,'F'); troca(m,'RenderTickCounter tick','float tick')
    else:  # conferido no Yarn 1.20.2: sem tempo do quadro; o placar recebe o objetivo
        troca(m,f'renderScoreboardSidebar({D}{T})V',f'renderScoreboardSidebar({D}Lnet/minecraft/scoreboard/ScoreboardObjective;)V')
        troca(m,'peaceful$noscore(DrawContext ctx, RenderTickCounter tick,','peaceful$noscore(DrawContext ctx, net.minecraft.scoreboard.ScoreboardObjective objective,')
        for metodo in ('renderStatusEffectOverlay','renderCrosshair'): troca(m,f'{metodo}({D}{T})V',f'{metodo}({D})V')
        troca(m,'DrawContext ctx, RenderTickCounter tick,','DrawContext ctx,')
    g='mixin/GameRendererMixin.java'
    extra=', net.minecraft.client.util.math.MatrixStack matrices' if grupo in ('1.20','1.20.2') else ''
    troca(g,'net.minecraft.client.render.RenderTickCounter tick,',f'float delta, long limit{extra},')
    troca(g,'tick.getTickDelta(false)','delta')
    troca('World.java','context.tickCounter().getTickDelta(false)','context.tickDelta()')
    troca('Combat.java','ctx.tickCounter().getTickDelta(false)','ctx.tickDelta()')
if grupo in ('1.20','1.20.2'):
    # não existe desfoque de tela: escurece o fundo do Click GUI
    # sem applyBlur: desfoque próprio; saturação escreve o uniform passe a passe
    for nome,destino in (('Desfoque.java',J),('PostAccessor.java',J/'mixin')):
        (destino/nome).write_text((root/'antigo'/nome).read_text(encoding='utf-8'),encoding='utf-8')
    j=root/'src/main/resources/peaceful.mixins.json'; d=json.loads(j.read_text(encoding='utf-8'))
    d['client'].append('PostAccessor'); j.write_text(json.dumps(d),encoding='utf-8')
    troca('ClickGui.java','applyBlur(delta);','Desfoque.aplicar(delta);')
    troca('World.java','saturation.setUniforms("Saturation", SATURATION.number("n") / 100f);',
        'for (var p : ((peaceful.mixin.PostAccessor) saturation).peaceful$passes())\n                p.getProgram().getUniformByNameOrDummy("Saturation").set(SATURATION.number("n") / 100f);')
    # o jogo ainda não tem desfoque de menu: o módulo "Sem desfoque" não faz nada
    troca('Visual.java','if (NOBLUR.active()) want.put(o.getMenuBackgroundBlurriness(), 0);','')
    troca('Visual.java','changed |= apply("blur", o.getMenuBackgroundBlurriness(), want);','')
    res=root/'src/main/resources'
    for nome,a,b in (('peaceful.mixins.json','JAVA_21','JAVA_17'),('fabric.mod.json','>=21','>=17')):
        p=res/nome; t=p.read_text(encoding='utf-8')
        if a not in t: sys.exit(f'Adaptador desatualizado: {a} em {nome}')
        p.write_text(t.replace(a,b),encoding='utf-8')
    b=root/'build.gradle'
    b.write_text(b.read_text(encoding='utf-8')+"\ntasks.withType(JavaCompile).configureEach { options.release = 17 }\n",encoding='utf-8')
if grupo=='1.20' or mc=='1.20.2':  # renderWidget só passa a existir na 1.20.3
    for a in ('MainMenu.java','mixin/MenuButtonMixin.java','mixin/MenuSliderMixin.java'): troca(a,'renderWidget','renderButton')
    if mc=='1.20.2': troca('mixin/MenuTextFieldMixin.java','renderWidget','renderButton')
    for a,b in (('multiplayer.ConnectScreen','ConnectScreen'),('world.LevelLoadingScreen','LevelLoadingScreen')):
        troca('MenuFx.java','gui.screen.'+a,'gui.screen.'+b)
if grupo=='1.20':
    import re
    troca('mixin/InGameHudMixin.java','mc.getDebugHud().shouldShowDebugHud()','mc.options.debugEnabled')
    if mc=='1.20': troca('World.java','WorldRenderer.renderFilledBox(','WorldRenderer.method_3258(')  # sem nome no Yarn 1.20
    troca('mixin/MenuBgMixin.java','DrawContext ctx, int mx, int my, float delta, CallbackInfo ci','DrawContext ctx, CallbackInfo ci')
    troca('MainMenu.java','renderBackground(ctx, mx, my, delta);','renderBackground(ctx);')
    troca('HudEditor.java','public void renderBackground(DrawContext ctx, int mx, int my, float delta) {',
        'public void render(DrawContext ctx, int mx, int my, float delta) {\n        renderBackground(ctx);\n        super.render(ctx, mx, my, delta);\n    }\n\n    @Override\n    public void renderBackground(DrawContext ctx) {')
    for a in ('ClickGui.java','HudEditor.java','Wardrobe.java'): troca(a,'double horizontal, double vertical','double vertical')
    troca('Online.java','session.getUuidOrNull()','session.getProfile()')
    # não há boneco pronto nem os sprites de lista/campo de texto nestas versões
    troca('MainMenu.java','import net.minecraft.client.gui.widget.PlayerSkinWidget;\n','')
    p=J/'MainMenu.java'; t,n=re.subn(r'\n[ \t]*if \(width >= 540\)[^\n]*\n[^\n]*new PlayerSkinWidget[^\n]*\n[^\n]*setPosition\([^\n]*','\n        bonecoX = c + 184;\n        bonecoY = y;',p.read_text(encoding='utf-8'))
    if n!=1: sys.exit('Adaptador desatualizado: boneco no MainMenu')
    p.write_text(t,encoding='utf-8')
    (J/'Boneco.java').write_text((root/'antigo/Boneco.java').read_text(encoding='utf-8'),encoding='utf-8')
    linha='for (var child : children()) if (child instanceof ClickableWidget w) w.render(ctx, mx, my, delta);'
    troca('MainMenu.java',linha,linha+'\n        if (width >= 540) Boneco.desenhar(ctx.getMatrices(), bonecoX, bonecoY);')
    troca('MainMenu.java','private float enter(int delayMs)','''private int bonecoX, bonecoY;

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (width >= 540 && mx >= bonecoX && mx < bonecoX + 85 && my >= bonecoY && my < bonecoY + 140) Boneco.giro += (float) dx * .03f;
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    private float enter(int delayMs)''')
    j=root/'src/main/resources/peaceful.mixins.json'; d=json.loads(j.read_text(encoding='utf-8'))
    for nome in ('MenuListMixin','MenuTextFieldMixin') if mc.startswith('1.19') else ():
        d['client'].remove(nome); (J/f'mixin/{nome}.java').unlink()
    j.write_text(json.dumps(d),encoding='utf-8')
if grupo=='1.21.2':
    import re,shutil
    shutil.copytree(root/'novo/assets',root/'src/main/resources/assets',dirs_exist_ok=True)
    for p in J.rglob('*.java'):
        s=p.read_text(encoding='utf-8')
        n=s.replace('ctx.drawTexture(','peaceful.Desenho.tex(ctx, ').replace('ctx.setShaderColor(','peaceful.Desenho.cor(')
        if n!=s: p.write_text(n,encoding='utf-8')
    shutil.copy(root/'novo/Desenho.java',J/'Desenho.java')
    troca('Hud.java','ctx.drawSprite(cx + 4, cy, 0, 16, 16, r.sprite)','ctx.drawSpriteStretched(net.minecraft.client.render.RenderLayer::getGuiTextured, r.sprite, cx + 4, cy, 16, 16)')
    troca('Combat.java','ctx.getVertexConsumers()','net.minecraft.client.MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers()')
    troca('ClickGui.java','applyBlur(delta);','applyBlur();')
    troca('Visual.java','net.minecraft.client.option.ParticlesMode','net.minecraft.particle.ParticlesMode')
    troca('World.java','WorldRenderer.renderFilledBox(','net.minecraft.client.render.VertexRendering.drawFilledBox(')
    troca('World.java','if (saturation != null) { saturation.close(); saturation = null; }','')
    p=J/'World.java'
    t,n=re.subn(r'if \(saturation == null\) \{.*?saturation\.render\(delta\);',lambda m:'''var fx = mc.getShaderLoader().loadPostEffect(Identifier.ofVanilla("peaceful_sat"),
                    net.minecraft.client.render.DefaultFramebufferSet.MAIN_ONLY);
            if (fx == null) return;
            fx.setUniforms("Saturation", SATURATION.number("n") / 100f);
            fx.render(mc.getFramebuffer(), net.minecraft.client.util.ObjectAllocator.TRIVIAL);''',p.read_text(encoding='utf-8'),flags=re.S)
    if n!=1: sys.exit('Adaptador desatualizado: saturação')
    p.write_text(t,encoding='utf-8')
    g='mixin/GameRendererMixin.java'
    troca(g,'CallbackInfoReturnable<Double>','CallbackInfoReturnable<Float>')
    troca(g,'cir.getReturnValue() * Game.zoomFactor()','(float) (cir.getReturnValue() * Game.zoomFactor())')
    troca(g,'peaceful$stretch(double fov','peaceful$stretch(float fov')
    for m in ('mixin/MenuListMixin.java','mixin/MenuTextFieldMixin.java'):
        troca(m,'DrawContext;drawGuiTexture(Lnet','DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet')
        troca(m,'DrawContext ctx, Identifier texture,','DrawContext ctx, java.util.function.Function<Identifier, net.minecraft.client.render.RenderLayer> layer, Identifier texture,')
        troca(m,'ctx.drawGuiTexture(texture,','ctx.drawGuiTexture(layer, texture,')
    N='Lnet/minecraft/'
    troca('mixin/ItemRendererMixin.java','method = "getModel"',f'method = "getModel({N}item/ItemStack;{N}world/World;{N}entity/LivingEntity;I){N}client/render/model/BakedModel;"')
    b=root/'build.gradle'
    b.write_text(b.read_text(encoding='utf-8').replace("'1.7.4'","'1.8.13'").replace('fabric-loader:0.16.5','fabric-loader:0.16.9'),encoding='utf-8')
n2=int((mc.split('.')+['0'])[2]) if mc.startswith('1.21') else 0
if n2>=4:  # modelos de item mudaram: items/*.json + componente item_model
    troca('MainMenu.java','client.getEntityModelLoader()','client.getLoadedEntityModels()')
    troca('Peaceful.java','net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin.register(context ->','')
    troca('Peaceful.java','Guarda.models().forEach(n -> context.addModels(Guarda.id(n))));','')
    troca('Guarda.java','import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;\n','')
    troca('Guarda.java','import net.minecraft.client.render.model.BakedModel;\n','')
    troca('Guarda.java','public static BakedModel model(ItemStack stack)','public static ItemStack skin(ItemStack stack)')
    troca('Guarda.java','if (tool < 0 || equipped[tool] == null) return null;','if (tool < 0 || equipped[tool] == null) return stack;')
    troca('Guarda.java','var manager = MinecraftClient.getInstance().getBakedModelManager();','var copia = stack.copy();')
    troca('Guarda.java','return ((FabricBakedModelManager) manager).getModel(id(name));',
        'copia.set(net.minecraft.component.DataComponentTypes.ITEM_MODEL, Identifier.of("fallen", "w/" + name));\n        return copia;')
    (J/'mixin/ItemRendererMixin.java').write_text((root/'novo4/ItemRendererMixin.java').read_text(encoding='utf-8'),encoding='utf-8')
    troca('mixin/OverlayMixin.java','MinecraftClient mc, MatrixStack matrices, CallbackInfo ci','MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider consumers, CallbackInfo ci')
    fallen=root/'src/main/resources/assets/fallen'
    # Inclui todas as fases de arco e besta, inclusive dos pacotes opcionais.
    (fallen/'items/w').mkdir(parents=True,exist_ok=True)
    for modelo in (fallen/'models/item/w').glob('*.json'):
        w=modelo.stem
        (fallen/f'items/w/{w}.json').write_text(json.dumps({"model":{"type":"minecraft:model","model":f"fallen:item/w/{w}"}}),encoding='utf-8')
if grupo=='1.21.2':  # o inventário usa ARGB direto
    troca('Inventario.java','int c = i.getColor(x, y); return c & 0xFF00FF00 | (c >> 16 & 255) | (c & 255) << 16;','return i.getColorArgb(x, y);')
    troca('Inventario.java','i.setColor(x, y, c & 0xFF00FF00 | (c >> 16 & 255) | (c & 255) << 16);','i.setColorArgb(x, y, c);')
if grupo=='1.21.2':  # NativeImage.setColor (ABGR) deixou de ser público: usa ARGB, trocando R e B
    troca('World.java','image.setColor(x, y, want);','image.setColorArgb(x, y, want & 0xFF00FF00 | (want >> 16 & 255) | (want & 255) << 16);')
if n2>=5:
    import shutil
    troca('World.java','context.tickCounter().getTickDelta(false)','context.tickCounter().getTickProgress(false)')
    troca('Combat.java','ctx.tickCounter().getTickDelta(false)','ctx.tickCounter().getTickProgress(false)')
    troca('mixin/GameRendererMixin.java','tick.getTickDelta(false)','tick.getTickProgress(false)')
    # não existe mais Framebuffer.beginWrite
    troca('ClickGui.java','client.getFramebuffer().beginWrite(false);','')
    troca('World.java','mc.getFramebuffer().beginWrite(false);','')
    # a mistura de cores agora vem do pipeline: RenderSystem.enableBlend não existe
    for p in J.rglob('*.java'):
        s=p.read_text(encoding='utf-8')
        n=re.sub(r'(com\.mojang\.blaze3d\.systems\.)?RenderSystem\.(enable|disable)Blend\(\);','',s).replace('import com.mojang.blaze3d.systems.RenderSystem;\n','')
        if n!=s: p.write_text(n,encoding='utf-8')
    m='mixin/ItemRendererMixin.java'
    troca(m,'import net.minecraft.item.ModelTransformationMode;','import net.minecraft.item.ItemDisplayContext;')
    troca(m,'Lnet/minecraft/item/ModelTransformationMode;','Lnet/minecraft/item/ItemDisplayContext;')
    troca(m,'ModelTransformationMode mode,','ItemDisplayContext mode,')
    # SwordItem e PickaxeItem sumiram: reconhece a ferramenta pela tag
    p=J/'Guarda.java'
    t,n=re.subn(r'int tool = item instanceof SwordItem.*?: -1;',
        lambda m:'''int tool = stack.isIn(net.minecraft.registry.tag.ItemTags.SWORDS) ? 0 : stack.isIn(net.minecraft.registry.tag.ItemTags.PICKAXES) ? 1
                : stack.isIn(net.minecraft.registry.tag.ItemTags.AXES) ? 2 : stack.isIn(net.minecraft.registry.tag.ItemTags.SHOVELS) ? 3
                : stack.isIn(net.minecraft.registry.tag.ItemTags.HOES) ? 4 : stack.getItem() instanceof net.minecraft.item.BowItem ? 5 : stack.getItem() instanceof net.minecraft.item.CrossbowItem ? 6 : -1;''',
        p.read_text(encoding='utf-8'),flags=re.S)
    if n!=1: sys.exit('Adaptador desatualizado: ferramentas no Guarda')
    p.write_text(t.replace('Item item = stack.getItem();\n        ',''),encoding='utf-8')
    # saturação: o valor do shader é escrito em cada passe, na hora de desenhar
    troca('World.java','fx.setUniforms("Saturation", SATURATION.number("n") / 100f);\n','float sat = SATURATION.number("n") / 100f;\n')
    troca('World.java','net.minecraft.client.util.ObjectAllocator.TRIVIAL);','net.minecraft.client.util.ObjectAllocator.TRIVIAL,\n                    pass -> pass.setUniform("Saturation", sat));')
    res=root/'src/main/resources/assets'
    (res/'minecraft/shaders/post/peaceful_sat.json').unlink(missing_ok=True)
    shutil.copytree(root/'novo5/assets',res,dirs_exist_ok=True)
    b=root/'build.gradle'
    b.write_text(b.read_text(encoding='utf-8').replace("'1.8.13'","'1.10.5'"),encoding='utf-8')
if n2>=6:  # 1.21.6: interface em 2D, RenderPipeline e shaders com blocos de uniforme
    import shutil
    shutil.copy(root/'novo6/Desenho.java',J/'Desenho.java'); shutil.copy(root/'novo6/QuadFill.java',J/'QuadFill.java')
    for p in J.rglob('*.java'):
        s=p.read_text(encoding='utf-8')
        n=s.replace('getMatrices().push()','getMatrices().pushMatrix()').replace('getMatrices().pop()','getMatrices().popMatrix()')
        n=re.sub(r'(getMatrices\(\)\.(?:translate|scale)\(.*?), (?:0|1|500)\);',r'\1);',n)
        if n!=s: p.write_text(n,encoding='utf-8')
    # o jogo já desfoca o fundo, e só permite uma vez por quadro
    troca('ClickGui.java','applyBlur();','')
    troca('MainMenu.java','renderBackground(ctx, mx, my, delta);','')
    # a partir daqui o recorte já acompanha a escala da tela: não multiplica por k de novo
    for arq in ('ClickGui.java','Wardrobe.java'):
        p=J/arq
        linhas=[l.replace(' * k)',')') if 'ctx.enableScissor(' in l else l for l in p.read_text(encoding='utf-8').split('\n')]
        p.write_text('\n'.join(linhas),encoding='utf-8')
    GP='net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED'
    troca('Hud.java','import net.minecraft.client.texture.Sprite;\n','')
    troca('Hud.java','ItemStack item, Sprite sprite,','ItemStack item, net.minecraft.util.Identifier sprite,')
    troca('Hud.java','mc.getStatusEffectSpriteManager().getSprite(e.getEffectType())','net.minecraft.client.gui.hud.InGameHud.getEffectTexture(e.getEffectType())')
    troca('Hud.java','ctx.drawSpriteStretched(net.minecraft.client.render.RenderLayer::getGuiTextured, r.sprite,',f'ctx.drawGuiTexture({GP}, r.sprite,')
    for m in ('mixin/MenuListMixin.java','mixin/MenuTextFieldMixin.java'):
        troca(m,'drawGuiTexture(Ljava/util/function/Function;Lnet','drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet')
        troca(m,'java.util.function.Function<Identifier, net.minecraft.client.render.RenderLayer> layer,','com.mojang.blaze3d.pipeline.RenderPipeline layer,')
    # prévia do Kill Effect: sem RenderLayer de interface
    c='Combat.java'
    troca(c,'ctx.getMatrices().pushMatrix();\n','')
    troca(c,'ctx.getMatrices().translate(cx, ground);\n','')
    troca(c,'ctx.getMatrices().scale(22, 22);\n','')
    troca(c,'net.minecraft.client.MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers().getBuffer(RenderLayer.getGui())','new QuadFill(ctx)')
    troca(c,'ctx.getMatrices().peek().getPositionMatrix()','new org.joml.Matrix4f().translate(cx, ground, 0).scale(22, 22, 1)')
    troca(c,'ctx.draw();\n','')
    troca(c,'ctx.getMatrices().popMatrix();\n','')
    # saturação: um post_effect por valor
    p=J/'World.java'
    t,k=re.subn(r'float sat = SATURATION\.number\("n"\) / 100f;\s*','',p.read_text(encoding='utf-8'))
    t,k2=re.subn(r'Identifier\.ofVanilla\("peaceful_sat"\)','Identifier.ofVanilla("peaceful_sat_" + Math.round(SATURATION.number("n")))',t)
    t,k3=re.subn(r',\s*pass -> pass\.setUniform\("Saturation", sat\)','',t)
    if (k,k2,k3)!=(1,1,1): sys.exit('Adaptador desatualizado: saturação 1.21.6')
    p.write_text(t,encoding='utf-8')
    res=root/'src/main/resources/assets'
    (res/'minecraft/post_effect/peaceful_sat.json').unlink(missing_ok=True)
    shutil.copytree(root/'novo6/assets',res,dirs_exist_ok=True)
if n2>=9:  # 1.21.9+
    sys.path.insert(0,str(pathlib.Path(__file__).parent)); import novo9; novo9.aplicar(J, n2)
if antigo:
    # vértices precisam de next()
    troca('Fx.java','(float)min(1,a));','(float)min(1,a)).next();')
    # Identifier sem fábricas
    for p in J.rglob('*.java'):
        s=p.read_text(encoding='utf-8')
        n=s.replace('net.minecraft.util.Identifier.of(','new net.minecraft.util.Identifier(')
        n=n.replace('Identifier.ofVanilla(','new Identifier(')
        n=re.sub(r'(?<![\w.])Identifier\.of\(', 'new Identifier(', n)
        if n!=s: p.write_text(n,encoding='utf-8')
    resto=[p.name for p in J.rglob('*.java') if 'Identifier.of' in p.read_text(encoding='utf-8')]
    if resto: sys.exit(f'Sobrou Identifier.of em {resto}')
if mc in ('1.20','1.20.1','1.20.2','1.20.3','1.20.4'):  # listas sem o fundo de terra
    import re
    m='mixin/MenuListMixin.java'; antes=mc in ('1.20','1.20.1','1.20.2'); duas=mc in ('1.20','1.20.1')
    metodo='render' if antes else 'renderWidget'
    if antes:  # a lista ainda não é um ClickableWidget
        troca(m,'var list = (EntryListWidget<?>) (Object) this;','')
        troca(m,'list.getX() + (list.getWidth() - w) / 2','left + (width - w) / 2')
        troca(m,'method = "renderWidget"','method = "render"')
    campos='@org.spongepowered.asm.mixin.Shadow private boolean renderBackground'+(', renderHorizontalShadows' if duas else '')+';\n    '
    if antes: campos+='@org.spongepowered.asm.mixin.Shadow protected int left, width;\n    '
    troca(m,'@Unique private',campos+'''@Inject(method = "'''+metodo+'''", at = @At("HEAD"), require = 0)
    private void peaceful$noDirt(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        if (!Module.MENUS.active()) return;
        renderBackground = false;'''+('\n        renderHorizontalShadows = false;' if duas else '')+'''
    }

    @Unique private''')
if mc in ('1.20','1.20.1'):  # sem sprites: a barra e a caixa de texto são desenhadas com fill
    F='target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"), require = 0)'
    for m,corpo in (('mixin/MenuListMixin.java','''    @Redirect(method = "render", at = @At(value = "INVOKE",
            '''+F+'''
    private void peaceful$scroll(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        if (!Module.MENUS.active()) ctx.fill(x1, y1, x2, y2, color);
        else if (color == 0xFF000000) Ui.round(ctx, x1 + 1, y1, 3, y2 - y1, 1, 0x30FFFFFF);
        else if (color == 0xFFC0C0C0) Ui.round(ctx, x1 + 1, y1, 3, y2 - y1 + 1, 1, 0xFFF4F4F4);
    }
}
'''),('mixin/MenuTextFieldMixin.java','''    @Redirect(method = "renderButton", at = @At(value = "INVOKE",
            '''+F+'''
    private void peaceful$box(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        if (!Module.MENUS.active()) ctx.fill(x1, y1, x2, y2, color);
        else if (color != 0xFF000000) Ui.round(ctx, x1, y1, x2 - x1, y2 - y1, 6, color == -1 ? 0xFFF4F4F4 : 0x50FFFFFF);
        else Ui.round(ctx, x1, y1, x2 - x1, y2 - y1, 5, 0xE6101114);
    }
}
''')):
        p=J/m; t,n=re.subn(r'    @Redirect\(.*\}\s*$',lambda _:corpo,p.read_text(encoding='utf-8'),flags=re.S)
        if n!=1: sys.exit('Adaptador desatualizado: '+m)
        p.write_text(t,encoding='utf-8')
if mc=='1.20':  # só a 1.20 (a 1.20.1 já tem a API nova)
    sys.path.insert(0,str(pathlib.Path(__file__).parent)); import novo19; novo19.modelos_antigos(J)
    # na 1.20 o renderButton dos botões ainda é público
    for _p in J.rglob('*.java'):
        _t=_p.read_text(encoding='utf-8')
        if 'protected void renderButton(' in _t: _p.write_text(_t.replace('protected void renderButton(','public void renderButton('),encoding='utf-8')
if mc.startswith('1.19'):  # 1.19.x
    sys.path.insert(0,str(pathlib.Path(__file__).parent)); import novo19; novo19.aplicar(J,root,mc)
    j=root/'src/main/resources/peaceful.mixins.json'; d=json.loads(j.read_text(encoding='utf-8'))
    for nome in ('MenuListMixin','MenuTextFieldMixin'):  # versões próprias, com MatrixStack
        (J/f'mixin/{nome}.java').write_text((root/f'novo19/{nome}.java').read_text(encoding='utf-8'),encoding='utf-8')
        d['client'].append(nome)
    j.write_text(json.dumps(d),encoding='utf-8')
if n2>=9:  # Loom e loader mais novos (o Gradle certo vem do workflow)
    b=root/'build.gradle'; t=b.read_text(encoding='utf-8')
    loom,loader=('1.14-SNAPSHOT','0.18.1') if n2>=11 else ('1.11-SNAPSHOT','0.17.2')
    b.write_text(t.replace("'1.10.5'",f"'{loom}'").replace('fabric-loader:0.16.9',f'fabric-loader:{loader}'),encoding='utf-8')
if n2>=11:  # nomes que mudaram na 1.21.11
    troca('Combat.java','PositionedSoundInstance.master(','PositionedSoundInstance.ui(')
    troca('Visual.java','import net.minecraft.client.option.GraphicsMode;\n','')
    troca('Visual.java','(o.getGraphicsMode().getValue() == GraphicsMode.FABULOUS || "FABULOUS".equals(BEFORE.getProperty("graphics")))) want.put(o.getGraphicsMode(), GraphicsMode.FANCY);',
          '(o.getImprovedTransparency().getValue() || "true".equals(BEFORE.getProperty("graphics")))) want.put(o.getImprovedTransparency(), false);')
    troca('Visual.java','apply("graphics", o.getGraphicsMode(), want)','apply("graphics", o.getImprovedTransparency(), want)')
# cabeça no Target HUD: o acesso à skin muda entre as versões
if mc in ('1.19.2','1.19.3','1.19.4','1.20','1.20.1'):
    troca('Hud.java','player.getSkinTextures().texture()','player.getSkinTexture()')
if mc in ('1.21.9','1.21.10','1.21.11'):
    troca('Hud.java','player.getSkinTextures().texture()','player.getSkin().body().texturePath()')
# item do servidor: antes da 1.20.5 é NBT; da 1.21.2 em diante também existe o item_model
_m=tuple(int(x) for x in mc.split('.'))
if _m<(1,20,5): troca('Guarda.java','return stack.contains(net.minecraft.component.DataComponentTypes.CUSTOM_MODEL_DATA);','return stack.getNbt() != null && stack.getNbt().contains("CustomModelData");')
elif _m>=(1,21,2): troca('Guarda.java','return stack.contains(net.minecraft.component.DataComponentTypes.CUSTOM_MODEL_DATA);',
    'return stack.contains(net.minecraft.component.DataComponentTypes.CUSTOM_MODEL_DATA)\n                || !java.util.Objects.equals(stack.get(net.minecraft.component.DataComponentTypes.ITEM_MODEL),\n                        stack.getItem().getComponents().get(net.minecraft.component.DataComponentTypes.ITEM_MODEL));')
if _m>=(1,21,4): troca('Guarda.java','if (!sword && doServidor(stack)) return null;','if (!sword && doServidor(stack)) return stack;')
# tela de servidores: ConnectScreen.connect e o pacote dela mudam com a versão
_v=tuple(int(x) for x in mc.split('.')); _p=J/'Servers.java'; _s=_p.read_text(encoding='utf-8')
if _v<(1,20,2): _s=_s.replace('ServerInfo.ServerType.OTHER','false')
if _v<(1,20,2): troca('FriendsScreen.java','double horizontal, double vertical','double vertical')
if _v<(1,20,5): _s=_s.replace('info, false, null);','info);' if _v<(1,20) else 'info, false);')
if _v<(1,20,2): _s=_s.replace('double horizontal, double vertical','double vertical')
if _v<(1,20,3): _s=_s.replace('gui.screen.multiplayer.ConnectScreen;','gui.screen.ConnectScreen;')
_p.write_text(_s,encoding='utf-8')
_n=tuple(int(x) for x in mc.split('.'))
if _n>=(1,21,5): troca('Inventario.java','new NativeImageBackedTexture(','new NativeImageBackedTexture(() -> "peaceful-inventario", ')
if _n>=(1,21,5): troca('Servers.java','new NativeImageBackedTexture(','new NativeImageBackedTexture(() -> "peaceful-servidor", ')
if _n>=(1,21,9):  # withFont passou a receber StyleSpriteSource
    for _p in J.rglob('*.java'):
        _s=_p.read_text(encoding='utf-8')
        _t=re.sub(r'\.withFont\(((?:[^()]|\((?:[^()]|\([^()]*\))*\))*)\)',r'.withFont(new net.minecraft.text.StyleSpriteSource.Font(\1))',_s)
        if _t!=_s: _p.write_text(_t,encoding='utf-8')
# cantos do chat, placar e dicas
_n=tuple(int(x) for x in mc.split('.'))
if _n<(1,20):
    for _f in ('BlocoFillMixin.java','TooltipMixin.java'):
        _s=(pathlib.Path(__file__).parent/'novo19'/_f).read_text(encoding='utf-8')
        if _n==(1,19,2): _s=_s.replace('org.joml.Matrix4f','net.minecraft.util.math.Matrix4f').replace('Lorg/joml/Matrix4f;','Lnet/minecraft/util/math/Matrix4f;')
        (J/'mixin'/_f).write_text(_s,encoding='utf-8')
elif _n>=(1,21,2):  # a dica vira textura (assets/.../sprites/tooltip)
    (J/'mixin/TooltipMixin.java').unlink()
    _j=root/'src/main/resources/peaceful.mixins.json'
    _j.write_text(re.sub(r',\s*"TooltipMixin"','',_j.read_text(encoding='utf-8')),encoding='utf-8')
# menus são só aparência: se um alvo não casar, fica o visual original em vez de o jogo fechar
for _p in (J/'mixin').glob('Menu*Mixin.java'):
    _s=_p.read_text(encoding='utf-8')
    _t=re.sub(r'@Inject\((?![^\n]*require)([^\n]*)\)[ \t]*(\r?)$',r'@Inject(\1, require = 0)\2',_s,flags=re.M)
    if _t!=_s: _p.write_text(_t,encoding='utf-8')
# 1.21.11: o jogo já aceita qualquer ângulo e o método antigo sumiu (o mixin fecharia o jogo)
if tuple(int(x) for x in mc.split('.'))>=(1,21,11):
    (J/'mixin/ModelElementMixin.java').unlink()
    _j=root/'src/main/resources/peaceful.mixins.json'
    _j.write_text(re.sub(r'\s*"ModelElementMixin",?','',_j.read_text(encoding='utf-8')),encoding='utf-8')
if tuple(int(x) for x in mc.split('.'))>=(1,21,2):  # o jogo já junta os desenhos sozinho
    troca('EditorScreen.java','ctx.draw(() -> tela(ctx, x, y, c));','tela(ctx, x, y, c);')
    troca('Abertura.java','ctx.draw(() -> cena(ctx, pw, ph, ms));','cena(ctx, pw, ph, ms);')
if tuple(int(x) for x in mc.split('.'))>=(1,21,6):  # sem profundidade: uma camada nova fica por cima
    troca('Abertura.java','ctx.getMatrices().pushMatrix();','ctx.createNewRootLayer();\n        ctx.getMatrices().pushMatrix();')
f=root/'src/main/resources/fabric.mod.json'; d=json.loads(f.read_text(encoding='utf-8'))
d['depends']['minecraft']=mc; f.write_text(json.dumps(d),encoding='utf-8')


# A cópia cosmética usa a mesma skin do Target HUD.
if _v<(1,20,2): troca('Echo.java','player.getSkinTextures().texture()','player.getSkinTexture()')
if _v>=(1,21,9): troca('Echo.java','player.getSkinTextures().texture()','player.getSkin().body().texturePath()')
if _v>=(1,21,11): troca('Echo.java','RenderLayer.getEntityCutoutNoCull(skin)','net.minecraft.client.render.RenderLayers.entityCutoutNoCull(skin)')
if _v<(1,21): troca('Echo.java','.normal(0f,1f,0f);','.normal(0f,1f,0f).next();')

print(f'Código ajustado para {mc}')

# ---- correções dos erros reais do compilador (GitHub Actions) ----
_v=tuple(int(x) for x in mc.split('.')); _n=_v+(0,)*(3-len(_v))
def _fix(arq,a,b,obrigatorio=True):
    p=J/arq; s=p.read_text(encoding='utf-8')
    if a not in s:
        if obrigatorio: sys.exit(f'Adaptador desatualizado: "{a}" não existe em {arq}')
        return
    p.write_text(s.replace(a,b),encoding='utf-8')

if _n<(1,20,5): _fix('Hud.java','.getEffectType().value()','.getEffectType()')
if _n<(1,19,4): _fix('Hud.java','e.isInfinite()','(e.getDuration() > 32000)')
if _n<(1,19,3):
    _fix('Game.java','BLOCK_NOTE_BLOCK_PLING.value()','BLOCK_NOTE_BLOCK_PLING')
    _fix('Combat.java','SoundEvent.of(','new SoundEvent(')
    _fix('MainMenu.java','int x = getX(), y = getY(),','int x = this.x, y = this.y,')
    # renderButton só é declarado em ClickableWidget: o mixin precisa apontar para lá
    for arq,tipo in (('mixin/MenuButtonMixin.java','PressableWidget'),('mixin/MenuSliderMixin.java','SliderWidget')):
        _fix(arq,f'@Mixin({tipo}.class)','@Mixin(net.minecraft.client.gui.widget.ClickableWidget.class)')
        _fix(arq,'if (!Module.MENUS.active()) return;',f'if (!Module.MENUS.active() || !((Object) this instanceof {tipo})) return;')
    _fix('mixin/MenuSliderMixin.java','@Shadow protected double value;','')
    _fix('mixin/MenuSliderMixin.java','(value * (w - 20))','(((SliderAccessor) (Object) this).peaceful$value() * (w - 20))')
    (J/'mixin/SliderAccessor.java').write_text('''package peaceful.mixin;

import net.minecraft.client.gui.widget.SliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SliderWidget.class)
public interface SliderAccessor {
    @Accessor("value") double peaceful$value();
}
''',encoding='utf-8')
    _j=root/'src/main/resources/peaceful.mixins.json'; _d=json.loads(_j.read_text(encoding='utf-8'))
    _d['client'].append('SliderAccessor'); _j.write_text(json.dumps(_d),encoding='utf-8')
if (1,19,3)<=_n<(1,20):
    _fix('Imediato.java','GameRenderer::getPositionColorShader','GameRenderer::getPositionColorProgram')
if _n==(1,19,3): _fix('Waypoints.java','TextRenderer.TextLayerType.SEE_THROUGH','true')
if _n==(1,19,4):
    for _a in ('RenderSystem.disableTexture();','RenderSystem.enableTexture();'): _fix('Imediato.java',_a,'')
if _n>=(1,21,5): _fix('Game.java','p.input.movementForward > 0','p.input.getMovementInput().y > 0')
if _n>=(1,21,6):  # uma variável chamada "net" no Hud escondia o pacote net.minecraft
    _fix('Hud.java','net.minecraft.client.gui.hud.InGameHud.getEffectTexture','InGameHud.getEffectTexture')
    _fix('Hud.java','package peaceful;','package peaceful;\n\nimport net.minecraft.client.gui.hud.InGameHud;')
if _n>=(1,21,9):
    _fix('Peaceful.java','world.isClient &&','world.isClient() &&')
    _fix('MainMenu.java','public void onPress() {','public void onPress(net.minecraft.client.input.AbstractInput input) {')
if _n>=(1,21,11):
    _fix('MainMenu.java','protected void renderWidget(','protected void drawIcon(')
    # renderWidget agora é final: sem isto o mixin dos botões desenharia por cima dos blocos do menu
    _fix('mixin/MenuButtonMixin.java','var b = (PressableWidget) (Object) this;',
         'var b = (PressableWidget) (Object) this;\n        if (b.getClass().getName().startsWith("peaceful.MainMenu")) return;')
    _fix('World.java','net.minecraft.client.util.ObjectAllocator','net.minecraft.client.util.memory.ObjectAllocator')
    _fix('QuadFill.java','QuadFill(DrawContext ctx) { this.ctx = ctx; }',
         'QuadFill(DrawContext ctx) { this.ctx = ctx; }\n\n    @Override\n    public VertexConsumer lineWidth(float width) { return this; }\n\n    @Override\n    public VertexConsumer color(int argb) { return color(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24); }')

# abas de Criar mundo: não existem antes da 1.19.4; o nome do desenho muda na 1.20.3
_t=J/'mixin/MenuTabMixin.java'; _j=root/'src/main/resources/peaceful.mixins.json'
if _n<(1,19,4):
    _t.unlink(); _d=json.loads(_j.read_text(encoding='utf-8')); _d['client'].remove('MenuTabMixin'); _j.write_text(json.dumps(_d),encoding='utf-8')
else:
    if _n<(1,20,3): _fix('mixin/MenuTabMixin.java','"renderWidget"','"renderButton"')
    if _n<(1,20):  # 1.19.4: MatrixStack e getX/getY disponíveis
        _s=_t.read_text(encoding='utf-8')
        _s=_s.replace('import net.minecraft.client.gui.DrawContext;\n','')
        _s=_s.replace('(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {',
                      '(net.minecraft.client.util.math.MatrixStack pilha, int mx, int my, float delta, CallbackInfo ci) {\n        var ctx = new peaceful.DrawContext(pilha);')
        _t.write_text(_s,encoding='utf-8')

# assinaturas conferidas por conferir_parametros.py: parâmetro errado fecha o jogo, mesmo com require = 0
if tuple(int(x) for x in mc.split('.')) >= (1,21,9):
    # o fogo na tela passou a receber o sprite
    troca('mixin/OverlayMixin.java','VertexConsumerProvider consumers, CallbackInfo ci','VertexConsumerProvider consumers, net.minecraft.client.texture.Sprite sprite, CallbackInfo ci')
    # as listas passaram a entregar a própria linha em vez das medidas
    m='mixin/MenuListMixin.java'
    troca(m,'float delta, int index, int x, int y, int w, int h, CallbackInfo ci) {\n',
          'float delta, @org.spongepowered.asm.mixin.injection.Coerce net.minecraft.client.gui.widget.Widget entry, CallbackInfo ci) {\n        int index = System.identityHashCode(entry), x = entry.getX() + 2, y = entry.getY() + 2, w = entry.getWidth() - 4, h = entry.getHeight() - 4;\n')
    troca(m,'DrawContext ctx, int y, int w, int h, int border, int fill, CallbackInfo ci) {\n','DrawContext ctx, @org.spongepowered.asm.mixin.injection.Coerce net.minecraft.client.gui.widget.Widget entry, int color, CallbackInfo ci) {\n')
    troca(m,'        var list = (EntryListWidget<?>) (Object) this;\n        int x = list.getX() + (list.getWidth() - w) / 2;\n',
          '        int x = entry.getX() + 2, y = entry.getY() + 2, w = entry.getWidth() - 4, h = entry.getHeight() - 4;\n')
if mc in ('1.19.2','1.19.3'):
    # a vinheta não recebe MatrixStack nestas versões
    troca('mixin/InGameHudMixin.java','(net.minecraft.client.util.math.MatrixStack pilha, Entity entity, CallbackInfo ci) {\n        var ctx = new peaceful.DrawContext(pilha);\n','(Entity entity, CallbackInfo ci) {\n')

# 1.19.2 a 1.20.1 não têm sprites de interface: barra de itens e avisos redondos por HudAntigo.java
if mc in ('1.19.2','1.19.3','1.19.4','1.20','1.20.1'):
    (J/'HudAntigo.java').write_text((root/'novo19/HudAntigo.java').read_text(encoding='utf-8'),encoding='utf-8')
    troca('Peaceful.java','        Guarda.load();\n','        Guarda.load();\n        HudAntigo.register();\n')

# a ferraria da 1.19.2/3 usa o layout antigo
if mc in ('1.19.2','1.19.3'):
    _c=root/'src/main/resources/assets/minecraft/textures/gui/container'
    (_c/'smithing.png').write_bytes((_c/'legacy_smithing.png').read_bytes())

# Pop Tweaks: a animação do totem muda de assinatura e de classe entre as versões
_pv=tuple(int(x) for x in mc.split('.'))
_pf=J/'mixin/PopMixin.java'; _s=_pf.read_text(encoding='utf-8')
_cab=_s[:_s.index('@Mixin(')]
if _pv==(1,19,2):
    # Fonte nativa para medir e desenhar com as mesmas métricas na 1.19.2.
    for file in J.rglob('*.java'):
        before=file.read_text('utf8')
        after=re.sub(r'\.withFont\((?:[^()]|\([^()]*\))*\)', '', before)
        if before!=after: file.write_text(after,'utf8')
    _pf.write_text((root/'novo19/Pop192.java').read_text('utf8'),'utf8')
elif _pv>=(1,21,6):  # passou para InGameOverlayRenderer, em perspectiva
    _extra=', net.minecraft.client.render.command.OrderedRenderCommandQueue queue' if _pv>=(1,21,9) else ''
    _args='net.minecraft.client.util.math.MatrixStack matrices, float delta'+_extra+', CallbackInfo ci'
    _s=_cab+'''@Mixin(net.minecraft.client.gui.hud.InGameOverlayRenderer.class)
abstract class PopMixin {
    @Unique private boolean peaceful$moved;

    @Inject(method = "renderFloatingItem", at = @At("HEAD"), cancellable = true, require = 1)
    private void peaceful$popStart('''+_args+''') {
        if (PopTweaks.hidden()) { ci.cancel(); return; }
        float s = PopTweaks.scale();
        if (s == 1) return;
        matrices.push();
        matrices.scale(s, s, 1);
        peaceful$moved = true;
    }

    @Inject(method = "renderFloatingItem", at = @At("RETURN"), require = 1)
    private void peaceful$popEnd('''+_args+''') {
        if (!peaceful$moved) return;
        peaceful$moved = false;
        matrices.pop();
    }

    // o deslocamento acompanha a profundidade, para ficar no mesmo ponto da tela
    @org.spongepowered.asm.mixin.injection.ModifyArgs(method = "renderFloatingItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V", ordinal = 0), require = 0)
    private void peaceful$popPlace(org.spongepowered.asm.mixin.injection.invoke.arg.Args args) {
        float s = PopTweaks.scale(), z = args.get(2);
        if (s == 0 || PopTweaks.unchanged()) return;
        args.set(0, (float) args.get(0) - PopTweaks.side() * .6f * z / s);
        args.set(1, (float) args.get(1) + PopTweaks.down() * .4f * z / s);
    }
}
'''
    _pf.write_text(_s,encoding='utf-8')

# da 1.21.2 em diante o destaque do slot é sprite (slot_highlight_back/front): o mixin sai
if tuple(int(x) for x in mc.split('.'))>=(1,21,2):
    (J/'mixin/SlotMixin.java').unlink()
    _j=root/'src/main/resources/peaceful.mixins.json'; _d=json.loads(_j.read_text(encoding='utf-8'))
    _d['client'].remove('SlotMixin'); _j.write_text(json.dumps(_d),encoding='utf-8')
# na 1.19 o jogo entrega MatrixStack no destaque do slot
if tuple(int(x) for x in mc.split('.'))<(1,20):
    troca('mixin/SlotMixin.java','(DrawContext ctx, int x, int y, int z, CallbackInfo ci) {\n','(net.minecraft.client.util.math.MatrixStack pilha, int x, int y, int z, CallbackInfo ci) {\n        var ctx = new peaceful.DrawContext(pilha);\n')
    _f=J/'mixin/SlotMixin.java'; _f.write_text(_f.read_text(encoding='utf-8').replace('import net.minecraft.client.gui.DrawContext;\n',''),encoding='utf-8')

# 13d.97. Não depender da prioridade do pack sobre os sprites do Minecraft.
if _pv >= (1,20,2):
    _assets=root/'src/main/resources/assets'
    _dst=_assets/'peaceful/textures/gui/sprites/hud'
    _dst.mkdir(exist_ok=True,parents=True)
    _fields=[]; _assign=[]
    _id='net.minecraft.util.Identifier'
    _create=_id+'.of' if _pv>=(1,21) else 'new '+_id
    for _name in ('hotbar','hotbar_selection','hotbar_offhand_left','hotbar_offhand_right'):
        _origin=_assets/'minecraft/textures/gui/sprites/hud'/(_name+'.png')
        (_dst/_origin.name).write_bytes(_origin.read_bytes())
        _field=_name.upper()+'_TEXTURE'
        _fields.append('    @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final @org.spongepowered.asm.mixin.Mutable private static '+_id+' '+_field+';')
        _assign.append('        '+_field+' = '+_create+'("peaceful", "hud/'+_name+'");')
    _file=J/'mixin/InGameHudMixin.java'
    _body=_file.read_text('utf8').rstrip()
    assert _body.endswith('}')
    _file.write_text(_body[:-1]+'\n'.join(_fields)+'''
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void peaceful$hotbar(CallbackInfo ci) {
'''+'\n'.join(_assign)+'''
    }
}
''','utf8')
if mc in ('1.19.2','1.19.3'):
    # O título é desenhado diretamente em y=40 antes dos botões.
    (J/'mixin/PauseTitleMixin.java').write_text('''package peaceful.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(net.minecraft.client.gui.screen.GameMenuScreen.class)
abstract class PauseTitleMixin {
    @ModifyConstant(method = "render", constant = @Constant(intValue = 40, ordinal = 0), require = 0)
    private int peaceful$titleY(int y) {
        return peaceful.Module.MENUS.active() ? -100 : y;
    }
}
''','utf8')
    _j=root/'src/main/resources/peaceful.mixins.json'
    _d=json.loads(_j.read_text('utf8'))
    _d['client'].append('PauseTitleMixin')
    _j.write_text(json.dumps(_d),'utf8')
    troca('PauseMenu.java','if (titleHidden) center(ctx,','center(ctx,')

# 13d.98 — aplicar só depois de concluir as transformações específicas.
p=J/'World.java'
t=p.read_text('utf8').replace('!SATURATION.active()', '!(SATURATION.active() || Pulse.moving())')
t=t.replace('Math.round(SATURATION.number("n"))','Pulse.shader()').replace('SATURATION.number("n") / 100f','Pulse.shader() / 100f')
t=t.replace('SATURATION.on = false;', 'SATURATION.on = false; Module.MOTION.on = false;')
t=t.replace('if (saturation != null) { saturation.close();', 'if (Module.MOTION.active()) return; if (saturation != null) { saturation.close();')
assert 'Pulse.shader()'  in t and 'Pulse.moving()' in t
p.write_text(t,'utf8')
p=J/'Pulse.java'
t=p.read_text('utf8')
if _pv < (1,20): t=t.replace('net.minecraft.client.gui.DrawContext','peaceful.DrawContext')
if _pv >= (1,21,5): t=t.replace('getInventory().selectedSlot','getInventory().getSelectedSlot()')
if _pv >= (1,21,6):
    t=t.replace('Module.SATURATION.number("n"):100','Math.round(Module.SATURATION.number("n")/10f)*10:100')
    import json
    folder=res/'minecraft/post_effect'
    data=json.loads((folder/'peaceful_sat_100.json').read_text('utf8'))
    for motion in range(7):
        for color in range(0,301,10):
            key=motion*400+color
            data['passes'][0]['uniforms']['SatConfig'][0]['value']=key/100
            (folder/f'peaceful_sat_{key}.json').write_text(json.dumps(data),'utf8')
p.write_text(t,'utf8')

# Cape local. O método da skin usa records diferentes desde 1.21.9.
if _pv >= (1,21,5):
    troca('CapeLocal.java','new NativeImageBackedTexture(image)','new NativeImageBackedTexture(() -> "peaceful-local",image)')
_head='''package peaceful.mixin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
'''
if _pv < (1,20,2):
    _code='''@Mixin(net.minecraft.client.network.AbstractClientPlayerEntity.class)
abstract class CapeLocalMixin {
    @Inject(method="getElytraTexture",at=@At("RETURN"),cancellable=true)
    private void peaceful$wing(CallbackInfoReturnable<Identifier> cir){
        if((Object)this!=MinecraftClient.getInstance().player)return;
        var wing=peaceful.CapeLocal.wing();
        if(wing!=null)cir.setReturnValue(wing);
    }
    @Inject(method="getCapeTexture",at=@At("RETURN"),cancellable=true)
    private void peaceful$cape(CallbackInfoReturnable<Identifier> cir){
        if((Object)this != MinecraftClient.getInstance().player)return;
        Identifier id=peaceful.CapeLocal.get();
        if(id!=null)cir.setReturnValue(id);
    }
}
'''
else:
    _modern=_pv>=(1,21,9)
    _head+='import net.minecraft.'+('entity.player' if _modern else 'client.util')+'.SkinTextures;\n'
    _code='''@Mixin(net.minecraft.client.network.PlayerListEntry.class)
abstract class CapeLocalMixin {
    @Inject(method="getSkinTextures",at=@At("RETURN"),cancellable=true)
    private void peaceful$cape(CallbackInfoReturnable<SkinTextures> cir){
        Identifier id=peaceful.CapeLocal.get();
        Identifier wing=peaceful.CapeLocal.wing(); if(id==null && wing==null)return;
        var mc=MinecraftClient.getInstance();
        var network=mc.getNetworkHandler();
        if(mc.player==null || network==null || network.getPlayerListEntry(mc.player.getUuid())!=(Object)this)return;
        var s=cir.getReturnValue();
        if(s!=null) cir.setReturnValue(new SkinTextures(ARGS));
    }
}
'''.replace('ARGS','s.body(),id==null?s.cape():new net.minecraft.util.AssetInfo.TextureAssetInfo(id,id),wing==null?s.elytra():new net.minecraft.util.AssetInfo.TextureAssetInfo(wing,wing),s.model(),s.secure()' if _modern else 's.texture(),s.textureUrl(),id==null?s.capeTexture():id,wing==null?s.elytraTexture():wing,s.model(),s.secure()')
(J/'mixin/CapeLocalMixin.java').write_text(_head+_code,'utf8')
_file=root/'src/main/resources/peaceful.mixins.json'
_mix=json.loads(_file.read_text('utf8'))
_mix['client'].append("CapeLocalMixin")
_file.write_text(json.dumps(_mix),'utf8')

if _pv==(1,19,2):
    troca("Arena.java","net.minecraft.registry.Registries.ITEM","net.minecraft.util.registry.Registry.ITEM")
if _pv>=(1,21,2):
    troca("Arena.java","getCooldownProgress(Items.ENDER_PEARL,","getCooldownProgress(Items.ENDER_PEARL.getDefaultStack(),")

if _pv==(1,19,2):
    troca("Module.java",'"Minecraft","Medium","Semi"','"Minecraft","Bold","Italic"')

    # O pack antigo também substituía a fonte global do Minecraft.
    (root/'src/main/resources/assets/minecraft/font/default.json').unlink(missing_ok=True)

if _pv < (1,19,4):
    _file=J/'mixin/TotemMixin.java'
    _body=_file.read_text('utf8')
    _body=_body[:_body.index('    @Inject(method = "onEntityDamage"')]+_body[_body.index('    // TAIL'):]
    _file.write_text(_body.replace('Totems.status(entity, packet.getStatus());','Totems.status(entity, packet.getStatus());\n            if (packet.getStatus()==2) peaceful.Duel.hurt(entity);'),'utf8')

_drop=J/'mixin/DropMixin.java'
_s=_drop.read_text('utf8')
if _pv==(1,19,2):
    _s=_s.replace('translate(FFF)','translate(DDD)').replace('float peaceful$height(float','double peaceful$height(double')
    _s=_s.replace('org/joml/Quaternionf','net/minecraft/util/math/Quaternion').replace('org.joml.Quaternionf','net.minecraft.util.math.Quaternion')
    _s=_s[:_s.index('        return new net.minecraft.util.math.Quaternion')] + """        var q=net.minecraft.util.math.Vec3f.POSITIVE_Y.getDegreesQuaternion(peaceful$angle);
        q.hamiltonProduct(net.minecraft.util.math.Vec3f.POSITIVE_X.getDegreesQuaternion(tilt));
        return q;
    }
}
"""
if _pv>=(1,21,2):
    _state='net.minecraft.client.render.entity.state.ItemEntityRenderState'
    _s=_s.replace('Lnet/minecraft/entity/ItemEntity;FF','L'+_state.replace('.','/')+';')
    _s=_s[:_s.index('    @Inject(method=peaceful$render')] + """
    @Unique private final java.util.Map<STATE,ItemEntity> peaceful$drops=new java.util.WeakHashMap<>();
    @Inject(method="updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V",at=@At("TAIL"))
    private void peaceful$save(ItemEntity item,STATE state,float delta,CallbackInfo ci){
        peaceful$drops.put(state,item);
    }
    @Inject(method=peaceful$render,at=@At("HEAD"))
    private void peaceful$read(STATE state,MatrixStack matrices,VertexConsumerProvider consumers,int light,CallbackInfo ci){
        var item=peaceful$drops.get(state);
        if(item!=null)peaceful$prepare(item,state.age-item.age);
    }
""".replace('STATE',_state)+_s[_s.index('    @ModifyArg'):]
if _pv>=(1,21,5):
    _s=_s.replace('Lorg/joml/Quaternionf;', 'Lorg/joml/Quaternionfc;').replace('org.joml.Quaternionf peaceful$rotate(org.joml.Quaternionf ', 'org.joml.Quaternionfc peaceful$rotate(org.joml.Quaternionfc ')
if _pv>=(1,21,9):
    _s=_s.replace('Lnet/minecraft/client/render/VertexConsumerProvider;I','Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;').replace('VertexConsumerProvider consumers,int light','net.minecraft.client.render.command.OrderedRenderCommandQueue queue,net.minecraft.client.render.state.CameraRenderState camera')
_drop.write_text(_s,'utf8')

# Before 1.21.6 items write to a higher depth layer than normal HUD text.
if _pv<(1,21,6):
    _count="text(ctx,amount,ix+16-width(amount),iy+9,color);"
    troca("Hud.java",_count,"ctx.getMatrices().push(); ctx.getMatrices().translate(0,0,300); "+_count+" ctx.getMatrices().pop();")

def adapt_handglow(folder,v):
    for name in ['HandGlow','HandGlowFeature','mixin/GlowArmMixin','mixin/GlowItemMixin']:
        path=folder/(name+'.java')
        code=path.read_text('utf8')
        if v==(1,19,2):
            code=code.replace('org.joml.Matrix4f','net.minecraft.util.math.Matrix4f')
        if v<(1,21):
            code=code.replace('min(1f,alpha*power));','min(1f,alpha*power)).next();')
        if v<(1,19,4):
            code=code.replace('ModelTransformationMode;', 'ModelTransformation$Mode;').replace('ModelTransformationMode mode','ModelTransformation.Mode mode')
        if v>=(1,21,2):
            code=code.replace('net/minecraft/client/render/model/json/ModelTransformationMode','net/minecraft/item/ModelTransformationMode').replace('net.minecraft.client.render.model.json.ModelTransformationMode','net.minecraft.item.ModelTransformationMode')
            code=code.replace('net.minecraft.client.network.AbstractClientPlayerEntity player,ModelPart arm,ModelPart sleeve','net.minecraft.util.Identifier skin,ModelPart arm,boolean sleeve')
            code=code.replace('AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>', 'net.minecraft.client.render.entity.state.PlayerEntityRenderState,PlayerEntityModel')
            code=code.replace('AbstractClientPlayerEntity state,','net.minecraft.client.render.entity.state.PlayerEntityRenderState state,').replace('float limb,float stride,float delta,float progress,float yaw,float pitch','float yaw,float pitch').replace('state!=mc.player','state.id!=mc.player.getId()')
        if v>=(1,21,5):
            code=code.replace('arm.rotate(matrices);','arm.applyTransform(matrices);').replace('ModelTransformationMode;Z','ItemDisplayContext;').replace('ModelTransformationMode mode,boolean left,','ItemDisplayContext mode,')
        if v>=(1,21,9):
            code=code.replace('net.minecraft.client.render.VertexConsumerProvider','net.minecraft.client.render.command.OrderedRenderCommandQueue').replace('net/minecraft/client/render/VertexConsumerProvider','net/minecraft/client/render/command/OrderedRenderCommandQueue').replace('VertexConsumerProvider buffers','OrderedRenderCommandQueue buffers')
            code=code.replace('new HandGlow(matrices.peek().getPositionMatrix(),buffers.getBuffer(RenderLayer.getLightning()),left,first,grip).emit();','buffers.submitCustom(matrices,RenderLayer.getLightning(),(entry,out)->new HandGlow(entry.getPositionMatrix(),out,left,first,grip).emit());')
            code=code.replace('var model=getContextModel();','var model=getContextModel(); model.setAngles(state);')
        if v>=(1,21,11):
            code=code.replace('RenderLayer.getLightning()', 'net.minecraft.client.render.RenderLayers.lightning()')
        path.write_text(code,'utf8')
adapt_handglow(J,_pv)
_late=J/"Combat.java"
_late.write_text(_late.read_text("utf8").replace("Fx.buf = ctx.consumers().getBuffer(","Fx.buf = late.getBuffer("),"utf8")

if _n<(1,20,3):
    troca("Totems.java",'var score=board.getScore(p,objective);','var score=board.playerHasObjective(p.getEntityName(),objective)?board.getPlayerScore(p.getEntityName(),objective):null;')
if _n>=(1,21,9): troca("Totems.java","p.getScoreboard()","MinecraftClient.getInstance().world.getScoreboard()")

if _pv<(1,20,5):
    _sh=J/'ShulkerTips.java'
    s=_sh.read_text('utf8')
    s=s[:s.index('        var contents=')]+'''        var data=stack.getSubNbt("BlockEntityTag");
        if(data==null||!data.contains("Items"))return;
        var items=net.minecraft.util.collection.DefaultedList.ofSize(27,ItemStack.EMPTY);
        net.minecraft.inventory.Inventories.readNbt(data,items);
'''+s[s.index('        if(items.isEmpty()'):];_sh.write_text(s,'utf8')
if _pv==(1,19,2):
    troca('ItemEdge.java','org.joml.Matrix4f','net.minecraft.util.math.Matrix4f')
    troca('ItemEdge.java','net.minecraft.registry.Registries.ITEM','net.minecraft.util.registry.Registry.ITEM')
if _pv<(1,21):troca('ItemEdge.java','.color(r,g,b,1f);','.color(r,g,b,1f).next();')
if _pv<(1,20):troca('ItemEdge.java','RenderLayer.getDebugQuads()','RenderLayer.getLightning()')
if _pv>=(1,21,9):
    troca('ItemEdge.java','net.minecraft.client.render.VertexConsumerProvider','net.minecraft.client.render.command.OrderedRenderCommandQueue')
    troca('ItemEdge.java','VertexConsumerProvider buffers','OrderedRenderCommandQueue buffers')
    troca('ItemEdge.java','emit(matrices.peek().getPositionMatrix(),buffers.getBuffer(RenderLayer.getDebugQuads()),shape,rgb,width,left);','buffers.submitCustom(matrices,RenderLayer.getDebugQuads(),(entry,out)->emit(entry.getPositionMatrix(),out,shape,rgb,width,left));')
if _pv>=(1,21,11):troca('ItemEdge.java','RenderLayer.getDebugQuads()','net.minecraft.client.render.RenderLayers.debugQuads()')

if _pv >= (1,21,9): troca('Guarda.java','item == Items.NETHERITE_SWORD;', 'item == Items.NETHERITE_SWORD || item == Items.COPPER_SWORD;')
