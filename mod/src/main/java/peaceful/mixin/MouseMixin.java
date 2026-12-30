package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import peaceful.Game;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
abstract class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable=true)
    private void peaceful$click(long window, int button, int action, int mods, CallbackInfo ci) {
        var mc = MinecraftClient.getInstance();
        if(action==1 && window==mc.getWindow().getHandle() && peaceful.Media.click(button)){ci.cancel();return;}
        if (action == 1 && window == mc.getWindow().getHandle() && mc.currentScreen == null) Game.click(button);
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void peaceful$zoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (!Game.zooming || vertical == 0) return;
        Game.zoomLevel = Math.max(2, Math.min(16, Game.zoomLevel + (int) Math.signum(vertical)));
        ci.cancel();
    }
}
