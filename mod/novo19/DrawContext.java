package peaceful;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** A 1.19.x não tem DrawContext: os mesmos métodos sobre MatrixStack. */
public class DrawContext {
    private final MatrixStack m;
    public DrawContext(MatrixStack m) { this.m = m; }
    public MatrixStack getMatrices() { return m; }
    public int getScaledWindowWidth() { return MinecraftClient.getInstance().getWindow().getScaledWidth(); }
    public int getScaledWindowHeight() { return MinecraftClient.getInstance().getWindow().getScaledHeight(); }
    public void fill(int x1, int y1, int x2, int y2, int color) { DrawableHelper.fill(m, x1, y1, x2, y2, color); }
    public void drawBorder(int x, int y, int w, int h, int color) {
        fill(x, y, x + w, y + 1, color); fill(x, y + h - 1, x + w, y + h, color);
        fill(x, y + 1, x + 1, y + h - 1, color); fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }
    public void enableScissor(int x1, int y1, int x2, int y2) { DrawableHelper.enableScissor(x1, y1, x2, y2); }
    public void disableScissor() { DrawableHelper.disableScissor(); }
    public void setShaderColor(float r, float g, float b, float a) { RenderSystem.setShaderColor(r, g, b, a); }
    public void draw() {}
    public void draw(Runnable r) { r.run(); }

    public void drawText(TextRenderer f, OrderedText t, int x, int y, int color, boolean shadow) {
        if (shadow) f.drawWithShadow(m, t, x, y, color); else f.draw(m, t, x, y, color);
    }
    public void drawText(TextRenderer f, Text t, int x, int y, int color, boolean shadow) { drawText(f, t.asOrderedText(), x, y, color, shadow); }
    public void drawText(TextRenderer f, String t, int x, int y, int color, boolean shadow) { drawText(f, Text.literal(t), x, y, color, shadow); }
    public void drawTextWithShadow(TextRenderer f, Text t, int x, int y, int color) { drawText(f, t, x, y, color, true); }
    public void drawTextWithShadow(TextRenderer f, String t, int x, int y, int color) { drawText(f, t, x, y, color, true); }
    public void drawCenteredTextWithShadow(TextRenderer f, Text t, int x, int y, int color) { drawText(f, t, x - f.getWidth(t) / 2, y, color, true); }
    public void drawCenteredTextWithShadow(TextRenderer f, String t, int x, int y, int color) { drawText(f, t, x - f.getWidth(t) / 2, y, color, true); }

    public void drawTexture(Identifier id, int x, int y, int w, int h, float u, float v, int rw, int rh, int tw, int th) {
        RenderSystem.setShaderTexture(0, id);
        DrawableHelper.drawTexture(m, x, y, w, h, u, v, rw, rh, tw, th);
    }
    public void drawTexture(Identifier id, int x, int y, float u, float v, int w, int h, int tw, int th) {
        drawTexture(id, x, y, w, h, u, v, w, h, tw, th);
    }
    public void drawItem(ItemStack stack, int x, int y) {
        MinecraftClient.getInstance().getItemRenderer().renderInGuiWithOverrides(stack, x, y);
    }
}
