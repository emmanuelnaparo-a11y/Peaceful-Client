package peaceful.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.Module;
import peaceful.Ui;

import java.util.HashMap;

/** Listas: cartões para mundos, servidores, idiomas e pacotes; barra de rolagem fina. */
@Mixin(EntryListWidget.class)
public class MenuListMixin {
    @Unique private final HashMap<Integer, Float> peaceful$hover = new HashMap<>();

    @Inject(method = "drawMenuListBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void peaceful$noBg(DrawContext ctx, CallbackInfo ci) { if (Module.MENUS.active()) ci.cancel(); }

    @Inject(method = "drawHeaderAndFooterSeparators", at = @At("HEAD"), cancellable = true, require = 0)
    private void peaceful$noLines(DrawContext ctx, CallbackInfo ci) { if (Module.MENUS.active()) ci.cancel(); }

    @Inject(method = "renderEntry", at = @At("HEAD"), require = 0)
    private void peaceful$card(DrawContext ctx, int mx, int my, float delta, int index, int x, int y, int w, int h, CallbackInfo ci) {
        if (!Module.MENUS.active() || !((Object) this instanceof AlwaysSelectedEntryListWidget<?>)) return;
        boolean over = mx >= x && mx < x + w && my >= y && my < y + h;
        float v = peaceful$hover.getOrDefault(index, 0f);
        v += ((over ? 1 : 0) - v) * Math.min(1, delta * .5f);
        peaceful$hover.put(index, v);
        Ui.round(ctx, x - 3, y - 1, w + 2, h + 2, 6, (int) (0x78 + v * 0x40) << 24 | 0x101114);
        if (v > .05f) peaceful.Ui.round(ctx, x - 3, y + 5, 2, h - 10, 1, (int) (v * 255) << 24 | 0xFFFFFF);
    }

    @Inject(method = "drawSelectionHighlight", at = @At("HEAD"), cancellable = true, require = 0)
    private void peaceful$selected(DrawContext ctx, int y, int w, int h, int border, int fill, CallbackInfo ci) {
        if (!Module.MENUS.active()) return;
        var list = (EntryListWidget<?>) (Object) this;
        int x = list.getX() + (list.getWidth() - w) / 2;
        Ui.round(ctx, x - 2, y - 3, w + 4, h + 6, 7, 0xE6F4F4F4);
        Ui.round(ctx, x - 1, y - 2, w + 2, h + 4, 6, 0xF022242A);
        ci.cancel();
    }

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V"), require = 0)
    private void peaceful$scroll(DrawContext ctx, Identifier texture, int x, int y, int w, int h) {
        if (!Module.MENUS.active()) ctx.drawGuiTexture(texture, x, y, w, h);
        else if (texture.getPath().contains("background")) Ui.round(ctx, x + 1, y, 3, h, 1, 0x30FFFFFF);
        else Ui.round(ctx, x + 1, y, 3, h, 1, 0xFFF4F4F4);
    }
}
