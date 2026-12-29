package peaceful.mixin;

import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import peaceful.DrawContext;
import peaceful.Module;
import peaceful.Ui;

/** Caixas de texto de vidro na 1.19. */
@Mixin(TextFieldWidget.class)
public class MenuTextFieldMixin {
    @Redirect(method = "renderButton", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/widget/TextFieldWidget;fill(Lnet/minecraft/client/util/math/MatrixStack;IIIII)V"))
    private void peaceful$box(MatrixStack m, int x1, int y1, int x2, int y2, int color) {
        boolean borda = color == -1 || color == 0xFFA0A0A0;
        if (!Module.MENUS.active() || !borda && color != 0xFF000000) { DrawableHelper.fill(m, x1, y1, x2, y2, color); return; }
        var ctx = new DrawContext(m);
        if (borda) Ui.round(ctx, x1, y1, x2 - x1, y2 - y1, 6, color == -1 ? 0xFFF4F4F4 : 0x50FFFFFF);
        else Ui.round(ctx, x1, y1, x2 - x1, y2 - y1, 5, 0xE6101114);
    }
}
