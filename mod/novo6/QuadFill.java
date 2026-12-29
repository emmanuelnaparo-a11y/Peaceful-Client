package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;

/** Prévia do Kill Effect na 1.21.6+: cada quadrado do efeito vira um fill na interface. */
final class QuadFill implements VertexConsumer {
    private final DrawContext ctx;
    private float minX, minY, maxX, maxY;
    private int n;

    QuadFill(DrawContext ctx) { this.ctx = ctx; }

    @Override
    public VertexConsumer vertex(float x, float y, float z) {
        if (n % 4 == 0) { minX = maxX = x; minY = maxY = y; }
        else { minX = Math.min(minX, x); maxX = Math.max(maxX, x); minY = Math.min(minY, y); maxY = Math.max(maxY, y); }
        return this;
    }

    @Override
    public VertexConsumer color(int r, int g, int b, int a) {
        if (++n % 4 == 0 && a > 8) {
            int x = (int) Math.floor(minX), y = (int) Math.floor(minY);
            ctx.fill(x, y, Math.max(x + 1, (int) Math.ceil(maxX)), Math.max(y + 1, (int) Math.ceil(maxY)), a << 24 | r << 16 | g << 8 | b);
        }
        return this;
    }

    @Override public VertexConsumer texture(float u, float v) { return this; }
    @Override public VertexConsumer overlay(int u, int v) { return this; }
    @Override public VertexConsumer light(int u, int v) { return this; }
    @Override public VertexConsumer normal(float x, float y, float z) { return this; }
}
