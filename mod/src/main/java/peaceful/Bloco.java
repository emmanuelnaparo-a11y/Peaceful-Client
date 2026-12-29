package peaceful;

import net.minecraft.client.gui.DrawContext;

/** Fundos do chat e do placar: o jogo pinta várias faixas retas; aqui o bloco ganha cantos redondos. */
public final class Bloco {
    public static final Bloco CHAT = new Bloco(), PLACAR = new Bloco(), TAB = new Bloco();
    private static boolean drawing;
    private int depth, min, max, lastMin = Integer.MIN_VALUE, lastMax = Integer.MIN_VALUE;

    public void begin() {
        if (depth++ == 0) { min = Integer.MAX_VALUE; max = Integer.MIN_VALUE; }
    }

    // o topo e a base do bloco vêm do quadro anterior (o jogo não avisa qual faixa é a última)
    public void end() {
        if (depth > 0 && --depth == 0 && min <= max) { lastMin = min; lastMax = max; }
    }

    /** true = a faixa já foi desenhada aqui. */
    public static boolean fill(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        // lista do Tab: cabeçalho, lista e rodapé são painéis separados; cada linha de jogador também
        if (TAB.depth > 0 && !drawing) {
            int tw = Math.abs(x2 - x1), th = Math.abs(y2 - y1);
            if (tw < 40 || th < 6) return false;
            drawing = true;
            try { Ui.round(ctx, Math.min(x1, x2), Math.min(y1, y2), tw, th, th > 10 || (color & 0xFFFFFF) == 0 ? 8 : 4, color); }
            finally { drawing = false; }
            return true;
        }
        Bloco b = CHAT.depth > 0 ? CHAT : PLACAR.depth > 0 ? PLACAR : null;
        int x = Math.min(x1, x2), y = Math.min(y1, y2), w = Math.abs(x2 - x1), h = Math.abs(y2 - y1);
        // só o fundo preto e largo; barra de rolagem e marcas coloridas ficam como estão
        if (b == null || drawing || (color & 0xFFFFFF) != 0 || w < 40 || h < 2) return false;
        b.min = Math.min(b.min, y);
        b.max = Math.max(b.max, y + h);
        boolean top = y == b.lastMin, bottom = y + h == b.lastMax;
        // folga de 3 em volta, para a curva não encostar no texto
        int up = top ? 3 : 0, down = bottom ? 3 : 0;
        drawing = true;
        try { Ui.roundEnds(ctx, x - 3, y - up, w + 6, h + up + down, 8, color, top, bottom); }
        finally { drawing = false; }
        return true;
    }
}
