package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/** Guarda-roupa: palco à esquerda (arraste para girar), cards à direita e dock de categorias embaixo. */
final class Wardrobe extends Screen {
    private static final String[] GROUPS = {"Todas", "Espadas", "Picaretas", "Machados", "Arcos", "Favoritas"};
    private static final Identifier SEMI = Identifier.of("peaceful", "semi"), MEDIUM = Identifier.of("peaceful", "medium");
    private int group, x, y, vw, vh, scroll, frame;
    private float k = 1, shown, slide;
    private double drag;
    private boolean confirm;
    private String query = "", picked;
    private final long opened = Util.getMeasuringTimeMs();
    private final HashMap<String, Float> hover = new HashMap<>();

    Wardrobe() { super(Text.literal("Guarda-roupa")); }

    @Override
    protected void init() {
        k = (float) Math.min(1, 2.0 / client.getWindow().getScaleFactor());
        vw = Math.round(width / k); vh = Math.round(height / k);
        x = (vw - 400) / 2; y = (vh - 238) / 2;
        reconcile(false);
    }

    private List<Guarda.Weapon> visibleWeapons;
    private int visibleGroup=-1;
    private String visibleQuery;
    private List<Guarda.Weapon> list() {
        if (visibleWeapons!=null && visibleGroup==group && query.equals(visibleQuery)) return visibleWeapons;
        visibleQuery=query; visibleGroup=group;
        return visibleWeapons=Guarda.ALL.stream().filter(w -> group == 0 || (group == 5 ? Guarda.favorites.contains(w.id()) : group == 4 ? w.group() >= 5 : w.group() == group))
                .filter(w -> w.matches(query)).toList();
    }

    private final HashMap<String,Identifier[]> textures = new HashMap<>();
    private final java.util.ArrayList<Hit> hits = new java.util.ArrayList<>(16);
    private record Hit(String id,int left,int top) {}
    private float paintedScale=1;
    private int dockTop;
    private boolean saveFailed;

    private void reconcile(boolean resetScroll) {
        var results=list();
        hits.clear();
        confirm=false;
        if (resetScroll) { scroll=0; shown=0; }
        scroll=Math.min(scroll,Math.max(0,(results.size()+3)/4*61-174));
        if (results.stream().noneMatch(w -> w.id().equals(picked)))
            picked=results.isEmpty()?null:results.get(0).id();
    }
    private double localX(double mx) { return (mx/k-x-200)/paintedScale+x+200; }
    private double localY(double my) { return (my/k-y-119)/paintedScale+y+119; }
    private void commit() { saveFailed=!Guarda.save(); }

    private void thumb(DrawContext ctx, String id, int f, int tx, int ty, int size) {
        Identifier[] frames=textures.computeIfAbsent(id,key -> new Identifier[8]);
        if (frames[f]==null) frames[f]=Identifier.of("fallen","textures/guarda/"+id+"_"+f+".png");
        ctx.drawTexture(frames[f], tx, ty, size, size, 0, 0, 128, 128, 128, 128);
    }

    private static void box(DrawContext ctx, int bx, int by, int bw, int bh, int r, int color) {
        Ui.round(ctx, bx, by, bw, bh, r, color);
    }

    private static int white(float a) { return (int) (Math.max(0, Math.min(1, a)) * 255) << 24 | 0xFFFFFF; }

    private void write(DrawContext ctx, String s, int tx, int ty, int color, Identifier font, boolean center) {
        Text t = Text.literal(Lang.t(s)).setStyle(Style.EMPTY.withFont(font));
        ctx.drawText(textRenderer, t, center ? tx - textRenderer.getWidth(t) / 2 : tx, ty, color, false);
    }

    private static boolean in(double mx, double my, int bx, int by, int bw, int bh) { return mx >= bx && my >= by && mx < bx + bw && my < by + bh; }

    /** 0 a 1 depois do atraso, passando um pouco do ponto. */
    private float ease(int delay) {
        float p = Math.max(0, Math.min(1, (Util.getMeasuringTimeMs() - opened - delay) / 380f)) - 1;
        return 1 + p * p * (2.4f * p + 1.4f);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {

        long age = Util.getMeasuringTimeMs() - opened;
        float open = .86f + .14f * ease(0), step = Math.min(1, delta * .45f);
        paintedScale=open;
        int mx=(int)Math.floor(localX(mouseX)),my=(int)Math.floor(localY(mouseY));
        hits.clear();
        ctx.getMatrices().push();
        ctx.getMatrices().scale(k, k, 1);
        ctx.fill(0, 0, vw, vh, 0x66000000);
        ctx.getMatrices().translate(x + 200, y + 119, 0);
        ctx.getMatrices().scale(open, open, 1);
        ctx.getMatrices().translate(-x - 200, -y - 119, 0);
        box(ctx, x - 1, y - 1, 402, 214, 12, 0x38FFFFFF);
        box(ctx, x, y, 400, 212, 11, 0xEE0B0C0E);

        // palco
        box(ctx, x + 8, y + 8, 132, 196, 9, 0x14FFFFFF);
        for (int r = 4; r > 0; r--) box(ctx, x + 74 - r * 13, y + 68 - r * 13, r * 26, r * 26, r * 13, 0x09FFFFFF);
        int bob = (int) Math.round(Math.sin(age / 450.0) * 3);
        box(ctx, x + 44 + Math.abs(bob), y + 118, 60 - Math.abs(bob) * 2, 8, 4, 0x50000000);
        if (picked != null) {
            thumb(ctx, picked, Math.floorMod(frame + (int) (age / 220), 8), x + 22, y + 16 + bob, 104);
            for (int i = 0; i < 10; i++) {
                double a = age / 700.0 - i * .12;
                int px = x + 74 + (int) Math.round(Math.cos(a) * 58), py = y + 72 + (int) Math.round(Math.sin(a) * 16);
                Ui.round(ctx, px, py, 2, 2, 1, white(1 - i / 10f));
            }
            write(ctx, textRenderer.trimToWidth(Guarda.byId.get(picked).title(), 122), x + 74, y + 134, white(1), SEMI, true);
        }
        String hint = picked==null ? "" : "Equipar em";
        var selected=Guarda.byId.get(picked);
        for (int i = 0; i < 7; i++) {
            int sx = x + 11 + i * 18, sy = y + 164;
            boolean over = in(mx, my, sx, sy, 17, 17), worn = Guarda.equipped[i] != null;
            if (over && selected!=null) hint = Guarda.fits(i,selected.group())
                ? (picked.equals(Guarda.equipped[i]) ? "Tirar: " : "Equipar: ") + Guarda.TOOLS[i] : "Incompatível";
            if (worn) box(ctx, sx - 1, sy - 1, 19, 19, 8, 0xFFF4F4F4);
            box(ctx, sx, sy, 17, 17, 7, over ? 0xFF4A4C50 : 0xFF222326);
            if (worn) thumb(ctx, Guarda.equipped[i], 0, sx + 1, sy + 1, 15);
            else ctx.drawItem(new ItemStack(switch (i) { case 0 -> Items.IRON_SWORD; case 1 -> Items.IRON_PICKAXE; case 2 -> Items.IRON_AXE; case 3 -> Items.IRON_SHOVEL; case 4 -> Items.IRON_HOE; case 5 -> Items.BOW; default -> Items.CROSSBOW; }), sx, sy);
        }
        write(ctx, saveFailed ? "Erro ao salvar" : hint, x + 74, y + 149, 0xFF9A9CA0, MEDIUM, true);
        box(ctx, x + 26, y + 189, 96, 12, 6, confirm ? 0xFFF4F4F4 : in(mx, my, x + 26, y + 189, 96, 12) ? 0x40FFFFFF : 0x18FFFFFF);
        write(ctx, confirm ? "Confirmar?" : "Remover tudo", x + 74, y + 191, confirm ? 0xFF0B0C0E : 0xFFC8CACE, MEDIUM, true);

        // topo
        write(ctx, "Guarda-roupa", x + 150, y + 11, white(1), SEMI, false);
        box(ctx, x + 246, y + 7, 124, 16, 8, query.isEmpty() ? 0x18FFFFFF : 0x30FFFFFF);
        String typed = query.isEmpty() ? "Digite para buscar" : query + (age / 500 % 2 == 0 ? "_" : "");
        write(ctx, textRenderer.trimToWidth(typed, 110), x + 254, y + 11, query.isEmpty() ? 0xFF7C8280 : 0xFFF4F4F4, MEDIUM, false);
        box(ctx, x + 376, y + 7, 16, 16, 8, in(mx, my, x + 376, y + 7, 16, 16) ? 0xFFF4F4F4 : 0x20FFFFFF);
        write(ctx, "×", x + 384, y + 11, in(mx, my, x + 376, y + 7, 16, 16) ? 0xFF0B0C0E : 0xFFF4F4F4, SEMI, true);

        // cards
        List<Guarda.Weapon> list = list();
        ctx.enableScissor(Math.round((x + 146) * k), Math.round((y + 28) * k), Math.round((x + 394) * k), Math.round((y + 206) * k));
        int firstRow=Math.max(0,scroll/61-1);
        for (int i = firstRow*4; i < list.size() && i < (firstRow+5)*4; i++) {
            var w = list.get(i);
            float e = ease(80 + (i % 4 + i / 4) * 35);
            int cx = x + 148 + i % 4 * 61, cy = y + 31 + i / 4 * 61 - scroll + Math.round((1 - e) * 24);
            if (cy < y - 34 || cy > y + 206 || e <= 0) continue;
            boolean over = in(mx, my, cx, cy, 57, 57) && in(mx, my, x + 146, y + 28, 248, 178);
            float h = hover.getOrDefault(w.id(), 0f);
            h += ((over ? 1 : 0) - h) * step;
            hover.put(w.id(), h);
            int up = Math.round(h * 2);
            hits.add(new Hit(w.id(),cx,cy-up));
            boolean sel = w.id().equals(picked), fav = Guarda.favorites.contains(w.id());
            if (sel || h > .05f) box(ctx, cx - 1, cy - up - 1, 59, 59, 9, white(sel ? .9f : h * .45f));
            box(ctx, cx, cy - up, 57, 57, 8, sel ? 0xFF35373B : 0xFF18191C);
            int grow = Math.round(h * 6);
            thumb(ctx, w.id(), over ? (int) (age / 120 % 8) : 0, cx + 5 - grow / 2, cy + 5 - up - grow / 2, 47 + grow);
            if (Arrays.asList(Guarda.equipped).contains(w.id())) box(ctx, cx + 24, cy - up + 50, 9, 3, 1, 0xFFF4F4F4);
            if (fav || over) ctx.drawText(textRenderer, fav ? "★" : "☆", cx + 46, cy - up + 4, 0xFFFFFFFF, true);
        }
        if (list.isEmpty()) write(ctx, group == 5 && query.isEmpty() ? "Clique na ☆ de uma arma" : "Nada encontrado", x + 269, y + 110, 0xFFA9AFAD, MEDIUM, true);
        ctx.disableScissor();
        int total = (list.size() + 3) / 4 * 61;
        shown += (scroll - shown) * step;
        if (total > 174) box(ctx, x + 394, y + 31 + Math.round(shown * 174 / total), 3, Math.max(12, 174 * 174 / total), 1, 0x80FFFFFF);

        // dock de categorias
        int dy = y + 218 + Math.round((1 - ease(150)) * 30);
        dockTop=dy;
        box(ctx, x + 49, dy - 1, 302, 23, 11, 0x38FFFFFF);
        box(ctx, x + 50, dy, 300, 21, 10, 0xEE0B0C0E);
        slide += (group - slide) * step;
        box(ctx, x + 53 + Math.round(slide * 49), dy + 3, 48, 15, 7, 0xFFF4F4F4);
        for (int i = 0; i < 6; i++)
            write(ctx, GROUPS[i], x + 77 + i * 49, dy + 6, group == i ? 0xFF0B0C0E : 0xFFD0D2D6, group == i ? SEMI : MEDIUM, true);
        ctx.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double mx = localX(mouseX), my = localY(mouseY);
        if (button != 0) return false;
        if (in(mx, my, x + 376, y + 7, 16, 16)) { close(); return true; }
        for (int i = 0; i < 6; i++) if (in(mx, my, x + 53 + i * 49, dockTop, 48, 21)) { group = i; reconcile(true); return true; }
        for (int i = 0; i < 7; i++) if (picked != null && in(mx, my, x + 11 + i * 18, y + 164, 17, 17)) {
            if (!Guarda.fits(i,Guarda.byId.get(picked).group())) return true;
            confirm=false;
            Guarda.equipped[i] = picked.equals(Guarda.equipped[i]) ? null : picked;
            commit(); return true;
        }
        if (in(mx, my, x + 26, y + 189, 96, 12)) {
            if (confirm) { Arrays.fill(Guarda.equipped, null); commit(); }
            confirm = !confirm;
        } else confirm = false;
        if (in(mx,my,x+146,y+28,248,178)) {
            for (int i=hits.size()-1;i>=0;i--) {
                Hit card=hits.get(i);
                if (!in(mx,my,card.left(),card.top(),57,57)) continue;
                String id=card.id();
                if (in(mx,my,card.left()+43,card.top(),14,15)) {
                    if (!Guarda.favorites.remove(id)) Guarda.favorites.add(id);
                    visibleWeapons=null;
                    reconcile(false);
                    commit();
                } else picked=id;
                break;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (in(localX(mx),localY(my),x+8,y+8,132,134)) { drag += dx / k; frame = Math.floorMod((int) (drag / 14), 8); }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int max = Math.max(0, (list().size() + 3) / 4 * 61 - 174);
        scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 31)));
        return true;
    }

    @Override
    public boolean charTyped(char c, int modifiers) { if (query.length() < 36 && c >= 32) query += Character.toLowerCase(c);
        scroll = 0;
        reconcile(true); return true; }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 259 && !query.isEmpty()) { query = query.substring(0, query.length() - 1); reconcile(true); return true; }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void close() { client.setScreen(new ClickGui()); }

    @Override
    public boolean shouldPause() { return false; }
}
