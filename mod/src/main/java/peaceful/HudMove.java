package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.EnumMap;

/** Desloca o desenho do jogo entre o começo e o fim do método dele. */
public final class HudMove {
    private static final EnumMap<Movable, DrawContext> open = new EnumMap<>(Movable.class);

    public static void push(Movable m, DrawContext ctx) {
        if (m.dx == 0 && m.dy == 0 && m.scale==100) return;
        var window = MinecraftClient.getInstance().getWindow();
        ctx.getMatrices().push();
        ctx.getMatrices().translate(Math.round(m.dx * window.getScaledWidth()), Math.round(m.dy * window.getScaledHeight()), 0);
        if(m.scale!=100){
            int x=m.homeX(window.getScaledWidth()),y=m.homeY(window.getScaledHeight());
            float factor=m.scale/100f;
            ctx.getMatrices().translate(x, y, 0);
            ctx.getMatrices().scale(factor, factor, 1);
            ctx.getMatrices().translate(-x, -y, 0);
        }
        open.put(m, ctx);
    }

    public static void pop(Movable m) {
        DrawContext ctx = open.remove(m);
        if (ctx != null) ctx.getMatrices().pop();
    }
}
