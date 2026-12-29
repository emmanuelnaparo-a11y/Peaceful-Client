package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.SliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.Module;

/** Marcador embaixo do texto, para nunca cobrir o valor. */
@Mixin(SliderWidget.class)
public class MenuSliderMixin {
    @Shadow protected double value;

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void peaceful$draw(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        if (!Module.MENUS.active()) return;
        var s = (SliderWidget) (Object) this;
        int x = s.getX(), y = s.getY(), w = s.getWidth(), h = s.getHeight();
        int p = x + 10 + (int) (value * (w - 20));
        peaceful.Ui.round(ctx, x, y, w, h, h / 2, 0xD8121416);
        peaceful.Ui.round(ctx, x + 10, y + h - 5, w - 20, 2, 1, 0x40FFFFFF);
        peaceful.Ui.round(ctx, x + 10, y + h - 5, Math.max(0, p - x - 10), 2, 1, 0xFFF4F4F4);
        peaceful.Ui.round(ctx, p - 3, y + h - 7, 6, 6, 3, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, s.getMessage(), x + w / 2, y + (h - 12) / 2, 0xFFF4F4F4);
        ci.cancel();
    }
}
