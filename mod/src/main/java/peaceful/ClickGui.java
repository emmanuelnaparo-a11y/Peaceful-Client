package peaceful;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class ClickGui extends Screen {
    private static final String[] DOCK = {"Todos", "HUD", "PvP", "Jogo", "Visual", "FPS", "Armas", "Editar HUD"};
    private static final String[] ICONS = {"todos", "hud", "pvp", "jogo", "visual", "speed", "armas", "edit"};
    private static final Identifier MEDIUM = Identifier.of("peaceful", "medium"), SEMI = Identifier.of("peaceful", "semi");
    private static final int CARD_H = 64, ROW = 22;
    private static String tab = "Todos";

    private final HashMap<String, Float> anim = new HashMap<>();
    private TextFieldWidget search;
    private Module picked, shown;
    private boolean keysPage, profPage, confirmKeys;
    private int sub; // 0 ajustes do módulo, 1 teclas, 2 perfis (vale também na saída animada)
    private TextFieldWidget nameField;
    private boolean editingRun;
    private String profileDraft="";
    private void finishRun(boolean save){
        if(!editingRun)return;
        editingRun=false;
        if(save){
            SprintLabel.value=SprintLabel.clean(nameField.getText());
            Peaceful.save();
        }
        nameField.setFocused(false);
        setFocused(null);
        nameField.setMaxLength(16);
        nameField.setText(profileDraft);
    }
    private List<String> profiles = List.of();
    private String deleting, notice = "";
    private long noticeAt;
    private int rebind = -1; // 0..3 principais, 4 + ordinal = atalho de módulo
    private boolean binding, sliding, closing, confirm;
    private int x, y, w, h, up, vw, vh;
    private float k = 1;
    private Module tip;
    private long tipSince;
    private float fade, step, scroll, scrollGoal;
    private long opened, last, changed, closedAt;

    public ClickGui() { super(Text.literal("Peaceful")); }

    @Override
    protected void init() {
        chipCache.clear();
        k = (float) Math.min(1, 2.0 / client.getWindow().getScaleFactor());
        vw = Math.round(width / k); vh = Math.round(height / k);
        w = Math.min(vw - 16, 396); h = Math.min(vh - 56, 240);
        x = (vw - w) / 2; y = (vh - h - 40) / 2;
        String old = search == null ? "" : search.getText();
        search = new TextFieldWidget(textRenderer, x + w - 190, y + 16, 90, 10, Text.literal("Buscar"));
        search.setDrawsBackground(false);
        search.setText(old);
        search.setChangedListener(s -> { scrollGoal = 0; changed = Util.getMeasuringTimeMs(); });
        addSelectableChild(search);
        String typed = nameField == null ? "" : nameField.getText();
        nameField = new TextFieldWidget(textRenderer, x + 22, y + 52, 170, 10, Text.literal("Nome do perfil"));
        nameField.setDrawsBackground(false);
        nameField.setMaxLength(editingRun?32:16);
        nameField.setText(typed);
        if(editingRun){setFocused(nameField);nameField.setFocused(true);}
        if (opened == 0) { opened = last = Util.getMeasuringTimeMs(); changed = opened + 260; }
    }

    /** Valor que persegue o alvo suavemente, independente do FPS. */
    private float ease(String key, float goal, float start) {
        float v = anim.getOrDefault(key, start);
        v += (goal - v) * step;
        anim.put(key, v);
        return v;
    }

    private static float out(float t) { t = 1 - MathHelper.clamp(t, 0, 1); return 1 - t * t * t; }

    /** Passa um pouco do ponto e volta. */
    private static float back(float t) { t = MathHelper.clamp(t, 0, 1) - 1; return 1 + t * t * (2.4f * t + 1.4f); }

    private String lastQuery, lastTab;
    private List<Module> filtered;
    private List<Module> list() {
        String q = search.getText().toLowerCase();
        if (filtered != null && tab.equals(lastTab) && q.equals(lastQuery)) return filtered;
        lastQuery=q; lastTab=tab;
        return filtered=Arrays.stream(Module.values())
                .filter(m -> m != Module.THEMES && (tab.equals("Todos") || m.category.equals(tab))) // o tema fica nas Configurações
                .filter(m -> (m.title.toLowerCase().contains(q) || Lang.t(m.title).toLowerCase().contains(q)))
                .sorted(Comparator.comparing((Module m) -> !m.fav)).toList();
    }

    private int cols() { return w >= 390 ? 4 : 3; }
    private int cardW() { return (w - 24 - 8 * (cols() - 1)) / cols(); }
    private int cardX(int i) { return x + 12 + i % cols() * (cardW() + 8); }
    private int cardY(int i) { return y + 46 + i / cols() * (CARD_H + 8) - Math.round(scroll); }
    private int dockX() { return x + (w - 362) / 2; }
    private int itemX(int i) { return dockX() + 4 + i * 44 + (i > 5 ? 4 : 0); }
    private int dockY() { return y + h + 6; }

    private int contentHeight() {
        if (keysPage) return keyRows().size() * ROW;
        if (profPage) return (profiles.size() + 1) * ROW + 6;
        return picked != null ? settings(picked).stream().mapToInt(r -> rowHeight(picked, r[0])).sum() + top() - 46 : (list().size() + cols() - 1) / cols() * (CARD_H + 8);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        applyBlur(delta);
        client.getFramebuffer().beginWrite(false);
        ctx.getMatrices().push();
        ctx.getMatrices().scale(k, k, 1);
        mx = Math.round(mx / k); my = Math.round(my / k);
        long now = Util.getMeasuringTimeMs();
        step = 1 - (float) Math.exp(-(now - last) / 55f);
        last = now;
        fade = closing ? 1 - out((now - closedAt) / 160f) : out((now - opened) / 260f);
        if (closing && now - closedAt >= 160) { client.setScreen(null); ctx.getMatrices().pop(); return; }
        up = closing ? Math.round((1 - fade) * 10) : 0;
        long age = now - opened;
        float open = fade, grow = out(age / 220f), tall = back((age - 110) / 320f), body = out((age - 230) / 200f);
        scroll += (scrollGoal - scroll) * step;
        int wy = y + up;

        String dim = Module.MENUS.get("escuro");
        int glass = Module.MENUS.number("painel") * 255 / 100;
        ctx.fill(0, 0, vw, vh, alpha(dim.equals("forte") ? 0x90000000 : dim.equals("leve") ? 0x20000000 : 0x50000000));
        int pw = Math.round(MathHelper.lerp(grow, 40f, w)), ph = Math.max(4, Math.round(MathHelper.lerp(tall, 4f, h)));
        int px = x + (w - pw) / 2, py = wy + (h - ph) / 2;
        round(ctx, px, py, pw, ph, Math.min(14, ph / 2), glass << 24 | 0x0B0C0E);
        if (age > 330 && age < 760) { // brilho que corre pela borda de cima
            float t = (age - 330) / 430f;
            int sx = x + 14 + Math.round(t * (w - 90));
            for (int i = 0; i < 60; i += 4)
                ctx.fill(sx + i, py, sx + i + 4, py + 1, alpha((int) (255 * Math.sin(Math.PI * t) * Math.sin(Math.PI * i / 60)) << 24 | 0xFFFFFF));
        }
        fade = open * body;
        float page = ease("page", picked != null || keysPage || profPage ? 1 : 0, 0);

        // cabeçalho
        if (keysPage || profPage) {
            button(ctx, "back", x + 10, wy + 9, 22, 22, mx, my);
            center(ctx, "‹", x + 21, wy + 16, 0xFFFFFFFF, SEMI);
            text(ctx, keysPage ? "Configurações" : "Perfis", x + 40, wy + 11, 0xFFFFFFFF, SEMI);
            text(ctx, keysPage ? "Clique para trocar · Esc cancela" : Util.getMeasuringTimeMs() - noticeAt < 2500 ? notice : "Salve, use e compartilhe por código", x + 40, wy + 23, 0xFF9AA09E, MEDIUM);
        } else if (picked != null) {
            button(ctx, "back", x + 10, wy + 9, 22, 22, mx, my);
            center(ctx, "‹", x + 21, wy + 16, 0xFFFFFFFF, SEMI);
            text(ctx, picked.title, x + 40, wy + 11, 0xFFFFFFFF, SEMI);
            text(ctx, !notice.isEmpty() && Util.getMeasuringTimeMs()-noticeAt<2500 ? notice : picked.about, x + 40, wy + 23, 0xFF9AA09E, MEDIUM);
        } else {
            icon(ctx, "logo", x + 12, wy + 10, 20, 0xFFFFFFFF);
            text(ctx, tab, x + 40, wy + 11, 0xFFFFFFFF, SEMI);
            long total = Arrays.stream(Module.values()).filter(m -> m.on).count();
            text(ctx, total + " módulos ligados", x + 40, wy + 23, 0xFF9AA09E, MEDIUM);
            float f = ease("search", search.isFocused() ? 1 : 0, 0);
            round(ctx, x + w - 210, wy + 10, 118, 20, 10, mix(0x14FFFFFF, 0x2EFFFFFF, f));
            icon(ctx, "search", x + w - 204, wy + 15, 10, 0xFFA9AFAD);
            search.setY(wy + 16);
            if (search.getText().isEmpty() && !search.isFocused()) text(ctx, "Buscar", x + w - 190, wy + 16, 0xFF7C8280, MEDIUM);
            else search.render(ctx, mx, my, delta);
            button(ctx, "keys", x + w - 58, wy + 10, 20, 20, mx, my);
            icon(ctx, "keys", x + w - 54, wy + 14, 12, 0xFFF4F6F5);
            button(ctx, "profiles", x + w - 84, wy + 10, 20, 20, mx, my);
            icon(ctx, "perfis", x + w - 80, wy + 14, 12, 0xFFF4F6F5);
        }
        button(ctx, "close", x + w - 32, wy + 10, 20, 20, mx, my);
        icon(ctx, "close", x + w - 27, wy + 15, 10, 0xFFF4F6F5);

        // conteúdo: a grade sai para a esquerda e os ajustes entram pela direita
        ctx.enableScissor(Math.round((x + 2) * k), Math.round((wy + 42) * k), Math.round((x + w - 2) * k), Math.round((wy + h - 6) * k));
        if (page < .99f) grid(ctx, mx, my, now, -Math.round(page * w));
        if (page > .01f && sub == 1) keys(ctx, mx, my, Math.round((1 - page) * w));
        else if (page > .01f && sub == 2) profilesPage(ctx, mx, my, delta, Math.round((1 - page) * w));
        else if (page > .01f && shown != null) options(ctx, mx, my, Math.round((1 - page) * w));
        ctx.disableScissor();

        // categorias
        float rise = back((age - 220) / 380f);
        fade = open * MathHelper.clamp(rise, 0, 1);
        int dy = dockY() + up + Math.round((1 - rise) * 36);
        round(ctx, dockX(), dy, 362, 36, 14, Math.min(255, glass + 14) << 24 | 0x0B0C0E);
        int sel = Arrays.asList(DOCK).indexOf(tab);
        float pill = ease("pill", itemX(sel), itemX(sel));
        round(ctx, Math.round(pill), dy + 3, 42, 30, 10, 0xFFF4F6F5);
        for (int i = 0; i < DOCK.length; i++) {
            boolean over = in(mx, my, itemX(i), dy + 3, 42, 30);
            float hv = ease("dock" + i, over ? 1 : 0, 0);
            int color = i == sel ? 0xFF0A0B0C : mix(0xFF8E9492, 0xFFFFFFFF, hv);
            int lift = Math.round(hv * 2 - (1 - back((age - 300 - i * 45) / 280f)) * 8);
            icon(ctx, ICONS[i], itemX(i) + 15, dy + 6 - lift, 12, color);
            center(ctx, DOCK[i], itemX(i) + 21, dy + 21 - lift, color, MEDIUM);
        }

        fade = open;
        float t = ease("tip", tip != null && picked == null && !keysPage && !profPage && now - tipSince > 350 ? 1 : 0, 0);
        if (t > .02f && tip != null) {
            String line = tip.about + "  ·  botão direito: ajustes";
            int tw = textRenderer.getWidth(styled(line, MEDIUM)) + 16, tx = MathHelper.clamp(mx - tw / 2, 4, vw - tw - 4);
            float keep = fade;
            fade *= t;
            round(ctx, tx, my + 14, tw, 18, 9, 0xF2F4F6F5);
            text(ctx, line, tx + 8, my + 19, 0xFF0A0B0C, MEDIUM);
            fade = keep;
        }
        ctx.getMatrices().pop();
    }

    private void grid(DrawContext ctx, int mx, int my, long now, int shift) {
        List<Module> list = list();
        float base = fade;
        Module hovered = null;
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            long since = now - changed - Math.min(i % cols() + i / cols(), 6) * 45;
            float a = out(since / 220f);
            int cx = cardX(i) + shift, cy = cardY(i) + up + Math.round((1 - back(since / 340f)) * 16), cw = cardW();
            if (cy > y + up + h || cy + CARD_H < y + up + 42) continue;
            fade = base * a;
            boolean over = picked == null && !keysPage && !profPage && in(mx, my, x, y + 42, w, h - 48) && in(mx, my, cx, cy, cw, CARD_H);
            float hv = ease(m.name() + "h", over ? 1 : 0, 0), on = ease(m.name(), m.on ? 1 : 0, m.on ? 1 : 0);
            cy -= Math.round(hv * 2);
            round(ctx, cx, cy, cw, CARD_H, 10, mix(mix(0x0CFFFFFF, 0x1EFFFFFF, on), 0x30FFFFFF, hv));
            round(ctx, cx + cw / 2 - 13, cy + 6, 26, 26, 13, mix(0x14FFFFFF, 0xFFF4F6F5, on));
            icon(ctx, m.name().toLowerCase(), cx + cw / 2 - 8, cy + 11, 16, mix(0xFF9AA09E, 0xFF0A0B0C, on));
            center(ctx, fit(m.title, cw - 8), cx + cw / 2, cy + 36, mix(0xFFB4BAB8, 0xFFFFFFFF, on), SEMI);
            round(ctx, cx + 7, cy + 49, 20, 10, 5, mix(0x33FFFFFF, 0xFFF4F6F5, on));
            round(ctx, cx + 8 + Math.round(on * 10), cy + 50, 8, 8, 4, mix(0xFFC3C8C6, 0xFF0A0B0C, on));
            text(ctx, m.on ? "Ligado" : "Desligado", cx + 31, cy + 50, mix(0xFF7C8280, 0xFFF4F6F5, on), MEDIUM);
            boolean gear = over && mx >= cx + cw - 20 && my >= cy + 46;
            if (gear) round(ctx, cx + cw - 19, cy + 46, 16, 16, 8, 0x40FFFFFF);
            icon(ctx, "gear", cx + cw - 16, cy + 49, 10, gear ? 0xFFFFFFFF : 0xFF9AA09E);
            float star = ease(m.name() + "s", m.fav ? 1 : over ? .3f : 0, m.fav ? 1 : 0);
            icon(ctx, "star", cx + cw - 14, cy + 6, 8, mix(0x00FFFFFF, 0xFFFFFFFF, star));
            if (over && hovered == null) hovered = m;
        }
        fade = base;
        if (hovered != tip) { tip = hovered; tipSince = now; }
        if (list.isEmpty()) center(ctx, "Nenhum módulo com esse nome", x + w / 2 + shift, y + up + h / 2, 0xFFA9AFAD, MEDIUM);
    }

    private int top() { return picked == Module.KILLFX ? 134 : shown != null && picked != null && (picked.isHud() || picked == Module.CROSSHAIR || picked == Module.SWING) ? 100 : 46; }

    /** {id, nome}. id "#" é título de seção. */
    private final java.util.Map<Module,List<String[]>> cachedRows = new java.util.EnumMap<>(Module.class);
    private List<String[]> settings(Module m) { return cachedRows.computeIfAbsent(m,this::makeRows); }
    private List<String[]> makeRows(Module m) {
        var out = new ArrayList<String[]>();
        if (m == Module.KILLFX) { // escolhas logo abaixo da prévia
            out.add(new String[]{"#", "DO MÓDULO"});
            m.options.values().forEach(o -> out.add(new String[]{o.key(), o.label()}));
            out.add(new String[]{"act_test", "Testar no mundo"});
            out.add(new String[]{"#", "GERAL"});
            out.add(new String[]{"on", "Ativado"});
            out.add(new String[]{"key", "Tecla de atalho"});
            out.add(new String[]{"reset", "Restaurar padrão"});
            return out;
        }
        if (m == Module.THEMES) {
            out.add(new String[]{"#", "APARÊNCIA"});
            out.add(new String[]{"on", "Ativado"});
            m.options.values().stream().filter(o -> !o.key().equals("when")).forEach(o -> out.add(new String[]{o.key(), o.label()}));
            out.add(new String[]{"reset", "Restaurar padrão"});
            return out;
        }
        out.add(new String[]{"#", "GERAL"});
        out.add(new String[]{"on", "Ativado"});
        out.add(new String[]{"key", "Tecla de atalho"});
        if (m.isHud()) {
            out.add(new String[]{"#", "APARÊNCIA"});
            out.add(new String[]{"size", "Tamanho"});
        }
        List<String> look = List.of("press", "wtam", "wtom", "wfundo", "bg", "color", "border", "shadow", "label", "badge");
        m.options.values().stream().filter(o -> look.contains(o.key())).forEach(o -> out.add(new String[]{o.key(), o.label()}));
        if (m.options.keySet().stream().anyMatch(key -> !look.contains(key))) out.add(new String[]{"#", "DO MÓDULO"});
        m.options.values().stream().filter(o -> !look.contains(o.key())).forEach(o -> out.add(new String[]{o.key(), o.label()}));
        if (m == Module.HITSOUND) {
            out.add(new String[]{"act_hear", "Ouvir acerto"});
            out.add(new String[]{"act_hearcrit", "Ouvir crítico"});
            out.add(new String[]{"act_hearkill", "Ouvir abate"});
            out.add(new String[]{"act_folder", "Abrir pasta do som próprio (hit.ogg)"});
        }
        if(m==Module.MEDIA){
            out.add(new String[]{"act_prev","Anterior"});
            out.add(new String[]{"act_play","Pausar ou continuar"});
            out.add(new String[]{"act_next","Próxima"});
        }
        if(m==Module.CAPESTUDIO){
            out.add(new String[]{"act_cape","Abrir pasta da capa"});
            out.add(new String[]{"act_reloadcape","Recarregar cape.png"});
        }
        if(m==Module.SPRINT)out.add(new String[]{"act_runlabel","Editar texto da corrida"});
        if(m==Module.COMBATSTATS)out.add(new String[]{"act_clearstats","Zerar estatísticas"});
        if(m==Module.KILLCOUNT)out.add(new String[]{"act_clearcount","Zerar abates"});
        if (m == Module.KILLSOUND) out.add(new String[]{"act_killhear", "Ouvir"});
        if (m == Module.CROSSHAIR) out.add(new String[]{"act_draw", "Desenhar minha mira"});
        out.add(new String[]{"reset", "Restaurar padrão"});
        return out;
    }

    private static boolean isSwitch(Module m, String id) {
        return id.equals("on") || m.options.containsKey(id) && List.of("sim", "não").contains(m.options.get(id).values()[0]);
    }

    private static final int CHIPS_MAX = 260, CHIP_LINE = 17;

    private static String pretty(String s) {
        return switch (s) { case "petalas" -> "pétalas"; case "laminas" -> "lâminas"; case "lamina" -> "lâmina"; case "galaxia" -> "galáxia";
            case "orbita" -> "órbita"; case "atomo" -> "átomo"; case "proprio" -> "próprio"; default -> s; };
    }

    private int chipWidth(Module m, String id, int i) {
        return id.equals("cor") ? 17 : textRenderer.getWidth(styled(pretty(m.options.get(id).values()[i]), MEDIUM)) + 14;
    }

    /** Botões de escolha: {índice, x, largura, linha}. Se não couberem ao lado do nome, quebram em linhas abaixo dele. */
    private record ChipKey(Module module,String id,int right,int width) {}
    private final HashMap<ChipKey,List<int[]>> chipCache = new HashMap<>();
    private List<int[]> chips(Module m, String id, int right) {
        var key = new ChipKey(m,id,right,w);
        var cached=chipCache.get(key);
        if (cached!=null) return cached;
        if (chipCache.size()>=384) chipCache.clear();
        var result=layoutChips(m,id,right);
        chipCache.put(key,result);
        return result;
    }
    private List<int[]> layoutChips(Module m, String id, int right) {
        String[] v = m.options.get(id).values();
        var order = new ArrayList<Integer>();
        for (int i = 0; i < v.length; i++) order.add(i);
        if (Arrays.stream(v).allMatch(t -> t.matches("\\d+.*") )) order.sort(Comparator.comparingInt(i -> Integer.parseInt(v[i].replaceAll("\\D", ""))));
        int total = order.stream().mapToInt(i -> chipWidth(m, id, i)).sum();
        var out = new ArrayList<int[]>();
        if (total <= CHIPS_MAX) {
            int cx = right - total;
            for (int i : order) { out.add(new int[]{i, cx, chipWidth(m, id, i), 0}); cx += chipWidth(m, id, i); }
            return out;
        }
        int left = right - (w - 24 - 6) + 8, cx = left, line = 1;
        for (int i : order) {
            int cw = chipWidth(m, id, i);
            if (cx + cw > right) { cx = left; line++; }
            out.add(new int[]{i, cx, cw, line});
            cx += cw;
        }
        return out;
    }

    private int rowHeight(Module m, String id) {
        if (m.slider(id) || id.equals("#") || id.equals("size") || isSwitch(m, id) || !m.options.containsKey(id)) return ROW;
        List<int[]> c = chips(m, id, 0);
        return ROW + c.get(c.size() - 1)[3] * CHIP_LINE;
    }

    private void options(DrawContext ctx, int mx, int my, int shift) {
        Module m = shown;
        int rx = x + 12 + shift, rw = w - 24;
        if (m == Module.KILLFX) {
            int by = y + up + 44;
            round(ctx, rx, by, rw, 84, 10, 0x24FFFFFF);
            text(ctx, "Prévia", rx + 8, by + 5, 0xFF7C8280, MEDIUM);
            ctx.enableScissor(Math.round(rx * k), Math.round(by * k), Math.round((rx + rw) * k), Math.round((by + 84) * k));
            Combat.preview(ctx, rx + rw / 2, by + 74, fade);
            ctx.disableScissor();
         } else if (m == Module.SWING) {
            int by=y+up+44;
            round(ctx,rx,by,rw,50,10,0x50000000);
            text(ctx,"Prévia",rx+8,by+5,0xFF7C8280,MEDIUM);
            float t=(System.currentTimeMillis()%1150)/1150f,a=Visual.twist(t),f=Visual.arc(t);
            double angle=Math.toRadians(32+a*m.signed("angle"));
            double reach=1+f*m.number("reach")/230.,lift=m.signed("lift")*f*.11,sin=Math.sin(angle)*reach,cos=Math.cos(angle);
            for(int i=-4;i<=17;i++){
                int dx=(int)(i*sin-a*12);
                int dy=(int)(-i*cos-lift);
                round(ctx,rx+rw/2+dx,by+27+dy,3,3,1,i<=0?0xFF93938A:0xFFFAFAFA);
            }
        } else if (m == Module.CROSSHAIR) {
            round(ctx, rx, y + up + 44, rw, 50, 10, 0x50000000);
            text(ctx, "Prévia", rx + 8, y + up + 49, 0xFF7C8280, MEDIUM);
            Visual.crosshair(ctx, rx + rw / 2, y + up + 69);
        } else if (m.isHud()) {
            round(ctx, rx, y + up + 44, rw, 50, 10, 0x50000000);
            text(ctx, "Prévia", rx + 8, y + up + 49, 0xFF7C8280, MEDIUM);
            if (client.player == null || Hud.draw(ctx, m, true, new int[]{rx + rw / 2, y + up + 69, 44}) == null)
                center(ctx, "Sem item na tela", rx + rw / 2, y + up + 65, 0xFF7C8280, MEDIUM);
        }
        ctx.enableScissor(Math.round(x * k), Math.round((y + up + top() - 2) * k), Math.round((x + w) * k), Math.round((y + up + h - 6) * k));
        List<String[]> rows = settings(m);
        int next = y + up + top() - Math.round(scroll);
        for (int i = 0; i < rows.size(); i++) {
            String id = rows.get(i)[0], name = rows.get(i)[1];
            int ry = next, rh = rowHeight(m, id);
            next += rh;
            if (id.equals("#")) { text(ctx, name, rx + 2, ry + 9, 0xFF7C8280, SEMI); continue; }
            float hv = ease("row" + i, in(mx, my, rx, ry, rw, rh - 3) ? 1 : 0, 0);
            round(ctx, rx, ry, rw, rh - 3, 8, mix(0x0CFFFFFF, 0x20FFFFFF, hv));
            if(id.equals("act_runlabel")&&editingRun){
                nameField.setX(rx + 10);
                nameField.setY(ry + 6);
                nameField.render(ctx, mx, my, 0f);
                text(ctx,"Enter · Salvar",rx+rw-86,ry+6,0xFFF4F6F5,MEDIUM);
                continue;
            }
            if (id.equals("reset") || id.startsWith("act_")) { center(ctx, id.equals("reset") && confirm ? "Clique de novo para restaurar" : name, rx + rw / 2, ry + 6, 0xFFF4F6F5, MEDIUM); continue; }
            text(ctx, name, rx + 10, ry + 6, 0xFFF4F6F5, MEDIUM);
            int right = rx + rw - 6;
            if (isSwitch(m, id)) {
                boolean yes = id.equals("on") ? m.on : m.is(id);
                float t = ease(m.name() + id + "k", yes ? 1 : 0, yes ? 1 : 0);
                round(ctx, right - 28, ry + 3, 28, 13, 6, mix(0x33FFFFFF, 0xFFF4F6F5, t));
                round(ctx, right - 26 + Math.round(t * 15), ry + 5, 9, 9, 4, mix(0xFFC3C8C6, 0xFF0A0B0C, t));
            } else if (m.slider(id) || id.equals("size")) {
                float v = m.slider(id) ? m.fraction(id) : (m.scale - 50) / 150f;
                int bx = rx + rw - 150;
                round(ctx, bx, ry + 8, 100, 3, 1, 0x33FFFFFF);
                round(ctx, bx, ry + 8, Math.max(3, Math.round(v * 100)), 3, 1, 0xFFF4F6F5);
                round(ctx, bx + Math.round(v * 100) - 5, ry + 4, 11, 11, 5, 0xFFFFFFFF);
                text(ctx, m.slider(id) ? m.displayValue(id) : m.scale + "%", rx + rw - 40, ry + 6, 0xFFF4F6F5, MEDIUM);
            } else if (id.equals("key")) {
                String key = binding ? "aperte uma tecla (Esc limpa)" : m.hotkey > 0 ? Keys.label(m.hotkey) : "nenhuma";
                int kw = textRenderer.getWidth(styled(key, MEDIUM)) + 14;
                if (!binding) text(ctx, Keys.conflictModule(m), rx + 100, ry + 6, 0xFF9AA09E, MEDIUM);
                round(ctx, right - kw, ry + 2, kw, 15, 7, binding ? 0x55FFFFFF : 0x22FFFFFF);
                center(ctx, key, right - kw / 2, ry + 6, 0xFFF4F6F5, MEDIUM);
            } else {
                List<int[]> chips = chips(m, id, right);
                int current = Math.floorMod(m.values.get(id), m.options.get(id).values().length);
                for (int[] c : chips) { // uma faixa por linha
                    int cy = ry + c[3] * CHIP_LINE, end = c[1] + c[2];
                    if (chips.stream().anyMatch(o -> o[3] == c[3] && o[1] < c[1])) continue;
                    for (int[] o : chips) if (o[3] == c[3]) end = Math.max(end, o[1] + o[2]);
                    round(ctx, c[1] - 2, cy + 1, end - c[1] + 4, 17, 8, 0x40000000);
                }
                for (int[] c : chips)
                    if (c[0] == current) {
                        float px = ease(m.name() + id + "x", c[1] - rx, c[1] - rx), pw = ease(m.name() + id + "w", c[2], c[2]);
                        float py = ease(m.name() + id + "y", c[3] * CHIP_LINE, c[3] * CHIP_LINE);
                        round(ctx, rx + Math.round(px), ry + 2 + Math.round(py), Math.round(pw), 15, 7, 0xFFF4F6F5);
                    }
                for (int[] c : chips) {
                    int cy = ry + c[3] * CHIP_LINE;
                    if (id.equals("cor")) {
                        int[] sw = {0, 0xE6E6E6, 0xFF4040, 0xFF9A30, 0xFFE040, 0x40E060, 0x40E0E0, 0x4070FF, 0xA050FF, 0xFF60C0};
                        round(ctx, c[1] + 3, cy + 4, 11, 11, 5, 0xFF000000 | (c[0] == 0 ? java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000f, .75f, 1) : c[0] < sw.length ? sw[c[0]] : java.awt.Color.HSBtoRGB(m.number("hue") / 360f, m.number("forca") / 100f, 1)));
                    } else center(ctx, pretty(m.options.get(id).values()[c[0]]), c[1] + c[2] / 2, cy + 6, c[0] == current ? 0xFF0A0B0C : 0xFFC3C8C6, MEDIUM);
                }
            }
        }
        ctx.disableScissor();
    }

    /** -1 título, -2 dica, -3 restaurar; 0..3 principais; 4 + ordinal = atalho de módulo. */
    private List<int[]> keyRows() {
        var out = new ArrayList<int[]>();
        out.add(new int[]{-1, 2});
        out.add(new int[]{-4});
        out.add(new int[]{-5});
        out.add(new int[]{-6});
        out.add(new int[]{-1, 0});
        for (int i = 0; i < 4; i++) out.add(new int[]{i});
        out.add(new int[]{-1, 1});
        for (Module m : Module.values()) if (m.hotkey > 0) out.add(new int[]{4 + m.ordinal()});
        out.add(new int[]{-2});
        out.add(new int[]{-3});
        return out;
    }

    private void keys(DrawContext ctx, int mx, int my, int shift) {
        int rx = x + 12 + shift, rw = w - 24, ry = y + up + 46 - Math.round(scroll);
        ctx.enableScissor(Math.round(x * k), Math.round((y + up + 44) * k), Math.round((x + w) * k), Math.round((y + up + h - 6) * k));
        for (int[] row : keyRows()) {
            int id = row[0];
            if (id == -1) text(ctx, row[1] == 2 ? "APARÊNCIA" : row[1] == 0 ? "GERAL" : "ATALHOS DE MÓDULO", rx + 2, ry + 9, 0xFF7C8280, SEMI);
            else if (id == -2) text(ctx, "Novo atalho: botão direito no card do módulo", rx + 10, ry + 6, 0xFF7C8280, MEDIUM);
            else {
                float hv = ease("key" + id, in(mx, my, rx, ry, rw, ROW - 3) ? 1 : 0, 0);
                round(ctx, rx, ry, rw, ROW - 3, 8, mix(0x0CFFFFFF, 0x20FFFFFF, hv));
                if (id <= -4) center(ctx, id == -4 ? "Tema e cores  ›" : id == -5 ? "Desenhar totem  ›" : "Desenhar espada  ›", rx + rw / 2, ry + 6, 0xFFF4F6F5, MEDIUM);
                else if (id == -3) center(ctx, confirmKeys ? "Clique de novo para restaurar" : "Restaurar padrão", rx + rw / 2, ry + 6, 0xFFF4F6F5, MEDIUM);
                else {
                    Module m = id >= 4 ? Module.values()[id - 4] : null;
                    boolean wait = rebind == id;
                    text(ctx, m == null ? Keys.NAMES[id] : m.title, rx + 10, ry + 6, 0xFFF4F6F5, MEDIUM);
                    if (!wait) text(ctx, m == null ? Keys.conflictMain(id) : Keys.conflictModule(m), rx + 118, ry + 6, 0xFF9AA09E, MEDIUM);
                    String key = wait ? "aperte uma tecla" : m == null ? Keys.mainLabel(id) : Keys.label(m.hotkey);
                    int kw = textRenderer.getWidth(styled(key, MEDIUM)) + 14, right = rx + rw - 6;
                    round(ctx, right - kw, ry + 2, kw, 15, 7, wait ? 0x55FFFFFF : 0x22FFFFFF);
                    center(ctx, key, right - kw / 2, ry + 6, 0xFFF4F6F5, MEDIUM);
                }
            }
            ry += ROW;
        }
        ctx.disableScissor();
    }

    private void openKeys() {
        keysPage = true;
        sub = 1;
        rebind = -1;
        confirmKeys = false;
        scroll = scrollGoal = 0;
        search.setFocused(false);
        setFocused(null);
    }

    private void clickKeys(double mx, double my) {
        if (in(mx, my, x + 10, y + 9, 22, 22)) { back(); return; }
        if (!in(mx, my, x + 12, y + 46, w - 24, h - 52)) return;
        List<int[]> rows = keyRows();
        int i = (int) ((my - (y + 46) + scroll) / ROW);
        if (i < 0 || i >= rows.size()) return;
        int id = rows.get(i)[0];
        if (id != -3) confirmKeys = false;
        if (id == -5 || id == -6) { client.setScreen(new EditorScreen(new ClickGui(), id == -5 ? 1 : 2)); return; }
        if (id == -4) { // abre o tema usando a mesma página de ajustes
            keysPage = false;
            picked = shown = Module.THEMES;
            sub = 0;
            scroll = scrollGoal = 0;
            return;
        }
        if (id >= 0) rebind = id;
        else if (id == -3) { if (confirmKeys) Keys.restore(); confirmKeys = !confirmKeys; rebind = -1; }
    }

    /** Esc cancela, Delete limpa; a tecla de abrir o menu nunca fica vazia. */
    private void bind(int key) {
        boolean clear = key == GLFW.GLFW_KEY_DELETE;
        if (key != GLFW.GLFW_KEY_ESCAPE) {
            if (rebind >= 4) {
                Module.values()[rebind - 4].hotkey = clear ? 0 : key;
                Peaceful.save();
            } else if (!clear) Keys.setMain(rebind, key);
            else if (rebind > 0) Keys.setMain(rebind, 0);
        }
        rebind = -1;
    }

    /** Botões de uma linha de perfil: apagar, atualizar, usar, código. */
    private static final int[][] PROFILE_BUTTONS = {{58, 52}, {168, 54}, {212, 40}, {110, 48}};

    private void profilesPage(DrawContext ctx, int mx, int my, float delta, int shift) {
        int rx = x + 12 + shift, rw = w - 24, ry = y + up + 46 - Math.round(scroll);
        ctx.enableScissor(Math.round(x * k), Math.round((y + up + 44) * k), Math.round((x + w) * k), Math.round((y + up + h - 6) * k));
        round(ctx, rx, ry, 190, ROW - 3, 8, nameField.isFocused() ? 0x2EFFFFFF : 0x14FFFFFF);
        nameField.setX(rx + 10);
        nameField.setY(ry + 6);
        if (nameField.getText().isEmpty() && !nameField.isFocused()) text(ctx, "Nome do perfil", rx + 10, ry + 6, 0xFF7C8280, MEDIUM);
        else if (profPage) nameField.render(ctx, mx, my, delta);
        chip(ctx, "Salvar atual", rx + 196, ry + 2, 72, mx, my);
        chip(ctx, "Colar código", rx + 272, ry + 2, 72, mx, my);
        ry += ROW + 6;
        if (profiles.isEmpty()) center(ctx, "Nenhum perfil salvo ainda", rx + rw / 2, ry + 20, 0xFF7C8280, MEDIUM);
        for (String name : profiles) {
            float hv = ease("prof" + name, in(mx, my, rx, ry, rw, ROW - 3) ? 1 : 0, 0);
            round(ctx, rx, ry, rw, ROW - 3, 8, mix(0x0CFFFFFF, 0x20FFFFFF, hv));
            text(ctx, name, rx + 10, ry + 6, 0xFFF4F6F5, MEDIUM);
            String[] labels = {name.equals(deleting) ? "Certeza?" : "Apagar", "Atualizar", "Usar", "Código"};
            for (int i = 0; i < 4; i++) chip(ctx, labels[i], rx + rw - PROFILE_BUTTONS[i][0], ry + 2, PROFILE_BUTTONS[i][1], mx, my);
            ry += ROW;
        }
        ctx.disableScissor();
    }

    private void chip(DrawContext ctx, String label, int bx, int by, int bw, int mx, int my) {
        round(ctx, bx, by, bw, 15, 7, in(mx, my, bx, by, bw, 15) ? 0x55FFFFFF : 0x22FFFFFF);
        center(ctx, label, bx + bw / 2, by + 4, 0xFFF4F6F5, MEDIUM);
    }

    private void say(String s) {
        notice = s;
        noticeAt = Util.getMeasuringTimeMs();
    }

    private void openProfiles() {
        profPage = true;
        sub = 2;
        profiles = Profiles.list();
        deleting = null;
        notice = "";
        scroll = scrollGoal = 0;
        search.setFocused(false);
        setFocused(null);
    }

    private void saveProfile(String name) {
        name = Profiles.clean(name);
        if (name.isEmpty()) { say("Digite um nome"); return; }
        final String n = name;
        if (profiles.size() >= Profiles.MAX && profiles.stream().noneMatch(n::equalsIgnoreCase)) { say("Limite de " + Profiles.MAX); return; }
        say(Profiles.save(n) ? "Salvo" : "Não deu para salvar");
        profiles = Profiles.list();
    }

    private void clickProfiles(double mx, double my) {
        if (in(mx, my, x + 10, y + 9, 22, 22)) { back(); return; }
        boolean inside = in(mx, my, x + 12, y + 46, w - 24, h - 52);
        int rx = x + 12, rw = w - 24;
        double ry = y + 46 - scroll;
        boolean field = inside && in(mx, my, rx, (int) ry, 190, ROW - 3);
        nameField.setFocused(field);
        setFocused(field ? nameField : null);
        if (!inside || field) return;
        String confirmed = deleting;
        deleting = null;
        if (in(mx, my, rx + 196, (int) ry + 2, 72, 15)) { saveProfile(nameField.getText()); return; }
        if (in(mx, my, rx + 272, (int) ry + 2, 72, 15)) { importProfile(); return; }
        ry += ROW + 6;
        for (String name : profiles) {
            for (int i = 0; i < 4; i++) {
                if (!in(mx, my, rx + rw - PROFILE_BUTTONS[i][0], (int) ry + 2, PROFILE_BUTTONS[i][1], 15)) continue;
                if (i == 3) copyProfile(name);
                else if (i == 1) saveProfile(name);
                else if (i == 2) say(Profiles.use(name) ? "Aplicado" : "Não deu para abrir");
                else if (name.equals(confirmed)) { Profiles.delete(name); profiles = Profiles.list(); }
                else deleting = name;
                return;
            }
            ry += ROW;
        }
    }

    private void copyProfile(String name) {
        String code = Profiles.code(name);
        if (code == null) { say("Não deu para gerar o código"); return; }
        client.keyboard.setClipboard(code);
        say("Código copiado, é só colar e mandar");
    }

    private void importProfile() {
        List<String> lines = ProfileCode.decode(client.keyboard.getClipboard());
        if (lines == null) { say("Copie um código de perfil antes"); return; }
        if (profiles.size() >= Profiles.MAX) { say("Limite de " + Profiles.MAX + " perfis, apague um"); return; }
        String name = Profiles.add(nameField.getText(), lines);
        say(name == null ? "Não deu para salvar" : "Recebido: toque em Usar no " + name);
        nameField.setText("");
        profiles = Profiles.list();
    }

    private void button(DrawContext ctx, String id, int bx, int by, int bw, int bh, int mx, int my) {
        float hv = ease(id, in(mx, my, bx, by, bw, bh) ? 1 : 0, 0);
        round(ctx, bx, by, bw, bh, bh / 2, mix(0x14FFFFFF, 0x40FFFFFF, hv));
    }

    private void open(Module m) {
        picked = shown = m;
        sub = 0;
        binding = confirm = false;
        scroll = scrollGoal = 0;
        search.setFocused(false);
        setFocused(null);
    }

    private void back() {
        sliding = false; slideKey=null;
        if (picked == Module.THEMES) { picked = null; openKeys(); return; }
        picked = null;
        binding = keysPage = profPage = false;
        rebind = -1;
        nameField.setFocused(false);
        setFocused(null);
        scroll = scrollGoal = 0;
    }

    private String slideKey;
    private void slide(double mx) {
        if (picked.slider(slideKey)) { picked.drag(slideKey,(mx-(x+w-162))/100.0); return; }
        picked.scale = MathHelper.clamp(50 + (int) Math.round((mx - (x + 12 + w - 24 - 150)) * 1.5 / 5) * 5, 50, 200);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        mx /= k; my /= k;
        if (closing) return true;
        if(editingRun){finishRun(true);return true;}
        if (button == 0 && in(mx, my, x + w - 32, y + 10, 20, 20)) { close(); return true; }
        for (int i = 0; i < DOCK.length; i++) {
            if (button != 0 || !in(mx, my, itemX(i), dockY() + 3, 42, 30)) continue;
            if (i < 6) { back(); tab = DOCK[i]; changed = Util.getMeasuringTimeMs(); }
            else client.setScreen(i == 6 ? new Wardrobe() : new HudEditor());
            return true;
        }
        if (keysPage) {
            if (button == 0) clickKeys(mx, my);
            return true;
        }
        if (profPage) {
            if (button == 0) clickProfiles(mx, my);
            return true;
        }
        if (picked == null && button == 0 && in(mx, my, x + w - 84, y + 10, 20, 20)) { openProfiles(); return true; }
        if (picked == null && button == 0 && in(mx, my, x + w - 58, y + 10, 20, 20)) { openKeys(); return true; }
        if (picked != null) {
            if (button == 0 && in(mx, my, x + 10, y + 9, 22, 22)) { back(); return true; }
            if (button != 0 || !in(mx, my, x + 12, y + top(), w - 24, h - top() - 6)) return true;
            List<String[]> rows = settings(picked);
            double ry = y + top() - scroll;
            int i = 0;
            while (i < rows.size() && my >= ry + rowHeight(picked, rows.get(i)[0])) ry += rowHeight(picked, rows.get(i++)[0]);
            if (i >= rows.size()) return true;
            String id = rows.get(i)[0];
            if (!id.equals("reset")) confirm = false;
            if (id.equals("#")) return true;
            if (isSwitch(picked, id)) {
                if (id.equals("on")) picked.toggle();
                else picked.values.merge(id, 1, (a, b) -> (a + b) % 2);
            } else if (id.equals("key")) binding = true;
            else if (picked.slider(id) || id.equals("size")) { if (mx < x + w - 170) return true; sliding = true; slideKey=id; slide(mx); return true; }
            else if (id.equals("reset")) { if (confirm) picked.reset(); confirm = !confirm; }
            else if (id.equals("act_test")) { Combat.test(client); close(); }
            else if (id.equals("act_killhear")) Combat.sound(Module.KILLSOUND, "som");
            else if (id.equals("act_draw")) client.setScreen(new EditorScreen(new ClickGui(), 0));
            else if (id.equals("act_hear")) Combat.sound("som");
            else if (id.equals("act_hearcrit")) Combat.sound("crit");
            else if (id.equals("act_hearkill")) Combat.sound("abate");
            else if (id.equals("act_cape")) CapeLocal.folder();
            else if (id.equals("act_reloadcape")) say(CapeLocal.reload());
            else if(id.equals("act_runlabel")){
                profileDraft=nameField.getText();
                editingRun=true;slideKey=null;binding=false;
                nameField.setMaxLength(32);nameField.setText(SprintLabel.value);
                setFocused(nameField);nameField.setFocused(true);return true;
            }
            else if(id.equals("act_clearstats")){CombatStats.reset();say("Estatísticas zeradas");}
            else if (id.equals("act_clearcount")) {Pulse.kills=0;say("Abates zerados");}
            else if (id.equals("act_prev")||id.equals("act_play")||id.equals("act_next")){
                if(!Module.MEDIA.active()||Pulse.streamer())say("Mídia indisponível");
                else Media.action(id.equals("act_prev")?1:id.equals("act_play")?2:3);
            }
            else if (id.equals("act_folder")) OwnSound.openFolder();
            else for (int[] c : chips(picked, id, x + 12 + w - 24 - 6))
                if (mx >= c[1] && mx < c[1] + c[2] && my >= ry + c[3] * CHIP_LINE && my < ry + c[3] * CHIP_LINE + 19) picked.values.put(id, c[0]);
            Peaceful.save();
            return true;
        }
        List<Module> list = list();
        for (int i = 0; i < list.size(); i++) {
            if (!in(mx, my, x, y + 42, w, h - 48) || !in(mx, my, cardX(i), cardY(i), cardW(), CARD_H)) continue;
            Module m = list.get(i);
            boolean dots = mx >= cardX(i) + cardW() - 20 && my >= cardY(i) + 46;
            boolean star = mx >= cardX(i) + cardW() - 18 && my < cardY(i) + 18;
            if (button == 1 || dots) open(m);
            else if (button == 2 || star) { m.fav = !m.fav; filtered=null; }
            else m.toggle();
            Peaceful.save();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        mx /= k; my /= k; dx /= k; dy /= k;
        if (sliding && picked != null) { slide(mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        mx /= k; my /= k;
        if (sliding) { sliding = false; Peaceful.save(); }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        mx /= k; my /= k;
        scrollGoal = MathHelper.clamp(scrollGoal - (float) vertical * 32, 0, Math.max(0, contentHeight() - (h - 52)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if(editingRun){
            if(key==GLFW.GLFW_KEY_ESCAPE)finishRun(false);
            else if(key==GLFW.GLFW_KEY_ENTER||key==GLFW.GLFW_KEY_KP_ENTER)finishRun(true);
            else return super.keyPressed(key,scan,modifiers);
            return true;
        }
        if (keysPage) {
            if (rebind >= 0) bind(key);
            else if (key == GLFW.GLFW_KEY_ESCAPE) back();
            else return super.keyPressed(key, scan, modifiers);
            return true;
        }
        if (profPage) {
            if (key == GLFW.GLFW_KEY_ESCAPE) back();
            else if (nameField.isFocused() && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) saveProfile(nameField.getText());
            else return super.keyPressed(key, scan, modifiers);
            return true;
        }
        if (!binding && picked!=null && slideKey!=null && picked.slider(slideKey)
                && (key==GLFW.GLFW_KEY_LEFT || key==GLFW.GLFW_KEY_RIGHT)) {
            int n = picked.options.get(slideKey).values().length;
            picked.drag(slideKey,picked.fraction(slideKey)+(key==GLFW.GLFW_KEY_RIGHT?1.0:-1.0)/(n-1));
            Peaceful.save();
            return true;
        }
        if (picked != null && (binding || key == GLFW.GLFW_KEY_ESCAPE)) {
            if (binding) {
                picked.hotkey = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE ? 0 : key;
                binding = false;
                Peaceful.save();
            } else back();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void close() {
        finishRun(true);
        if (closing) return;
        if (sliding) { sliding=false; Peaceful.save(); }
        closing = true;
        closedAt = Util.getMeasuringTimeMs();
    }

    @Override
    public boolean shouldPause() { return false; }

    private static boolean in(double mx, double my, int a, int b, int bw, int bh) { return mx >= a && mx < a + bw && my >= b && my < b + bh; }

    private int alpha(int argb) { return ((int) ((argb >>> 24) * fade) << 24) | (argb & 0xFFFFFF); }

    private static int mix(int a, int b, float t) {
        int c = 0;
        for (int s = 0; s < 32; s += 8) c |= (int) MathHelper.lerp(MathHelper.clamp(t, 0, 1), (float) ((a >>> s) & 255), (float) ((b >>> s) & 255)) << s;
        return c;
    }

    private static Text styled(String s, Identifier font) { return Text.literal(Lang.t(s)).setStyle(Style.EMPTY.withFont(font)); }

    private String fit(String original, int max) {
        String s = Lang.t(original);
        if (textRenderer.getWidth(styled(s, SEMI)) <= max) return s;
        while (s.length() > 1 && textRenderer.getWidth(styled(s + "...", SEMI)) > max) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    private void text(DrawContext ctx, String s, int tx, int ty, int color, Identifier font) {
        int c = Theme.tint(alpha(color));
        if ((c >>> 24) > 8) ctx.drawText(textRenderer, styled(s, font), tx, ty, c, false);
    }

    private void center(DrawContext ctx, String s, int cx, int ty, int color, Identifier font) {
        text(ctx, s, cx - textRenderer.getWidth(styled(s, font)) / 2, ty, color, font);
    }

    private void icon(DrawContext ctx, String name, int ix, int iy, int size, int color) {
        int c = alpha(color);
        RenderSystem.enableBlend();
        ctx.setShaderColor((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, (c >>> 24) / 255f);
        ctx.drawTexture(Identifier.of("peaceful", "textures/gui/" + name + ".png"), ix, iy, size, size, 0, 0, 96, 96, 96, 96);
        ctx.setShaderColor(1, 1, 1, 1);
    }

    /** Retângulo arredondado em pixels reais da tela. */
    private void round(DrawContext ctx, int rx, int ry, int rw, int rh, int radius, int color) {
        int s = 1;
        Ui.smooth(ctx, rx, ry, rw, rh, radius, alpha(color), false, s);
    }
}
