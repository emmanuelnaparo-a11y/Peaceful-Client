package peaceful.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import peaceful.Visual;
import peaceful.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
abstract class InGameHudMixin {
    // The first 24 is the selection width. Leave the offhand sprite untouched.
    @org.spongepowered.asm.mixin.injection.ModifyConstant(method="renderHotbar",
        constant=@org.spongepowered.asm.mixin.injection.Constant(intValue=24, ordinal=0))
    private int peaceful$selectionWidth(int width) {
        return peaceful.Module.SMOOTHSLOT.active() ? 0 : width;
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
    private void peaceful$noscore(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (Module.NOSCORE.active() && !peaceful.Visual.tabHeld(Module.NOSCORE)) { ci.cancel(); return; }
        peaceful.HudMove.push(peaceful.Movable.SCORE, ctx);
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("RETURN"))
    private void peaceful$scoreend(CallbackInfo ci) {
        peaceful.HudMove.pop(peaceful.Movable.SCORE);
    }
    @Inject(method = "renderStatusEffectOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
    private void peaceful$noeffecticons(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (Module.NOEFFECTICONS.active() && !peaceful.Visual.tabHeld(Module.NOEFFECTICONS)) { ci.cancel(); return; }
        peaceful.HudMove.push(peaceful.Movable.EFFECTS, ctx);
    }

    @Inject(method = "renderStatusEffectOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("RETURN"))
    private void peaceful$effectsend(CallbackInfo ci) {
        peaceful.HudMove.pop(peaceful.Movable.EFFECTS);
    }

    @Inject(method = "renderCrosshair(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
    private void peaceful$crosshair(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        var mc = MinecraftClient.getInstance();
        if (!Module.CROSSHAIR.active() || mc.getDebugHud().shouldShowDebugHud()) return;
        if (mc.options.getPerspective().isFirstPerson() && mc.currentScreen == null) Visual.crosshair(ctx);
        ci.cancel();
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void peaceful$vignette(DrawContext ctx, Entity entity, CallbackInfo ci) {
        var world = MinecraftClient.getInstance().world;
        // perto da borda do mundo o aviso continua
        if (!Module.NOVIGNETTE.active() || world == null || Module.NOVIGNETTE.is("border") && entity != null && world.getWorldBorder().getDistanceInsideBorder(entity) < 16) return;
        RenderSystem.enableBlend();
        ci.cancel();
    }
}
