package peaceful;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PlayerSkinWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public final class MainMenu extends Screen {
    public static final Identifier FUNDO = Identifier.of("peaceful", "textures/menu/fundo.png");
    private int logoW, logoH, top;
    private long opened;

    MainMenu() { super(Text.literal("Peaceful")); }

    @Override
    protected void init() {
        if (opened == 0) opened = System.currentTimeMillis();
        logoH = Math.max(60, Math.min(150, height - 180));
        logoW = logoH * 26 / 15;
        top = Math.max(4, (height - logoH - 170) / 2);
        int c = width / 2, y = top + logoH + 14, d = y + 118;
        addDrawableChild(new Tile(c - 176, y, 170, 96, "Um jogador", "Seus mundos", "jogo", 0, () -> client.setScreen(new SelectWorldScreen(this))));
        addDrawableChild(new Tile(c + 6, y, 170, 96, "Multijogador", "Servidores", "players", 1, () -> client.setScreen(new Servers(this))));
        addDrawableChild(new Tile(c - 110, d, 36, 36, "Peaceful Client", null, "hud", 2, () -> client.setScreen(new ClickGui())));
        addDrawableChild(new Tile(c - 64, d, 36, 36, "Opções", null, "gear", 3, () -> client.setScreen(new OptionsScreen(this, client.options))));
        addDrawableChild(new Tile(c - 18, d, 36, 36, "Amigos", null, "players", 4, () -> client.setScreen(new FriendsScreen(this))));
        addDrawableChild(new Tile(c + 28, d, 36, 36, "Discord", null, "server", 4, () -> Util.getOperatingSystem().open("https://discord.gg/gKCuTuwNNN")));
        addDrawableChild(new Tile(c + 74, d, 36, 36, "Sair", null, "close", 5, () -> client.scheduleStop()));
        if (width >= 540) // boneco com a skin do jogador; arraste para girar
            addDrawableChild(new PlayerSkinWidget(85, 140, client.getEntityModelLoader(),
                    () -> client.getSkinProvider().getSkinTextures(client.getGameProfile()))).setPosition(c + 184, y);
    }

    /** 0 a 1 depois de um atraso, com leve quique no fim. */
    private float enter(int delayMs) {
        float p = Math.max(0, Math.min(1, (System.currentTimeMillis() - opened - delayMs) / 450f)) - 1;
        return 1 + p * p * (2.6f * p + 1.6f);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        double t = System.currentTimeMillis() % 100000 / 1000.0;
        int lx = width / 2 - logoW / 2, ly = top + (int) Math.round(Math.sin(t * 1.4) * 2);
        RenderSystem.enableBlend();
        ctx.drawTexture(Ui.menu("logo"), lx, ly, logoW, logoH, 0, 0, 520, 300, 520, 300);
        float cy = ly + logoH / 3f, r = logoH * .307f;
        for (int i = 0; i < 14; i++) {
            double a = t * 1.6 - i * .07;
            int px = (int) Math.round(width / 2 + Math.cos(a) * r), py = (int) Math.round(cy + Math.sin(a) * r);
            Ui.round(ctx, px - 1, py - 1, 2, 2, 1, (255 - i * 18) << 24 | 0xFFFFFF);
        }
        Ui.pill(ctx, "btn", width / 2 - 123, top + logoH + 127, 246, 46, Math.min(1, enter(200)));
        for (var child : children()) if (child instanceof ClickableWidget w) w.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(client.getSession().getUsername() + (Online.count > 0 ? "  ·  " + Online.count + " online" : "")).setStyle(Style.EMPTY.withFont(Identifier.of("peaceful", "medium"))), width / 2, height - 12, 0xFF9A9CA0);
        float escuro = 1 - (net.minecraft.util.Util.getMeasuringTimeMs() - Theme.introFim) / 500f;
        if (escuro > 0) ctx.fill(0, 0, width, height, (int) (Math.min(1, escuro) * 255) << 24 | 0x08090A);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    public void tick() {
        if (NewsScreen.pending()) client.setScreen(new NewsScreen(this));
    }

    private final class Tile extends PressableWidget {
        private final String sub, icon;
        private final int order;
        private final Runnable action;
        private float fade;

        Tile(int x, int y, int w, int h, String label, String sub, String icon, int order, Runnable action) {
            super(x, y, w, h, Text.literal(Lang.t(label)).setStyle(Style.EMPTY.withFont(Identifier.of("peaceful", "semi"))));
            this.sub = sub == null ? null : Lang.t(sub); this.icon = icon; this.order = order; this.action = action;
        }

        @Override
        public void onPress() { action.run(); }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) { appendDefaultNarrations(builder); }

        private void texture(DrawContext ctx, Identifier id, int x, int y, int w, int h, float shade, float alpha) {
            RenderSystem.enableBlend();
            ctx.setShaderColor(shade, shade, shade, alpha);
            ctx.drawTexture(id, x, y, w, h, 0, 0, 96, 96, 96, 96);
            ctx.setShaderColor(1, 1, 1, 1);
        }

        @Override
        protected void renderWidget(DrawContext ctx, int mx, int my, float delta) {
            fade += ((isHovered() || isFocused() ? 1 : 0) - fade) * Math.min(1, delta * .5f);
            float in = enter(order * 70);
            if (in <= 0) return;
            int x = getX(), y = getY(), w = width, h = height;
            boolean big = sub != null;
            String base = big ? "card" : "orb";
            ctx.getMatrices().push();
            ctx.getMatrices().translate(0, (1 - in) * 40 - fade * 3, 0);
            int g = big ? 8 : 8;
            texture(ctx, Ui.menu(base + "_glow"), x - g, y - g, w + g * 2, h + g * 2, 1, fade * .8f);
            texture(ctx, Ui.menu(base), x, y, w, h, 1, Math.min(1, in));
            texture(ctx, Ui.menu(base + "_on"), x, y, w, h, 1, fade);
            float shade = fade > .5f ? .08f : 1;
            int s = (big ? 30 : 14) + Math.round(fade * (big ? 4 : 2));
            texture(ctx, Identifier.of("peaceful", "textures/gui/" + icon + ".png"), x + (w - s) / 2, y + (big ? 34 - s / 2 : (h - s) / 2), s, s, shade, 1);
            var font = MainMenu.this.textRenderer;
            int color = fade > .5f ? 0x101114 : 0xF4F4F4;
            if (big) {
                ctx.drawText(font, getMessage(), x + (w - font.getWidth(getMessage())) / 2, y + 58, 0xFF000000 | color, false);
                ctx.drawText(font, sub, x + (w - font.getWidth(sub)) / 2, y + 74, fade > .5f ? 0xFF505258 : 0xFF9A9CA0, false);
                int line = Math.round(fade * 40);
                Ui.round(ctx, x + w / 2 - line / 2, y + h - 8, line / 2 * 2, 2, 1, 0xFF101114);
            } else if (fade > .05f) {
                ctx.drawCenteredTextWithShadow(font, getMessage(), x + w / 2, y + h + 8, (int) (fade * 251) + 4 << 24 | 0xF4F4F4);
            }
            ctx.getMatrices().pop();
        }
    }
}
