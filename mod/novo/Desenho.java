package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

/** drawTexture com cor na 1.21.2+, onde não existe setShaderColor. */
public final class Desenho {
    private static int cor = -1;

    private static int c(float v) { return (int) (Math.max(0, Math.min(1, v)) * 255); }

    public static void cor(float r, float g, float b, float a) { cor = c(a) << 24 | c(r) << 16 | c(g) << 8 | c(b); }

    public static void tex(DrawContext ctx, Identifier id, int x, int y, int w, int h, float u, float v, int rw, int rh, int tw, int th) {
        ctx.drawTexture(RenderLayer::getGuiTextured, id, x, y, u, v, w, h, rw, rh, tw, th, cor);
    }
}
