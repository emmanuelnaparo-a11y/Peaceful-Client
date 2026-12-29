package peaceful.mixin;

import net.minecraft.client.gui.DrawContext;
import peaceful.Bloco;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawContext.class)
public class BlocoFillMixin {
    @Inject(method = "fill(IIIII)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void peaceful$fill(int x1, int y1, int x2, int y2, int color, CallbackInfo ci) {
        if (Bloco.fill((DrawContext) (Object) this, x1, y1, x2, y2, color)) ci.cancel();
    }
}
