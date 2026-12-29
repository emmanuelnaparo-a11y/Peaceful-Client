package peaceful.mixin;

import java.util.HashMap;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import peaceful.DrawContext;
import peaceful.Module;
import peaceful.Ui;

/** Listas na 1.19: cartões e barra de rolagem fina. */
@Mixin(EntryListWidget.class)
public abstract class MenuListMixin {
    @Shadow private boolean renderBackground, renderHorizontalShadows;
    @Shadow protected int left, width, top, bottom;
    @Shadow public abstract int getMaxScroll();
    @Shadow public abstract double getScrollAmount();
    @Shadow protected abstract int getScrollbarPositionX();
    @Shadow protected abstract int getMaxPosition();
    @Unique private final HashMap<Integer, Float> peaceful$hover = new HashMap<>();

    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void peaceful$noDirt(MatrixStack m, int mx, int my, float delta, CallbackInfo ci) {
        if (Module.MENUS.active()) renderBackground = renderHorizontalShadows = false;
    }

    /** A barra do jogo não usa fill: a fina vai por cima. */
    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void peaceful$scroll(MatrixStack m, int mx, int my, float delta, CallbackInfo ci) {
        int max = getMaxScroll();
        if (!Module.MENUS.active() || max <= 0) return;
        int x = getScrollbarPositionX(), h = bottom - top;
        int th = Math.max(32, Math.min(h - 8, h * h / getMaxPosition()));
        int y = top + (int) getScrollAmount() * (h - th) / max;
        var ctx = new DrawContext(m);
        Ui.round(ctx, x, top, 6, h, 3, 0xF0101114);
        Ui.round(ctx, x + 1, y, 3, th, 1, 0xFFF4F4F4);
    }

    @Inject(method = "renderEntry", at = @At("HEAD"), require = 0)
    private void peaceful$card(MatrixStack m, int mx, int my, float delta, int index, int x, int y, int w, int h, CallbackInfo ci) {
        if (!Module.MENUS.active() || !((Object) this instanceof AlwaysSelectedEntryListWidget<?>)) return;
        var ctx = new DrawContext(m);
        boolean over = mx >= x && mx < x + w && my >= y && my < y + h;
        float v = peaceful$hover.getOrDefault(index, 0f);
        v += ((over ? 1 : 0) - v) * Math.min(1, delta * .5f);
        peaceful$hover.put(index, v);
        Ui.round(ctx, x - 3, y - 1, w + 2, h + 2, 6, (int) (0x78 + v * 0x40) << 24 | 0x101114);
        if (v > .05f) Ui.round(ctx, x - 3, y + 5, 2, h - 10, 1, (int) (v * 255) << 24 | 0xFFFFFF);
    }

    @Inject(method = "drawSelectionHighlight", at = @At("HEAD"), cancellable = true, require = 0)
    private void peaceful$selected(MatrixStack m, int y, int w, int h, int border, int fill, CallbackInfo ci) {
        if (!Module.MENUS.active()) return;
        var ctx = new DrawContext(m);
        int x = left + (width - w) / 2;
        Ui.round(ctx, x - 2, y - 3, w + 4, h + 6, 7, 0xE6F4F4F4);
        Ui.round(ctx, x - 1, y - 2, w + 2, h + 4, 6, 0xF022242A);
        ci.cancel();
    }
}
