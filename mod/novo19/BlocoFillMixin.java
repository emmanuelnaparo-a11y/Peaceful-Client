package peaceful.mixin;

import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import peaceful.Bloco;
import peaceful.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawableHelper.class)
public class BlocoFillMixin {
    @Inject(method = "fill(Lnet/minecraft/client/util/math/MatrixStack;IIIII)V", at = @At("HEAD"), cancellable = true, require = 0)
    private static void peaceful$fill(MatrixStack m, int x1, int y1, int x2, int y2, int color, CallbackInfo ci) {
        if (Bloco.fill(new DrawContext(m), x1, y1, x2, y2, color)) ci.cancel();
    }
}
