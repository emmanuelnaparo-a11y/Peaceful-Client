package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.Module;

@Mixin(PressableWidget.class)
public class MenuButtonMixin {
    @Unique private float peaceful$fade;

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void peaceful$draw(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        if (!Module.MENUS.active()) return;
        var b = (PressableWidget) (Object) this;
        peaceful$fade += ((b.active && (b.isHovered() || b.isFocused()) ? 1 : 0) - peaceful$fade) * Math.min(1, delta * .5f);
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, -peaceful$fade, 0);
        int r = h / 2;
        peaceful.Ui.round(ctx, x, y, w, h, r, b.active ? 0xD8121416 : 0x80121416);
        peaceful.Ui.round(ctx, x, y, w, h, r, (int) (peaceful$fade * 255) << 24 | 0xF4F4F4);
        peaceful.Ui.outline(ctx, x, y, w, h, r, 0x34FFFFFF);
        if (w >= 200) ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, "›", x + w - 20 + (int) (peaceful$fade * 5), y + (h - 8) / 2, peaceful$fade > .5f ? 0x101114 : 0x8A8C90);
        int text = !b.active ? 0xFF6A6C70 : peaceful$fade > .5f ? 0xFF101114 : 0xFFF4F4F4;
        b.drawMessage(ctx, MinecraftClient.getInstance().textRenderer, text);
        ctx.getMatrices().pop();
        ci.cancel();
    }
}
