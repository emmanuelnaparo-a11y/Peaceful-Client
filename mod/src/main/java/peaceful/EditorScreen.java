package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Editor de desenho: serve para a mira, o totem e a espada. */
public class EditorScreen extends Screen {
    private static final Identifier FONT = Identifier.of("peaceful", "medium");
    private static final int[] CORES = {0xFFFFFFFF, 0xFFC0C0C0, 0xFF707070, 0xFF101010, 0xFFFF4040, 0xFFFF9A30, 0xFFFFE040, 0xFF40E060,
            0xFF40E0E0, 0xFF4070FF, 0xFFA050FF, 0xFFFF60C0, 0xFF8B5A2B, 0xFF4A2E12, 0xFF1F6B3A, 0x80FFFFFF};
    private static final String[] ESPADAS = {"wooden_sword", "stone_sword", "iron_sword", "golden_sword", "diamond_sword", "netherite_sword"};
    private static final String[] NOMES = {"Madeira", "Pedra", "Ferro", "Ouro", "Diamante", "Netherite"};
    private static final String[] BOTOES = {"Pintar", "Apagar", "Balde", "Limpar", "Original", "Salvar", "Voltar"};

    private final Screen parent;
    private int tipo; // 0 mira, 1 totem, 2 espada
    private final java.util.Map<String, int[]> rascunhos = new java.util.HashMap<>();
    private int lado, material = 4, cor = 0xFFFFFFFF, ferramenta, pincel = 1, tamanho, antes = -1;
    private int[] px;
    private String aviso = "";

    EditorScreen(Screen parent, int tipo) {
        super(Text.literal("Editor"));
        this.parent = parent;
        this.tipo = tipo;
        carregar();
    }

    private String item() { return tipo == 1 ? "totem_of_undying" : ESPADAS[material]; }
    private void carregar() {
        px = tipo == 0 ? Arte.mira().clone() : rascunhos.containsKey(item()) ? rascunhos.get(item()) : Arte.item(item());
        lado = (int) Math.sqrt(px.length);
        if (tipo != 0) tamanho = Arte.tamanho(item());
    }

    /** Amplia sem perder nada; ao reduzir, fica o pixel do canto de cada bloco. */
    private static int[] redimensionar(int[] de, int n) {
        int m = (int) Math.sqrt(de.length);
        int[] para = new int[n * n];
        for (int y = 0; y < n; y++)
            for (int x = 0; x < n; x++) para[y * n + x] = de[y * m / n * m + x * m / n];
        return para;
    }
    private void trocar(int novoTipo, int novoMaterial) {
        if (tipo != 0) rascunhos.put(item(), px);
        tipo = novoTipo;
        material = novoMaterial;
        carregar();
        aviso = "";
    }

    private int cel() { return Math.max(3, Math.min(28, Math.min((height - 60) / lado, (width - 190) / lado))); }
    private int gx() { return (width - lado * cel() - 150) / 2; }
    private int gy() { return (height - lado * cel()) / 2 + 8; }
    private int lx() { return gx() + lado * cel() + 18; }

    private static Text estilo(String s) { return Text.literal(Lang.t(s)).setStyle(Style.EMPTY.withFont(FONT)); }
    private void texto(DrawContext ctx, String s, int x, int y, int c) { ctx.drawText(textRenderer, estilo(s), x, y, c, false); }
    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private void tela(DrawContext ctx, int x, int y, int c) {
        ctx.fill(x, y, x + lado * c, y + lado * c, 0xFF232629);
        int q = Math.max(1, lado / 16);   // xadrez do fundo
        for (int j = 0; j < lado; j += q)
            for (int i = j / q % 2 * q; i < lado; i += 2 * q)
                ctx.fill(x + i * c, y + j * c, x + Math.min(lado, i + q) * c, y + Math.min(lado, j + q) * c, 0xFF2A2D30);
        for (int j = 0; j < lado; j++)
            for (int i = 0, f; i < lado; i = f) {   // pixels iguais lado a lado viram um desenho só
                int p = px[j * lado + i];
                for (f = i + 1; f < lado && px[j * lado + f] == p; f++) { }
                if ((p >>> 24) != 0) ctx.fill(x + i * c, y + j * c, x + f * c, y + (j + 1) * c, p);
            }
    }

    private void botao(DrawContext ctx, String s, int bx, int by) {
        Ui.round(ctx, bx, by, 120, 17, 8, 0x18FFFFFF);
        texto(ctx, s, bx + 8, by + 5, 0xFFF4F6F5);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0xE008090A);
        int c = cel(), x = gx(), y = gy(), t = lado * c;
        Ui.round(ctx, x - 14, y - 26, t + 180, t + 44, 14, 0xF0121416);
        texto(ctx, tipo == 0 ? "Minha mira" : tipo == 1 ? "Meu totem" : "Minha espada", x, y - 17, 0xFFF4F6F5);
        ctx.draw(() -> tela(ctx, x, y, c));   // tudo num envio só: 64x64 não pesa
        for (int i = 0; i < CORES.length; i++) {
            int cx = lx() + i % 8 * 15, cy = y + i / 8 * 15;
            if (CORES[i] == cor) Ui.round(ctx, cx - 1, cy - 1, 15, 15, 7, 0xFFFFFFFF);
            Ui.round(ctx, cx + 1, cy + 1, 11, 11, 5, CORES[i]);
        }
        for (int i = 0; i < BOTOES.length; i++) {
            int bx = lx() + i % 2 * 62, by = y + 36 + i / 2 * 21;
            boolean marcado = i == ferramenta;
            Ui.round(ctx, bx, by, 58, 17, 8, marcado ? 0xFFF4F6F5 : in(mx, my, bx, by, 58, 17) ? 0x38FFFFFF : 0x18FFFFFF);
            texto(ctx, BOTOES[i], bx + (58 - textRenderer.getWidth(estilo(BOTOES[i]))) / 2, by + 5, marcado ? 0xFF101114 : 0xFFF4F6F5);
        }
        if (tipo != 0) {
            for (int i = 0; i < 2; i++) {
                int bx = lx() + i * 62;
                boolean marcado = tipo == i + 1;
                String nome = i == 0 ? "Totem" : "Espada";
                Ui.round(ctx, bx, y + 122, 58, 17, 8, marcado ? 0xFFF4F6F5 : 0x18FFFFFF);
                texto(ctx, nome, bx + (58 - textRenderer.getWidth(estilo(nome))) / 2, y + 127, marcado ? 0xFF101114 : 0xFFF4F6F5);
            }
        }
        if (tipo == 2) {
            botao(ctx, "Material: " + Lang.t(NOMES[material]), lx(), y + 143);
        }
        if (tipo != 0) {
            botao(ctx, "Pixels: " + lado + " x " + lado, lx(), y + 164);
            botao(ctx, "Pincel: " + pincel, lx(), y + 185);
            botao(ctx, "Na mão: " + Lang.t(new String[]{"Normal", "Grande", "Enorme"}[tamanho]), lx(), y + 206);
        }
        texto(ctx, aviso, x, y + t + 5, 0xFF9AA09E);
    }

    private boolean pintar(double mx, double my) {
        int c = cel();
        if (!in(mx, my, gx(), gy(), lado * c, lado * c)) { antes = -1; return false; }
        int x = (int) (mx - gx()) / c, y = (int) (my - gy()) / c;
        if (ferramenta == 2) balde(y * lado + x, px[y * lado + x], cor);
        else {   // liga com o ponto anterior, para o arrasto rápido não deixar falhas
            int x0 = antes < 0 ? x : antes % lado, y0 = antes < 0 ? y : antes / lado, n = Math.max(1, Math.max(Math.abs(x - x0), Math.abs(y - y0)));
            for (int i = 0; i <= n; i++) ponto(x0 + Math.round((x - x0) * i / (float) n), y0 + Math.round((y - y0) * i / (float) n));
        }
        antes = y * lado + x;
        aviso = "";
        return true;
    }

    private void ponto(int x, int y) {
        for (int j = y; j < Math.min(lado, y + pincel); j++)
            for (int i = x; i < Math.min(lado, x + pincel); i++) px[j * lado + i] = ferramenta == 1 ? 0 : cor;
    }

    private void balde(int i, int de, int para) {
        if (de == para) return;
        var fila = new java.util.ArrayDeque<Integer>();
        fila.add(i);
        while (!fila.isEmpty()) {
            int p = fila.pop();
            if (px[p] != de) continue;
            px[p] = para;
            if (p % lado > 0) fila.add(p - 1);
            if (p % lado < lado - 1) fila.add(p + 1);
            if (p >= lado) fila.add(p - lado);
            if (p < lado * (lado - 1)) fila.add(p + lado);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        antes = -1;
        if (pintar(mx, my)) return true;
        for (int i = 0; i < CORES.length; i++)
            if (in(mx, my, lx() + i % 8 * 15, gy() + i / 8 * 15, 14, 14)) { cor = CORES[i]; if (ferramenta == 1) ferramenta = 0; return true; }
        for (int i = 0; i < BOTOES.length; i++) {
            if (!in(mx, my, lx() + i % 2 * 62, gy() + 36 + i / 2 * 21, 58, 17)) continue;
            if (i < 3) ferramenta = i;
            else if (i == 3) px = new int[lado * lado];
            else if (i == 4) px = tipo == 0 ? new int[lado * lado] : redimensionar(Arte.original(item()), lado);
            else if (i == 5) {
                if (tipo == 0) {
                    Arte.salvarMira(px);
                    Module m = Module.CROSSHAIR;
                    var formas = java.util.Arrays.asList(m.options.get("shape").values());
                    m.values.put("shape", formas.indexOf("desenho"));
                    m.on = true;
                    Peaceful.save();
                    aviso = "Salva e ligada";
                } else aviso = Arte.salvarItem(client, item(), px, tamanho) ? "Salvo" : "Não deu para salvar";
            } else close();
            return true;
        }
        for (int i = 0; i < 2 && tipo != 0; i++)
            if (in(mx, my, lx() + i * 62, gy() + 122, 58, 17)) { if (tipo != i + 1) trocar(i + 1, material); return true; }
        if (tipo == 2 && in(mx, my, lx(), gy() + 143, 120, 17)) { trocar(2, (material + 1) % ESPADAS.length); return true; }
        if (tipo != 0 && in(mx, my, lx(), gy() + 164, 120, 17)) {
            px = redimensionar(px, lado == 64 ? 16 : lado * 2);
            lado = (int) Math.sqrt(px.length);
            aviso = lado == 16 ? "Reduzido: detalhes finos se perdem" : "";
            return true;
        }
        if (tipo != 0 && in(mx, my, lx(), gy() + 185, 120, 17)) { pincel = pincel % 4 + 1; return true; }
        if (tipo != 0 && in(mx, my, lx(), gy() + 206, 120, 17)) { tamanho = (tamanho + 1) % 3; aviso = "Aperte Salvar"; return true; }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        return button == 0 && ferramenta != 2 && pintar(mx, my);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
