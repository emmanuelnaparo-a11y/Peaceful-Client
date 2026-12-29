package peaceful.mixin;

import net.minecraft.client.gui.hud.InGameHud;
import peaceful.Bloco;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class PlacarBlocoMixin {
    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), require = 0)
    private void peaceful$begin(CallbackInfo ci) { Bloco.PLACAR.begin(); }

    @Inject(method = "renderScoreboardSidebar", at = @At("RETURN"), require = 0)
    private void peaceful$end(CallbackInfo ci) { Bloco.PLACAR.end(); }
}
