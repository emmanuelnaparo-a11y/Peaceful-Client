package peaceful;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Boneco com a skin na tela inicial onde não existe PlayerSkinWidget (1.19.2 a 1.20.1). */
public final class Boneco {
    public static float giro = .35f;
    private static Identifier skin;
    private static ModelPart modelo;
    private static boolean fino, modeloFino;

    public static void desenhar(MatrixStack m, int x, int y) {
        var mc = MinecraftClient.getInstance();
        if (skin == null) {
            var perfil = mc.getSession().getProfile();
            var id = perfil.getId() != null ? perfil.getId() : java.util.UUID.nameUUIDFromBytes(perfil.getName().getBytes());
            skin = DefaultSkinHelper.getTexture(id);
            fino = "slim".equals(DefaultSkinHelper.getModel(id));
            mc.getSkinProvider().loadSkin(perfil, (tipo, textura, dados) -> {
                if (tipo != MinecraftProfileTexture.Type.SKIN) return;
                skin = textura;
                fino = "slim".equals(dados.getMetadata("model"));
            }, false);
        }
        if (modelo == null || modeloFino != fino) {
            modeloFino = fino;
            modelo = mc.getEntityModelLoader().getModelPart(fino ? EntityModelLayers.PLAYER_SLIM : EntityModelLayers.PLAYER);
            modelo.getChild("cloak").visible = false;
            modelo.getChild("ear").visible = false;
        }
        modelo.yaw = (float) Math.PI + giro;
        m.push();
        m.translate(x + 42, y + 36, 100);
        m.scale(64, 64, 64);
        var v = mc.getBufferBuilders().getEntityVertexConsumers();
        modelo.render(m, v.getBuffer(RenderLayer.getEntityTranslucent(skin)), 0xF000F0, OverlayTexture.DEFAULT_UV);
        v.draw();
        m.pop();
    }
}
