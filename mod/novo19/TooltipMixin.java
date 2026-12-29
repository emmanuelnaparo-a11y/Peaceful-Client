package peaceful.mixin;

import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.BufferBuilder;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.19.x: troca as 9 faixas retas da dica por um painel redondo no mesmo buffer. */
@Mixin(DrawableHelper.class)
public class TooltipMixin {
    @Unique private static int[] peaceful$top;

    @Inject(method = "fillGradient(Lorg/joml/Matrix4f;Lnet/minecraft/client/render/BufferBuilder;IIIIIII)V", at = @At("HEAD"), cancellable = true, require = 0)
    private static void peaceful$tooltip(Matrix4f m, BufferBuilder b, int x1, int y1, int x2, int y2, int z, int c1, int c2, CallbackInfo ci) {
        if (z != 400) return;
        if (c1 == 0x505000FF || c1 == 0x5028007F) { ci.cancel(); return; }
        if (c1 != 0xF0100010 || c2 != 0xF0100010) return;
        ci.cancel();
        if (y2 - y1 != 1) return;
        if (peaceful$top == null || peaceful$top[0] != x1 || peaceful$top[1] >= y1) { peaceful$top = new int[]{x1, y1}; return; }
        int top = peaceful$top[1];
        peaceful$top = null;
        peaceful$panel(m, b, x1 - 1, top, x2 + 1, y2, z, 8, 0, 0xF0101112);
        peaceful$panel(m, b, x1, top + 1, x2, y2 - 1, z, 7, 1, 0x50FFFFFF);
    }

    /** Linhas de meio pixel da interface, com a borda suavizada. ring = espessura do contorno (0 = cheio). */
    @Unique
    private static void peaceful$panel(Matrix4f m, BufferBuilder b, float x1, float y1, float x2, float y2, int z, float r, float ring, int color) {
        float step = .5f;
        for (float y = y1; y < y2; y += step) {
            float dy = Math.max(0, Math.max(y1 + r - y - step / 2, y + step / 2 - (y2 - r)));
            float in = dy == 0 ? 0 : r - (float) Math.sqrt(Math.max(0, r * r - dy * dy));
            if (ring > 0 && y >= y1 + ring && y < y2 - ring) {
                peaceful$quad(m, b, x1 + in, y, x1 + in + ring, y + step, z, color);
                peaceful$quad(m, b, x2 - in - ring, y, x2 - in, y + step, z, color);
            } else peaceful$quad(m, b, x1 + in, y, x2 - in, y + step, z, color);
        }
    }

    @Unique
    private static void peaceful$quad(Matrix4f m, BufferBuilder b, float x1, float y1, float x2, float y2, int z, int c) {
        float[][] p = {{x2, y1}, {x1, y1}, {x1, y2}, {x2, y2}};
        for (float[] v : p) b.vertex(m, v[0], v[1], z).color(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24).next();
    }
}
