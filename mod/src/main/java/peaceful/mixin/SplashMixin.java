package peaceful.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Abertura do Peaceful por cima da tela da Mojang. Só retângulos: as fontes ainda não carregaram. */
@Mixin(SplashOverlay.class)
abstract class SplashMixin {
    @Shadow private long reloadCompleteTime;
    @Unique private long peaceful$start;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void peaceful$intro(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        long now = Util.getMeasuringTimeMs();
        if (peaceful$start == 0) peaceful$start = now;
        float done = reloadCompleteTime < 0 ? 0 : (now - reloadCompleteTime) / 1000f;
        float alpha = Math.max(0, Math.min(1, (2 - done) * 4));
        if (alpha < .05f) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        ctx.fill(0, 0, w, h, (int) (alpha * 255) << 24 | 0x08090A);
        // letras em barras, numa caixa de 30 x 50: {x, y, largura, altura}
        int[][] p = {{0,0,6,50},{0,0,30,6},{24,0,6,28},{0,22,30,6}}, e = {{0,0,6,50},{0,0,30,6},{0,22,26,6},{0,44,30,6}},
                a = {{0,0,6,50},{24,0,6,50},{0,0,30,6},{0,26,30,6}}, c = {{0,0,6,50},{0,0,30,6},{0,44,30,6}},
                f = {{0,0,6,50},{0,0,30,6},{0,22,26,6}}, u = {{0,0,6,50},{24,0,6,50},{0,44,30,6}}, l = {{0,0,6,50},{0,44,30,6}};
        int[][][] word = {p, e, a, c, e, f, u, l};
        float s = w / 900f;
        float left = (w - 366 * s) / 2, top = h / 2f - 34 * s;
        for (int i = 0; i < word.length; i++) {
            float t = Math.max(0, Math.min(1, (now - peaceful$start - i * 90) / 500f));
            float ease = 1 - (1 - t) * (1 - t) * (1 - t);
            int color = peaceful.Theme.tint((int) (alpha * ease * 255) << 24 | 0xF4F6F5);
            if ((color >>> 24) < 8) continue;
            for (int[] r : word[i]) {
                int x = Math.round(left + (i * 48 + r[0]) * s), y = Math.round(top + (r[1] + (1 - ease) * 18) * s);
                ctx.fill(x, y, x + Math.max(1, Math.round(r[2] * s)), y + Math.max(1, Math.round(r[3] * s)), color);
            }
        }
        // linha que vai e volta enquanto carrega
        int bar = Math.round(160 * s), y = Math.round(h / 2f + 40 * s), from = (w - bar) / 2, piece = bar / 4;
        float pos = (float) (Math.sin((now - peaceful$start) / 420.0) + 1) / 2;
        ctx.fill(from, y, from + bar, y + 2, (int) (alpha * 40) << 24 | 0xFFFFFF);
        int x = from + Math.round((bar - piece) * pos);
        ctx.fill(x, y, x + piece, y + 2, peaceful.Theme.tint((int) (alpha * 255) << 24 | 0xF4F6F5));
    }
}
