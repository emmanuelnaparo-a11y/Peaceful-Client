package peaceful.mixin;

import peaceful.PopTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.render.GameRenderer.class)
abstract class PopMixin {
    // O item usa uma MatrixStack própria. O DrawContext não controla o modelo.
    @Inject(method="renderFloatingItem", at=@At("HEAD"), cancellable=true)
    private void peaceful$hide(CallbackInfo ci) {
        if (PopTweaks.hidden()) ci.cancel();
    }

    @ModifyArgs(method="renderFloatingItem", at=@At(value="INVOKE", ordinal=0,
            target="Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"), require=1)
    private void peaceful$size(Args args) {
        float factor = PopTweaks.scale();
        if (factor == 1f) return;
        // Mantém a inversão de Y e a curva de crescimento do próprio jogo.
        for (int axis=0; axis<3; axis++) {
            float original = args.get(axis);
            args.set(axis, original * factor);
        }
    }

    @Unique private static double peaceful$offset(double value, int size, int direction) {
        double center = size / 2.0;
        return center + (value - center) * PopTweaks.scale() + direction * center * .6;
    }

    @ModifyArgs(method="renderFloatingItem", at=@At(value="INVOKE", ordinal=0,
            target="Lnet/minecraft/client/util/math/MatrixStack;translate(DDD)V"), require=0)
    private void peaceful$placeD(Args args) {
        if (PopTweaks.unchanged()) return;
        var win = net.minecraft.client.MinecraftClient.getInstance().getWindow();
        double x=args.get(0), y=args.get(1);
        args.set(0, peaceful$offset(x, win.getScaledWidth(), PopTweaks.side()));
        args.set(1, peaceful$offset(y, win.getScaledHeight(), PopTweaks.down()));
    }

    @ModifyArgs(method="renderFloatingItem", at=@At(value="INVOKE", ordinal=0,
            target="Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V"), require=0)
    private void peaceful$placeF(Args args) {
        if (PopTweaks.unchanged()) return;
        var win = net.minecraft.client.MinecraftClient.getInstance().getWindow();
        float x=args.get(0), y=args.get(1);
        args.set(0, (float)peaceful$offset(x, win.getScaledWidth(), PopTweaks.side()));
        args.set(1, (float)peaceful$offset(y, win.getScaledHeight(), PopTweaks.down()));
    }
}
