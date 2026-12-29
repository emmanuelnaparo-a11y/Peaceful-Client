package peaceful.mixin;

import net.minecraft.client.gui.hud.PlayerListHud;
import peaceful.Bloco;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerListHud.class)
public class TabBlocoMixin {
    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void peaceful$begin(CallbackInfo ci) { Bloco.TAB.begin(); }

    @Inject(method = "render", at = @At("RETURN"), require = 0)
    private void peaceful$end(CallbackInfo ci) { Bloco.TAB.end(); }
}
