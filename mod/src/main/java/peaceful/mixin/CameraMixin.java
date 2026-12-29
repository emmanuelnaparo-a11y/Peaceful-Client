package peaceful.mixin;

import net.minecraft.client.render.Camera;
import peaceful.Game;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Camera.class)
abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V", ordinal = 0))
    private void peaceful$freelook(Camera camera, float yaw, float pitch) {
        setRotation(Game.looking ? Game.lookYaw : yaw, Game.looking ? Game.lookPitch : pitch);
    }
}
