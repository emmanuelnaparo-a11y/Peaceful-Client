package peaceful;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public final class Ui {
    public static Identifier menu(String n) { return Identifier.of("peaceful", "textures/menu/" + n + ".png"); }

    /** Texto na fonte suave do mod. */
    public static Text text(String s) { return Text.literal(Lang.t(s)).setStyle(Style.EMPTY.withFont(Identifier.of("peaceful", "medium"))); }

    /** Retângulo de cantos redondos, suavizado nos pixels reais da tela. */
    public static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        smooth(ctx, x, y, w, h, r, color, false, 1);
    }

    /** Contorno de 1 px da interface, com os mesmos cantos. */
    public static void outline(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        smooth(ctx, x, y, w, h, r, color, true, 1);
    }

    private static final Identifier MASK = menu("curvas");

    /** Máscaras com bordas suaves. Uma textura para tamanhos frequentes e fatias para os demais. */
    static void smooth(DrawContext ctx, int x, int y, int w, int h, int radius, int color, boolean ring, int s) {
        if ((color >>> 24)==0 || w<1 || h<1) return;
        color = Theme.tint(color);
        int r = Math.min(radius, Math.min(w,h)/2);
        if (r<1) { ctx.fill(x,y,x+w,y+h,color); return; }
        int uv=Curvas.uv(w,h,radius,ring);
        RenderSystem.enableBlend();
        ctx.setShaderColor((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);
        if (uv>=0) {
            ctx.drawTexture(MASK,x,y,w,h,uv>>12,uv&4095,w*3,h*3,2048,2048);
        } else {
            int k=Math.min(20,r);
            uv=Curvas.uv(2*k+1,2*k+1,k,ring);
            int u=uv>>12,v=uv&4095,b=k*3,dx=w-2*r,dy=h-2*r;
            for(int i=0;i<3;i++) {
                if(i==1 && dx==0) continue;
                int left=i==0?x:i==1?x+r:x+w-r,tw=i==1?dx:r;
                int tu=i==0?u:i==1?u+b:u+b+3,sw=i==1?3:b;
                if(dy==0 && h==2*r && r==k) {
                    ctx.drawTexture(MASK,left,y,tw,r,tu,v,sw,b,2048,2048);
                    ctx.drawTexture(MASK,left,y+r,tw,r,tu,v+b+3,sw,b,2048,2048);
                    continue;
                }
                ctx.drawTexture(MASK,left,y,tw,r,tu,v,sw,b,2048,2048);
                if(dy>0 && (!ring || i!=1)) ctx.drawTexture(MASK,left,y+r,tw,dy,tu,v+b,sw,3,2048,2048);
                ctx.drawTexture(MASK,left,y+h-r,tw,r,tu,v+b+3,sw,b,2048,2048);
            }
        }
        ctx.setShaderColor(1,1,1,1);
    }

    /** Retângulo com os cantos redondos só em cima e/ou embaixo, para blocos empilhados. */
    static void roundEnds(DrawContext ctx, int x, int y, int w, int h, int radius, int color, boolean top, boolean bottom) {
        if ((color >>> 24) == 0) return;
        color = Theme.tint(color);
        int r = Math.min(Math.min(radius, w / 2), top && bottom ? h / 2 : h);
        int uv = r < 1 ? -1 : Curvas.uv(2 * r + 1, 2 * r + 1, r, false);
        if (uv < 0) { ctx.fill(x, y, x + w, y + h, color); return; }
        int up = top ? r : 0, down = bottom ? r : 0;
        if (h > up + down) ctx.fill(x, y + up, x + w, y + h - down, color);
        if (top) ctx.fill(x + r, y, x + w - r, y + r, color);
        if (bottom) ctx.fill(x + r, y + h - r, x + w - r, y + h, color);
        int u = uv >> 12, v = uv & 4095, b = r * 3;
        RenderSystem.enableBlend();
        ctx.setShaderColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
        if (top) {
            ctx.drawTexture(MASK, x, y, r, r, u, v, b, b, 2048, 2048);
            ctx.drawTexture(MASK, x + w - r, y, r, r, u + b + 3, v, b, b, 2048, 2048);
        }
        if (bottom) {
            ctx.drawTexture(MASK, x, y + h - r, r, r, u, v + b + 3, b, b, 2048, 2048);
            ctx.drawTexture(MASK, x + w - r, y + h - r, r, r, u + b + 3, v + b + 3, b, b, 2048, 2048);
        }
        ctx.setShaderColor(1, 1, 1, 1);
    }

    /** Cápsula em 3 partes, para servir a qualquer largura. */
    public static void pill(DrawContext ctx, String n, int x, int y, int w, int h, float alpha) {
        if (alpha <= .01f) return;
        int c = Math.min(h / 2, w / 2);
        Identifier t = menu(n);
        RenderSystem.enableBlend();
        int tone = Theme.tint(0xFFFFFFFF);
        ctx.setShaderColor((tone >> 16 & 255) / 255f, (tone >> 8 & 255) / 255f, (tone & 255) / 255f, alpha);
        ctx.drawTexture(t, x, y, c, h, 0, 0, 32, 64, 128, 64);
        ctx.drawTexture(t, x + c, y, w - 2 * c, h, 32, 0, 64, 64, 128, 64);
        ctx.drawTexture(t, x + w - c, y, c, h, 96, 0, 32, 64, 128, 64);
        ctx.setShaderColor(1, 1, 1, 1);
    }
}
