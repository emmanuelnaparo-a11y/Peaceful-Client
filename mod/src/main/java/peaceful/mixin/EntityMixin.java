package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import peaceful.Game;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
abstract class EntityMixin {
    @ModifyVariable(method = "changeLookDirection", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private double peaceful$slowX(double dx) { return peaceful$slow(dx); }

    @ModifyVariable(method = "changeLookDirection", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private double peaceful$slowY(double dy) { return peaceful$slow(dy); }

    private double peaceful$slow(double d) {
        boolean mine = (Object) this == MinecraftClient.getInstance().player;
        return mine && Game.zooming && Game.slowZoom() ? d / Game.zoomLevel : d;
    }

    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void peaceful$freelook(double dx, double dy, CallbackInfo ci) {
        if (!Game.looking || (Object) this != MinecraftClient.getInstance().player) return;
        Game.look(dx, dy);
        ci.cancel();
    }
}
