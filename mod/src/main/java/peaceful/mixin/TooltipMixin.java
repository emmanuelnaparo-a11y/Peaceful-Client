package peaceful.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipBackgroundRenderer;
import peaceful.Ui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.20 a 1.21.1: a dica é pintada por código. */
@Mixin(TooltipBackgroundRenderer.class)
public class TooltipMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private static void peaceful$tooltip(DrawContext ctx, int x, int y, int w, int h, int z, CallbackInfo ci) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, z);
        Ui.round(ctx, x - 4, y - 4, w + 8, h + 8, 8, 0xF0101112);
        Ui.outline(ctx, x - 3, y - 3, w + 6, h + 6, 7, 0x50FFFFFF);
        ctx.getMatrices().pop();
        ci.cancel();
    }
}
