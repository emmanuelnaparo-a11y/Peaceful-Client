package peaceful.mixin;

import net.minecraft.client.option.GameOptions;
import peaceful.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameOptions.class)
abstract class TextBgMixin {
    // só a versão com valor padrão (nomes e letreiros); o chat lê a opção direto
    @Inject(method = "getTextBackgroundOpacity(F)F", at = @At("HEAD"), cancellable = true)
    private void peaceful$noTextBg(float fallback, CallbackInfoReturnable<Float> cir) {
        if (Module.NOTEXTBG.active()) cir.setReturnValue(0f);
    }
}
