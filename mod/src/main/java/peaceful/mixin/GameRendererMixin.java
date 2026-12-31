package peaceful.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import peaceful.Game;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void peaceful$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (changingFov) cir.setReturnValue(cir.getReturnValue() * Game.zoomFactor());
    }

    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void peaceful$stretch(double fov, CallbackInfoReturnable<org.joml.Matrix4f> cir) {
        var window = net.minecraft.client.MinecraftClient.getInstance().getWindow();
        float k = peaceful.Visual.stretch(window.getFramebufferWidth(), window.getFramebufferHeight());
        if (k != 1) cir.getReturnValue().m00(cir.getReturnValue().m00() * k);
    }

    @Inject(method="renderHand",at=@At("HEAD"))
    private void peaceful$hands(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        peaceful.ItemEdge.begin();
    }

    @Inject(method = "renderWorld", at = @At("RETURN"))
    private void peaceful$saturation(net.minecraft.client.render.RenderTickCounter tick, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        peaceful.ItemEdge.finish();
        peaceful.World.saturate(tick.getTickDelta(false));
    }
}
