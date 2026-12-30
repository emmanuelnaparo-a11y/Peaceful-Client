package peaceful;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.util.Identifier;
import java.time.LocalTime;

/** Moldura do menu de pausa: nome do client em cima e um resumo embaixo, medidos pelos botões da tela. */
public final class PauseMenu {
    static boolean titleHidden;
    private static long nextInfo;
    private static String summary;
    private static final java.time.format.DateTimeFormatter CLOCK = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
    private static Screen last;
    private static long opened;

    public static void background(DrawContext ctx, Screen screen) {
        var mc = MinecraftClient.getInstance();
        int width = ctx.getScaledWindowWidth(), height = ctx.getScaledWindowHeight();
        ctx.fill(0, 0, width, height, 0xA0000000);
        if (screen != last) { summary = null; last = screen; opened = System.currentTimeMillis(); }
        int left = width, top = height, right = 0, bottom = 0;
        for (ClickableWidget w : Screens.getButtons(screen)) {
            if (!(w instanceof PressableWidget) || !w.visible) continue;
            left = Math.min(left, w.getX());
            top = Math.min(top, w.getY());
            right = Math.max(right, w.getX() + w.getWidth());
            bottom = Math.max(bottom, w.getY() + w.getHeight());
        }
        if (right <= left) return;
        float in = Math.min(1, (System.currentTimeMillis() - opened) / 220f);
        int rise = Math.round((1 - in) * (1 - in) * 10);
        int x = left - 16, y = Math.max(2, top - 56), w = right - left + 32, h = bottom + 12 - y;
        Ui.round(ctx, x, y + 4, w, h, 18, 0x50000000);
        Ui.round(ctx, x, y, w, h, 18, 0xE60B0C0E);
        Ui.outline(ctx, x, y, w, h, 18, 0x38FFFFFF);

        String name = "P E A C E F U L";
        int nameWidth = mc.textRenderer.getWidth(Ui.text(name));
        int bx = width / 2 - (nameWidth + 28) / 2, by = top - 48 + rise;
        RenderSystem.enableBlend();
        ctx.drawTexture(Identifier.of("peaceful", "textures/gui/logo.png"), bx, by, 20, 20, 0, 0, 128, 128, 128, 128);
        ctx.drawText(mc.textRenderer, Ui.text(name), bx + 28, by + 6, 0xFFFFFFFF, false);
        if (titleHidden) center(ctx, "Menu do jogo", width / 2, top - 22, 0xFF8E9294);
        ctx.fill(width / 2 - 30, top - 8, width / 2 + 30, top - 7, 0x40FFFFFF);

        String where = mc.isInSingleplayer() ? "Um jogador"
                : mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "Multijogador";
        long now = System.nanoTime();
        if (summary == null || now - nextInfo >= 0) {
            int on = 0;
            for (Module module : Module.values()) if (module.on) on++;
            summary = mc.getSession().getUsername() + "  ·  " + Lang.t(where) + "  ·  "
                    + LocalTime.now().format(CLOCK) + "  ·  " + on + " módulos";
            nextInfo = now + 500000000L;
        }
        String info = Pulse.streamer() ? "Peaceful" : summary;
        int fw = mc.textRenderer.getWidth(Ui.text(info)) + 30, fx = width / 2 - fw / 2, fy = bottom + 20 - rise;
        if (fy + 18 > height) return;
        Ui.round(ctx, fx, fy, fw, 18, 9, 0xE60B0C0E);
        Ui.outline(ctx, fx, fy, fw, 18, 9, 0x30FFFFFF);
        Ui.round(ctx, fx + 8, fy + 6, 6, 6, 3, 0xFFF4F4F4);
        ctx.drawText(mc.textRenderer, Ui.text(info), fx + 20, fy + 5, 0xFFC9CCCD, false);
    }

    private static void center(DrawContext ctx, String s, int cx, int y, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.drawText(font, Ui.text(s), cx - font.getWidth(Ui.text(s)) / 2, y, color, false);
    }
}
