package peaceful.mixin;

import net.minecraft.client.render.item.ItemRenderer;
import peaceful.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 1.19.2 e 1.19.3 não têm a força do brilho: desliga o brilho na escolha da camada de desenho. */
@Mixin(ItemRenderer.class)
abstract class SemBrilhoMixin {
    @ModifyVariable(method = "getArmorGlintConsumer", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private static boolean peaceful$armor(boolean glint) { return glint && !Module.NOGLINT.active(); }

    @ModifyVariable(method = "getItemGlintConsumer", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private static boolean peaceful$item(boolean glint) { return glint && !Module.NOGLINT.active(); }

    @ModifyVariable(method = "getDirectItemGlintConsumer", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private static boolean peaceful$direct(boolean glint) { return glint && !Module.NOGLINT.active(); }
}
