package peaceful.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import peaceful.Module;
import peaceful.Ui;

/** Caixas de texto de vidro; borda branca quando em foco. */
@Mixin(TextFieldWidget.class)
public class MenuTextFieldMixin {
    @Redirect(method = "renderWidget", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V"), require = 0)
    private void peaceful$box(DrawContext ctx, Identifier texture, int x, int y, int w, int h) {
        if (!Module.MENUS.active()) { ctx.drawGuiTexture(texture, x, y, w, h); return; }
        boolean focus = ((TextFieldWidget) (Object) this).isFocused();
        Ui.round(ctx, x, y, w, h, 6, focus ? 0xFFF4F4F4 : 0x50FFFFFF);
        Ui.round(ctx, x + 1, y + 1, w - 2, h - 2, 5, 0xE6101114);
    }
}
