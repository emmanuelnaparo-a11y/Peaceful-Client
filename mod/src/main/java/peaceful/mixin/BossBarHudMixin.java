package peaceful.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import peaceful.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
abstract class BossBarHudMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("HEAD"), cancellable = true)
    private void peaceful$nobossbar(DrawContext ctx, CallbackInfo ci) {
        if (Module.NOBOSSBAR.active() && !peaceful.Visual.tabHeld(Module.NOBOSSBAR)) { ci.cancel(); return; }
        peaceful.HudMove.push(peaceful.Movable.BOSS, ctx);
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("RETURN"))
    private void peaceful$bossend(CallbackInfo ci) {
        peaceful.HudMove.pop(peaceful.Movable.BOSS);
    }
}
