package peaceful;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.util.Identifier;

/** Desfoque do Click GUI onde não existe applyBlur (1.20 a 1.20.4). */
public final class Desfoque {
    private static PostEffectProcessor fx;
    private static int w, h;
    private static boolean falhou;

    public static void aplicar(float delta) {
        var mc = MinecraftClient.getInstance();
        if (falhou) return;
        try {
            if (fx == null) {
                fx = new PostEffectProcessor(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(),
                        new Identifier("shaders/post/peaceful_blur.json"));
                w = 0;
            }
            int nw = mc.getWindow().getFramebufferWidth(), nh = mc.getWindow().getFramebufferHeight();
            if (nw != w || nh != h) fx.setupDimensions(w = nw, h = nh);
            fx.render(delta);
            RenderSystem.enableBlend();
        } catch (Exception e) {
            falhou = true;
            System.err.println("Peaceful: desfoque indisponível: " + e.getMessage());
        }
    }
}
