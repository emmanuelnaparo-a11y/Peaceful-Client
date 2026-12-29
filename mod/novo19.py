"""1.19.x: camada de desenho e assinaturas de tela. Nunca compilado."""
import re,shutil,sys
import json
import json, pathlib
def aplicar(J, raiz, mc):
    shutil.copy(raiz/'novo19/DrawContext.java', J/'DrawContext.java')
    for p in J.rglob('*.java'):
        if p.name=='DrawContext.java': continue
        s=antes=p.read_text(encoding='utf-8')
        s=s.replace('import net.minecraft.client.gui.DrawContext;','import peaceful.DrawContext;' if p.parent!=J else '')
        s=s.replace('net.minecraft.client.gui.DrawContext','peaceful.DrawContext')
        if p.parent==J and re.search(r'extends \w*Screen\b',s):
            # o jogo chama render(MatrixStack); o código continua desenhando com DrawContext
            M='net.minecraft.client.util.math.MatrixStack'
            alvo=re.compile(r'(?:@Override\s+)?public void render\(DrawContext (\w+), int (\w+), int (\w+), float (\w+)\)')
            if alvo.search(s):
                s=re.sub(r'super\.render\((\w+), ',r'super.render(\1.getMatrices(), ',s)
                s=alvo.sub(lambda m:f'@Override\n    public void render({M} pilha, int mx0, int my0, float d0) {{ desenhar(new DrawContext(pilha), mx0, my0, d0); }}\n\n    private void desenhar(DrawContext {m[1]}, int {m[2]}, int {m[3]}, float {m[4]})',s,count=1)
            # renderBackground só recebe MatrixStack: vira método comum, chamado no começo do desenho
            fundo=re.compile(r'(?:@Override\s+)?public void renderBackground\(DrawContext ')
            if fundo.search(s):
                s=fundo.sub('private void fundo(DrawContext ',s)
                s=re.sub(r'(?<![\w.])renderBackground\(ctx\);\s*super\.render',r'fundo(ctx);\n        super.render',s)
                if 'fundo(ctx);' not in s: s=re.sub(r'(private void desenhar\(DrawContext (\w+), int (\w+), int (\w+), float (\w+)\)\s*\{)',r'\1\n        fundo(\2, \3, \4, \5);',s)
            else:
                s=re.sub(r'(?<![\w.])renderBackground\((\w+)(?:, \w+, \w+, \w+)?\);',r'renderBackground(\1.getMatrices());',s)
        if s!=antes: p.write_text(s,encoding='utf-8')
    mixins(J, mc)
    ajustes(J, raiz, mc)

def mixins(J, mc):
    M='net.minecraft.client.util.math.MatrixStack'
    for p in (J/'mixin').glob('*.java'):
        s=antes=p.read_text(encoding='utf-8')
        s=s.replace('Lnet/minecraft/client/gui/DrawContext;','Lnet/minecraft/client/util/math/MatrixStack;')
        # o jogo entrega MatrixStack: embrulha no começo de cada método que recebe o desenho
        s=re.sub(r'(private [\w<>]+ peaceful\$\w+\([^{]*?)\b(?:peaceful\.)?DrawContext (\w+)([^{]*\{)',
                 lambda m:f'{m[1]}{M} pilha{m[3]}\n        var {m[2]} = new peaceful.DrawContext(pilha);',s)
        if s!=antes: p.write_text(s,encoding='utf-8')
    # nomes dos efeitos de tela na 1.19.2
    for p in (J.rglob('*.java') if mc=='1.19.2' else []):
        s=antes=p.read_text(encoding='utf-8')
        s=re.sub(r'\bPostEffectProcessor\b','ShaderEffect',s); s=re.sub(r'\bPostEffectPass\b','PostProcessShader',s)
        if s!=antes: p.write_text(s,encoding='utf-8')

def ajustes(J, raiz, mc):
    """Assinaturas que mudam entre 1.19.2, 1.19.3 e 1.19.4."""
    def ed(arq, a, b):
        p=J/arq; s=p.read_text(encoding='utf-8')
        if a not in s: sys.exit(f'Adaptador desatualizado (1.19): "{a}" não existe em {arq}')
        p.write_text(s.replace(a,b),encoding='utf-8')
    M='net.minecraft.client.util.math.MatrixStack'
    shutil.copy(raiz/'novo19/Imediato.java', J/'Imediato.java')
    d='DrawContext.java'
    ed('Imediato.java','//GIRAR','var v = new net.minecraft.util.math.Vec3f(x, y, z);\n        v.rotate(camera.getRotation());\n        return new net.minecraft.util.math.Vec3d(v.getX(), v.getY(), v.getZ());' if mc=='1.19.2'
       else 'var v = camera.getRotation().transform(new org.joml.Vector3f(x, y, z));\n        return new net.minecraft.util.math.Vec3d(v.x, v.y, v.z);')
    if mc=='1.19.4':
        ed(d,'renderInGuiWithOverrides(stack, x, y)','renderInGuiWithOverrides(m, stack, x, y)')
    else:  # o item não usa a MatrixStack recebida: aplica a escala na matriz do modelo
        ed(d,'MinecraftClient.getInstance().getItemRenderer().renderInGuiWithOverrides(stack, x, y);',
             'MatrixStack v = RenderSystem.getModelViewStack(); v.push(); v.multiplyPositionMatrix(m.peek().getPositionMatrix()); RenderSystem.applyModelViewMatrix();\n        MinecraftClient.getInstance().getItemRenderer().renderInGuiWithOverrides(stack, x, y);\n        v.pop(); RenderSystem.applyModelViewMatrix();')
    atlas='s.getAtlas().getId()' if mc=='1.19.2' else 's.getAtlasId()'
    ed(d,'public void draw() {}','public void draw() {}\n    public void drawSprite(int x, int y, int z, int w, int h, net.minecraft.client.texture.Sprite s) {\n'
         f'        RenderSystem.setShaderTexture(0, {atlas});\n        DrawableHelper.drawSprite(m, x, y, z, w, h, s);\n    }}')
    # eventos do Fabric entregam MatrixStack
    ed('Peaceful.java','HudRenderCallback.EVENT.register((ctx, tick) -> {',f'HudRenderCallback.EVENT.register((pilha, tick) -> {{\n            var ctx = new DrawContext(pilha);')
    ed('MenuFx.java','register((s, ctx, mx, my, delta) -> {','register((s, pilha, mx, my, delta) -> {\n                var ctx = new DrawContext(pilha);')
    # widgets do jogo desenham com MatrixStack
    ed('ClickGui.java','search.render(ctx, ','search.render(ctx.getMatrices(), ')
    ed('ClickGui.java','nameField.render(ctx, ','nameField.render(ctx.getMatrices(), ')
    ed('MainMenu.java','w.render(ctx, ','w.render(ctx.getMatrices(), ')
    p=J/'MainMenu.java'
    t,n=re.subn(r'protected void renderButton\((?:peaceful\.)?DrawContext ctx, int mx, int my, float delta\) \{',
        f'public void renderButton({M} pilha, int mx, int my, float delta) {{\n            var ctx = new DrawContext(pilha);',p.read_text(encoding='utf-8'))
    if n!=1: sys.exit('Adaptador desatualizado (1.19): botão do MainMenu')
    p.write_text(t,encoding='utf-8')
    # Kill Effect e efeitos no mundo: não há RenderLayer pronta, desenha direto
    ed('Combat.java','Fx.buf = ctx.getVertexConsumers().getBuffer(RenderLayer.getGui());','Fx.buf = Imediato.comecar();')
    ed('Combat.java','ctx.draw();','Imediato.desenhar();')
    ed('Combat.java','Fx.buf = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());','Fx.buf = Imediato.comecar();')
    p=J/'Combat.java'
    t,n=re.subn(r'(static void render\(WorldRenderContext ctx\) \{.*?)(\n    \})',r'\1\n        Imediato.desenhar();\2',p.read_text(encoding='utf-8'),count=1,flags=re.S)
    if n!=1: sys.exit('Adaptador desatualizado (1.19): Combat.render')
    p.write_text(t,encoding='utf-8')
    p=J/'World.java'; t=p.read_text(encoding='utf-8')
    t,n1=re.subn(r'context\.consumers\(\)\.getBuffer\(RenderLayer\.getDebugFilledBox\(\)\)','Imediato.comecar()',t)
    t,n2=re.subn(r'(static void hitboxes\(WorldRenderContext context\) \{.*?)(\n    \})',r'\1\n        Imediato.desenhar();\2',t,count=1,flags=re.S)
    t,n3=re.subn(r'return false;(\s*\}\s*private static float shade)',r'Imediato.desenhar();\n        return false;\1',t)
    t,n4=re.subn(r'WorldRenderer\.(?:renderFilledBox|method_3258)\(','Imediato.caixa(',t)
    if (n1,n2,n3,n4)!=(2,1,1,1): sys.exit(f'Adaptador desatualizado (1.19): World {(n1,n2,n3,n4)}')
    p.write_text(t,encoding='utf-8')
    if mc!='1.19.4':
        ed('ClickGui.java','search.setFocused(false);','search.setTextFieldFocused(false);')
        ed('ClickGui.java','nameField.setFocused(','nameField.setTextFieldFocused(')
    if mc=='1.19.2':
        ed('PauseMenu.java','w.getX() + w.getWidth()','w.x + w.getWidth()')
        ed('PauseMenu.java','w.getY() + w.getHeight()','w.y + w.getHeight()')
        ed('PauseMenu.java','Math.min(left, w.getX())','Math.min(left, w.x)')
        ed('PauseMenu.java','Math.min(top, w.getY())','Math.min(top, w.y)')
        ed('ClickGui.java','search.setY(wy + 16);','search.y = wy + 16;')
        ed('ClickGui.java','nameField.setX(rx + 10);','nameField.x = rx + 10;')
        ed('ClickGui.java','nameField.setY(ry + 6);','nameField.y = ry + 6;')
        for a in ('mixin/MenuButtonMixin.java','mixin/MenuSliderMixin.java'):
            p=J/a; p.write_text(re.sub(r'(\w)\.get([XY])\(\)',lambda m:f'{m[1]}.{m[2].lower()}',p.read_text(encoding='utf-8')),encoding='utf-8')
        p=J/'HudEditor.java'
        t,n=re.subn(r'ButtonWidget\.builder\((Text\.literal\("\w+"\)), (b -> .*?)\)\s*\.dimensions\(([^)]*?), 80, 20\)\.build\(\)\)',
                    r'new ButtonWidget(\3, 80, 20, \1, \2))',p.read_text(encoding='utf-8'),flags=re.S)
        if n!=2: sys.exit('Adaptador desatualizado (1.19.2): botões do editor')
        p.write_text(t,encoding='utf-8')
        ed('Visual.java','net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(','net.minecraft.util.math.Vec3f.POSITIVE_Y.getDegreesQuaternion(')
        ed('Waypoints.java','TextRenderer.TextLayerType.SEE_THROUGH','true')
        # 1.19.2 não traz o JOML
        g='mixin/GameRendererMixin.java'
        ed(g,'org.joml.Matrix4f','net.minecraft.util.math.Matrix4f')
        ed(g,'cir.getReturnValue().m00(cir.getReturnValue().m00() * k);','cir.getReturnValue().multiply(net.minecraft.util.math.Matrix4f.scale(k, 1, 1));')
        ed('Fx.java','import org.joml.*;','import net.minecraft.util.math.Matrix4f;\nimport net.minecraft.util.math.Vec3d;')
        ed('Fx.java','static Vector3f right,up;','static Vec3d right,up;')
        ed('Combat.java','new org.joml.Vector3f(1, 0, 0);','new Vec3d(1, 0, 0);')
        ed('Combat.java','new org.joml.Vector3f(0, 1, 0);','new Vec3d(0, 1, 0);')
        for v in ('1, 0, 0','0, 1, 0'):
            ed('Combat.java',f'ctx.camera().getRotation().transform(new org.joml.Vector3f({v}))',f'Imediato.girar(ctx.camera(), {v})')
    if mc=='1.19.2':
        ed('MainMenu.java','protected void appendClickableNarrations(','public void appendNarrations(')
        ed('Hud.java','mc.getCurrentFps()','mc.fpsDebugString.split(" ")[0]')
    if mc!='1.19.4':
        ed('mixin/MenuButtonMixin.java','b.drawMessage(ctx, MinecraftClient.getInstance().textRenderer, text);',
           'ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, b.getMessage(), x + w / 2, y + (h - 8) / 2, text);')
        # o jogo ainda não tem as opções de inclinação ao levar dano nem de brilho de encantamento
        p=J/'Visual.java'
        t,n=re.subn(r'[ \t]*[^\n]*get(?:DamageTiltStrength|GlintStrength)\(\)[^\n]*\n','',p.read_text(encoding='utf-8'))
        if n!=4: sys.exit('Adaptador desatualizado (1.19): opções do Visual')
        p.write_text(t,encoding='utf-8')
        # sem a opção no jogo, os dois módulos entram por mixin
        novos=('SemInclinacaoMixin','SemBrilhoMixin')
        for n in novos:
            (J/'mixin'/f'{n}.java').write_text((pathlib.Path(__file__).parent/'novo19'/f'{n}.java').read_text(encoding='utf-8'),encoding='utf-8')
        j=raiz/'src/main/resources/peaceful.mixins.json'; d=json.loads(j.read_text(encoding='utf-8'))
        d['client']+=novos; j.write_text(json.dumps(d),encoding='utf-8')
    modelos_antigos(J)


def modelos_antigos(J):
    """1.19.x e 1.20: o Fabric destas versões não tem model.loading.v1."""
    def ed(arq,a,b):
        p=J/arq; s=p.read_text(encoding='utf-8')
        if a not in s: sys.exit(f'Adaptador desatualizado (modelos antigos): "{a}" não existe em {arq}')
        p.write_text(s.replace(a,b),encoding='utf-8')
    p=J/'Peaceful.java'
    t,n=re.subn(r'net\.fabricmc\.fabric\.api\.client\.model\.loading\.v1\.ModelLoadingPlugin\.register\(context ->\s*Guarda\.models\(\)\.forEach\(n -> context\.addModels\(Guarda\.id\(n\)\)\)\);',
        'net.fabricmc.fabric.api.client.model.ModelLoadingRegistry.INSTANCE.registerModelProvider((manager, saida) ->\n                Guarda.models().forEach(n -> saida.accept(Guarda.id(n))));',p.read_text(encoding='utf-8'))
    if n!=1: sys.exit('Adaptador desatualizado (1.19): modelos no Peaceful')
    p.write_text(t,encoding='utf-8')
    ed('Guarda.java','import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;\n','')
    ed('Guarda.java','return ((FabricBakedModelManager) manager).getModel(id(name));',
       'return net.fabricmc.fabric.api.client.model.BakedModelManagerHelper.getModel(manager, id(name));')
