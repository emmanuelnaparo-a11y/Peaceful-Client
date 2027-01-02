package peaceful.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Destaque redondo do slot até a 1.21.1; da 1.21.2 em diante é textura. */
@Mixin(HandledScreen.class)
abstract class SlotMixin {
    @Inject(method = "drawSlotHighlight", at = @At("HEAD"), cancellable = true, require = 0)
    private static void peaceful$slot(DrawContext ctx, int x, int y, int z, CallbackInfo ci) {
        peaceful.Ui.round(ctx, x, y, 16, 16, 5, 0x80FFFFFF);
        ci.cancel();
    }
}
