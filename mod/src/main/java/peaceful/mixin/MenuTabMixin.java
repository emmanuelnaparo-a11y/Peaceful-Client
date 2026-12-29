package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TabButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.Module;

/** Abas de Criar mundo em pílulas, com a selecionada em branco. */
@Mixin(TabButtonWidget.class)
public class MenuTabMixin {
    @Unique private float peaceful$fade;

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void peaceful$draw(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        if (!Module.MENUS.active()) return;
        var tab = (TabButtonWidget) (Object) this;
        boolean on = tab.isCurrentTab();
        float target = on ? 1 : tab.isHovered() || tab.isFocused() ? .3f : 0;
        peaceful$fade += (target - peaceful$fade) * Math.min(1, delta * .5f);
        int x = tab.getX() + 2, y = tab.getY() + 2, w = tab.getWidth() - 4, h = tab.getHeight() - 4;
        peaceful.Ui.round(ctx, x, y, w, h, h / 2, 0xD8121416);
        peaceful.Ui.round(ctx, x, y, w, h, h / 2, (int) (peaceful$fade * 255) << 24 | 0xF4F4F4);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, tab.getMessage(),
                x + w / 2, y + (h - 8) / 2, peaceful$fade > .5f ? 0xFF101114 : 0xFFF4F4F4);
        ci.cancel();
    }
}
