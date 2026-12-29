package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import peaceful.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
abstract class OverlayMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void peaceful$fireDown(MinecraftClient mc, MatrixStack matrices, CallbackInfo ci) {
        matrices.push();
        if (peaceful.Visual.fireDrop() != 0) matrices.translate(0, -peaceful.Visual.fireDrop(), 0);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void peaceful$fireUp(MinecraftClient mc, MatrixStack matrices, CallbackInfo ci) { matrices.pop(); }
}
