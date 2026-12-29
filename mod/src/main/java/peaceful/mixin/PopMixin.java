package peaceful.mixin;

import peaceful.PopTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.render.GameRenderer.class)
abstract class PopMixin {
    @Unique private boolean peaceful$moved;

    @Inject(method = "renderFloatingItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void peaceful$popStart(net.minecraft.client.gui.DrawContext ctx, float delta, CallbackInfo ci) {
        if (PopTweaks.hidden()) { ci.cancel(); return; }
        float s = PopTweaks.scale(), cx = ctx.getScaledWindowWidth() / 2f, cy = ctx.getScaledWindowHeight() / 2f;
        if (s == 1 && PopTweaks.side() == 0 && PopTweaks.down() == 0) return;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx * (1 + .6f * PopTweaks.side()), cy * (1 + .6f * PopTweaks.down()), 0);
        ctx.getMatrices().scale(s, s, 1);
        ctx.getMatrices().translate(-cx, -cy, 0);
        peaceful$moved = true;
    }

    @Inject(method = "renderFloatingItem", at = @At("RETURN"), require = 0)
    private void peaceful$popEnd(net.minecraft.client.gui.DrawContext ctx, float delta, CallbackInfo ci) {
        if (!peaceful$moved) return;
        peaceful$moved = false;
        ctx.getMatrices().pop();
    }
}
