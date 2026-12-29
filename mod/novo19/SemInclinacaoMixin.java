package peaceful.mixin;

import net.minecraft.client.render.GameRenderer;
import peaceful.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** 1.19.2 e 1.19.3 não têm a opção de inclinação: muda os 14 graus do próprio jogo. A queda ao morrer continua. */
@Mixin(GameRenderer.class)
abstract class SemInclinacaoMixin {
    @ModifyConstant(method = "bobViewWhenHurt", constant = @Constant(floatValue = 14.0f), require = 0)
    private float peaceful$tilt(float graus) {
        return Module.NOTILT.active() ? graus * Module.NOTILT.number("n") / 100f : graus;
    }
}
