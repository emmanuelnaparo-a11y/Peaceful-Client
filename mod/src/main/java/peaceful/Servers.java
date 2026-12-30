package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Servidores salvos em cartões (ícone, mensagem, jogadores, ping), com busca e favoritos. */
public class Servers extends Screen {
    private final Screen parent;
    private final List<ServerInfo> all = new ArrayList<>();
    private final Set<String> stars = new HashSet<>();
    private final float[] glow = new float[512];
    private String query = "";
    private int scroll;
    private final Map<String, ServerStatus> status = new HashMap<>();
    private long opened;

    Servers(Screen parent) { super(Text.literal("Servidores")); this.parent = parent; }

    static void joinFriend(Screen screen, net.minecraft.client.MinecraftClient client, String nick, String address) {
        ServerInfo info = new ServerInfo(nick, address, ServerInfo.ServerType.OTHER);
        ConnectScreen.connect(screen, client, ServerAddress.parse(info.address), info, false, null);
    }

    private Path file() { return client.runDirectory.toPath().resolve("peaceful-favoritos.txt"); }

    @Override
    protected void init() {
        ServerList list = new ServerList(client);
        list.loadFile();
        all.clear();
        for (int i = 0; i < list.size(); i++) all.add(list.get(i));
        try { if (Files.exists(file())) stars.addAll(Files.readAllLines(file())); }
        catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
        for (ServerInfo s : all) status.computeIfAbsent(s.address, ServerStatus::query);
        if (opened == 0) opened = Util.getMeasuringTimeMs();
    }

    private List<ServerInfo> shown() {
        String q = query.toLowerCase();
        return all.stream().filter(s -> (s.name + " " + s.address).toLowerCase().contains(q))
                .sorted(Comparator.comparing((ServerInfo s) -> !stars.contains(s.address))).toList();
    }

    // grade: duas colunas quando cabe; a altura segue o total salvo, para a busca não mexer nos botões
    private int wide() { return Math.min(580, width - 40); }
    private int cols() { return wide() >= 480 ? 2 : 1; }
    private int cardWidth() { return (wide() - 8 * (cols() - 1)) / cols(); }
    private int rows() { return Math.max(1, Math.min((height - 136) / 62, Math.max(3, (all.size() + cols() - 1) / cols()))); }
    private int left() { return (width - wide()) / 2; }
    private int top() { return Math.max(14, (height - (rows() * 62 + 108)) / 2); }
    private int footer() { return top() + 74 + rows() * 62; }
    private int cardX(int i) { return left() + i % cols() * (cardWidth() + 8); }
    private int cardY(int i) { return top() + 66 + i / cols() * 62; }
    private int maxScroll() { return Math.max(0, (shown().size() + cols() - 1) / cols() - rows()); }
    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private void button(DrawContext ctx, String label, int x, int y, int w, int mx, int my) {
        boolean over = in(mx, my, x, y, w, 20);
        Ui.round(ctx, x, y, w, 20, 8, over ? 0x38FFFFFF : 0x14FFFFFF);
        Ui.outline(ctx, x, y, w, 20, 8, over ? 0x90FFFFFF : 0x30FFFFFF);
        center(ctx, label, x + w / 2, y + 6, 0xFFF4F6F5);
    }

    private static final Identifier FONT = Identifier.of("peaceful", "medium"), TITLE = Identifier.of("peaceful", "semi");
    private final Map<ServerStatus, Identifier> icons = new HashMap<>();
    private int textures;

    /** Fonte suave do mod; letras que ela não tem (outros alfabetos, símbolos) usam a do jogo. */
    private static Text styled(String s, Identifier font) {
        if (s.chars().anyMatch(c -> c > 0x24F)) return Text.literal(Lang.t(s));
        return Text.literal(Lang.t(s)).setStyle(Style.EMPTY.withFont(font));
    }
    /** A mensagem do servidor nas cores dele; corta no que couber. */
    private void motd(DrawContext ctx, String motd, int x, int y, int max, int base) {
        var line = Text.empty();
        for (Motd.Run run : Motd.runs(motd, base))
            for (int i = 0; i < run.text().length(); ) {
                int c = run.text().codePointAt(i);
                i += Character.charCount(c);
                // letras fora da fonte do mod usam a do jogo, uma a uma
                var one = Text.literal(new String(Character.toChars(c)));
                Style style = Style.EMPTY.withColor(net.minecraft.text.TextColor.fromRgb(run.color()));
                one.setStyle(c > 0x24F ? style : style.withFont(FONT));
                var next = line.copy().append(one);
                if (textRenderer.getWidth(next) > max) { ctx.drawText(textRenderer, line, x, y, 0xFF000000 | base, false); return; }
                line = next;
            }
        ctx.drawText(textRenderer, line, x, y, 0xFF000000 | base, false);
    }

    private int size(String s) { return textRenderer.getWidth(styled(s, FONT)); }
    private void write(DrawContext ctx, String s, int x, int y, int color) { ctx.drawText(textRenderer, styled(s, FONT), x, y, color, false); }
    private void center(DrawContext ctx, String s, int x, int y, int color) { write(ctx, s, x - size(s) / 2, y, color); }
    private String fit(String s, int max) {
        while (!s.isEmpty() && size(s) > max) s = s.substring(0, s.offsetByCodePoints(s.length(), -1));
        return s;
    }

    private Identifier texture(ServerStatus st) {
        return icons.computeIfAbsent(st, k -> {
            try {
                Identifier id = Identifier.of("peaceful", "server/" + textures++);
                client.getTextureManager().registerTexture(id, new NativeImageBackedTexture(NativeImage.read(new ByteArrayInputStream(k.icon))));
                return id;
            } catch (IOException e) { return Ui.menu("star"); }
        });
    }

    private void icon(DrawContext ctx, ServerInfo s, ServerStatus st, int x, int y) {
        Ui.round(ctx, x, y, 40, 40, 8, 0x50000000);
        if (st.icon == null) {
            String first = s.name.isEmpty() ? "?" : s.name.substring(0, s.name.offsetByCodePoints(0, 1)).toUpperCase();
            center(ctx, first, x + 20, y + 16, 0xFFF4F6F5);
        } else ctx.drawTexture(texture(st), x + 4, y + 4, 32, 32, 0, 0, ServerStatus.ICON, ServerStatus.ICON, ServerStatus.ICON, ServerStatus.ICON);
        Ui.outline(ctx, x, y, 40, 40, 8, 0x40FFFFFF);
    }

    private void card(DrawContext ctx, ServerInfo s, int x, int y, int w, float hover, boolean star) {
        ServerStatus st = status.get(s.address);
        Ui.round(ctx, x, y, w, 56, 10, (0x78 + Math.round(hover * 0x28)) << 24 | 0x101212);
        Ui.outline(ctx, x, y, w, 56, 10, (0x28 + Math.round(hover * 0x80) + (star ? 0x28 : 0)) << 24 | 0xFFFFFF);
        int line = Math.round((w - 24) * hover / 2);
        if (line > 0) Ui.round(ctx, x + w / 2 - line, y + 54, line * 2, 2, 1, 0xFFF4F6F5);
        icon(ctx, s, st, x + 8, y + 8);
        int tx = x + 56;
        ctx.drawText(textRenderer, styled(fit(s.name, w - 80), TITLE), tx, y + 8, 0xFFF4F6F5, false);
        ctx.drawTexture(Ui.menu(star ? "star" : "star_off"), x + w - 18, y + 7, 11, 11, 0, 0, 44, 44, 44, 44);
        String motd = !st.done ? "Consultando..." : !st.up ? "Sem resposta" : st.motd;
        motd(ctx, motd, tx, y + 23, w - 66, st.up ? 0xC3C9C7 : 0x7C8381);
        String count = st.up ? st.players + "/" + st.max + "  " + st.ping + " ms" : "";
        int right = x + w - 26 - size(count);
        write(ctx, fit(s.address, right - tx - 8), tx, y + 40, 0xFF7C8381);
        write(ctx, count, right, y + 40, 0xFFC3C9C7);
        int bars = !st.up ? 0 : st.ping < 60 ? 4 : st.ping < 120 ? 3 : st.ping < 250 ? 2 : 1;
        int wave = (int) (Util.getMeasuringTimeMs() / 150 % 4);
        for (int b = 0; b < 4; b++) {
            boolean lit = st.done ? b < bars : b == wave;
            Ui.round(ctx, x + w - 21 + b * 3, y + 45 - b * 2, 2, 3 + b * 2, 1, lit ? 0xFFF4F6F5 : 0x40FFFFFF);
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.drawTexture(MainMenu.FUNDO, 0, 0, width, height, 0, 0, 960, 540, 960, 540);
        ctx.fill(0, 0, width, height, 0x70000000);
        int x = left(), w = wide(), y = top(), h = footer() + 34 - y;
        Ui.round(ctx, x - 14, y - 8, w + 28, h + 8, 14, 0x80080909);
        Ui.outline(ctx, x - 14, y - 8, w + 28, h + 8, 14, 0x28FFFFFF);
        List<ServerInfo> list = shown();
        scroll = Math.min(scroll, maxScroll());
        long online = status.values().stream().filter(s -> s.up).count();
        ctx.drawText(textRenderer, styled("S E R V I D O R E S", TITLE), x, y + 6, 0xFFF4F6F5, false);
        String sum = online + " de " + all.size() + " online";
        write(ctx, sum, x + w - size(sum), y + 6, 0xFF9AA19F);
        ctx.fill(x, y + 20, x + w, y + 21, 0x28FFFFFF);
        Ui.round(ctx, x, y + 32, w - 88, 20, 8, 0x60000000);
        Ui.outline(ctx, x, y + 32, w - 88, 20, 8, query.isEmpty() ? 0x30FFFFFF : 0xA0FFFFFF);
        boolean blink = Util.getMeasuringTimeMs() / 500 % 2 == 0;
        write(ctx, query.isEmpty() ? "Digite para buscar" : query + (blink ? "_" : ""), x + 9, y + 38,
                query.isEmpty() ? 0xFF7C8381 : 0xFFF4F6F5);
        button(ctx, "Atualizar", x + w - 80, y + 32, 80, mx, my);
        long age = Util.getMeasuringTimeMs() - opened;
        int cw = cardWidth();
        for (int i = 0; i < rows() * cols() && i + scroll * cols() < list.size(); i++) {
            ServerInfo s = list.get(i + scroll * cols());
            float t = Math.max(0, Math.min(1, (age - i * 45) / 260f));
            if (t <= 0) continue;
            int cx = cardX(i), cy = cardY(i);
            boolean over = in(mx, my, cx, cy, cw, 56);
            glow[i % 512] += ((over ? 1 : 0) - glow[i % 512]) * Math.min(1, delta * .5f);
            int lift = Math.round((1 - t) * (1 - t) * 24) - Math.round(glow[i % 512] * 2);
            card(ctx, s, cx, cy + lift, cw, glow[i % 512], stars.contains(s.address));
        }
        if (maxScroll() > 0) {
            int track = rows() * 62 - 6, thumb = Math.max(12, track * rows() / (rows() + maxScroll()));
            int ty = y + 66 + (track - thumb) * scroll / maxScroll();
            Ui.round(ctx, x + w + 6, ty, 2, thumb, 1, 0x90FFFFFF);
        }
        if (list.isEmpty()) {
            center(ctx, all.isEmpty() ? "Nenhum servidor salvo" : "Nada encontrado", width / 2, y + 90, 0xFFF4F6F5);
            if (all.isEmpty()) center(ctx, "Adicione um pela lista completa", width / 2, y + 104, 0xFF9AA19F);
        }
        button(ctx, "Lista completa", width / 2 - 136, footer(), 132, mx, my);
        button(ctx, "Voltar", width / 2 + 4, footer(), 132, mx, my);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        if (in(mx, my, width / 2 - 136, footer(), 132, 20)) { client.setScreen(new MultiplayerScreen(this)); return true; }
        if (in(mx, my, width / 2 + 4, footer(), 132, 20)) { close(); return true; }
        if (in(mx, my, left() + wide() - 80, top() + 32, 80, 20)) {
            for (ServerInfo s : all) status.put(s.address, ServerStatus.query(s.address));
            return true;
        }
        List<ServerInfo> list = shown();
        for (int i = 0; i < rows() * cols() && i + scroll * cols() < list.size(); i++) {
            if (!in(mx, my, cardX(i), cardY(i), cardWidth(), 56)) continue;
            ServerInfo info = list.get(i + scroll * cols());
            if (mx >= cardX(i) + cardWidth() - 24 && my < cardY(i) + 24) {
                if (!stars.remove(info.address)) stars.add(info.address);
                try { Files.write(file(), stars); }
                catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
            } else ConnectScreen.connect(this, client, ServerAddress.parse(info.address), info, false, null);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr >= ' ' && query.length() < 40) { query += chr; scroll = 0; }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 259 && !query.isEmpty()) { query = query.substring(0, query.length() - 1); scroll = 0; return true; }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
