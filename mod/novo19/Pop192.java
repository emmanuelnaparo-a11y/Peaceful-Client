package peaceful.mixin;

import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.PopTweaks;

@Mixin(net.minecraft.client.render.GameRenderer.class)
abstract class PopMixin {
    @Inject(method="renderFloatingItem(IIF)V", at=@At("HEAD"), cancellable=true, require=1)
    private void peaceful$hide(int width, int height, float tick, CallbackInfo ci) {
        if (PopTweaks.hidden()) ci.cancel();
    }

    @Redirect(method="renderFloatingItem(IIF)V", require=1,
        at=@At(value="INVOKE", target="Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"))
    private void peaceful$scale(MatrixStack stack, float x, float y, float z) {
        float factor = PopTweaks.scale();
        stack.scale(x * factor, y * factor, z * factor);
    }

    @Redirect(method="renderFloatingItem(IIF)V", require=1,
        at=@At(value="INVOKE", target="Lnet/minecraft/client/util/math/MatrixStack;translate(DDD)V"))
    private void peaceful$move(MatrixStack stack, double x, double y, double z, int width, int height, float tick) {
        double cx = width / 2, cy = height / 2;
        double size = PopTweaks.scale();
        stack.translate(cx + (x-cx)*size + width*.3*PopTweaks.side(),
                        cy + (y-cy)*size + height*.3*PopTweaks.down(), z);
    }
}
