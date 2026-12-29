package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.MainMenu;
import peaceful.Module;

/** Fora do mundo, todas as telas usam o mesmo fundo. */
@Mixin(Screen.class)
public class MenuBgMixin {
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void peaceful$bg(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        if (Module.MENUS.active() && MinecraftClient.getInstance().world != null
                && (Object) this instanceof net.minecraft.client.gui.screen.GameMenuScreen) {
            peaceful.PauseMenu.background(ctx, (Screen) (Object) this);
            ci.cancel();
            return;
        }
        if (!Module.MENUS.active() || MinecraftClient.getInstance().world != null) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        ctx.drawTexture(MainMenu.FUNDO, 0, 0, w, h, 0, 0, 960, 540, 960, 540);
        ci.cancel();
    }
}
