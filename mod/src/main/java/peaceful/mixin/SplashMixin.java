package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Abertura do Peaceful: cobre a tela da Mojang inteira. O desenho está em Abertura. */
@Mixin(SplashOverlay.class)
abstract class SplashMixin {
    @Shadow private long reloadCompleteTime;
    @Unique private long peaceful$start;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void peaceful$intro(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        long now = Util.getMeasuringTimeMs();
        if (peaceful$start == 0) peaceful$start = now;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        peaceful.Abertura.desenhar(ctx, w, h, now - peaceful$start);
        // fecha a tela da Mojang antes de ela começar a sumir; o menu entra escurecido e clareia
        float done = reloadCompleteTime < 0 ? -1 : (now - reloadCompleteTime) / 1000f;
        if (done >= .9f || done >= .2f && now - peaceful$start >= (peaceful.Abertura.primeira ? 1800 : 250)) {
            peaceful.Abertura.primeira = false;
            peaceful.Theme.introFim = now;
            MinecraftClient.getInstance().setOverlay(null);
        }
    }
}
