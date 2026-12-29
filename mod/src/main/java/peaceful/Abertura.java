package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.List;

/** Desenho da abertura. Só fill(): fontes e texturas ainda não carregaram. Tudo suavizado nos pixels reais. */
public final class Abertura {
    /** false depois da primeira carga: recarregar no meio do jogo não repete a abertura. */
    public static boolean primeira = true;

    // letras em traço fino, altura 100. Cada linha é uma sequência de pontos x,y
    private static final float[][][] LETRAS = new float[8][][];
    private static final float[] LARGURA = {64, 54, 64, 74, 54, 52, 62, 50};
    static {
        float[][] e = {{52, 0, 0, 0, 0, 100, 52, 100}, {0, 49, 44, 49}};
        LETRAS[0] = new float[][]{{0, 100, 0, 0}, junta(new float[]{0, 0}, arco(36, 28, 28, 28, -90, 90), new float[]{0, 56})};
        LETRAS[1] = e;
        LETRAS[2] = new float[][]{{0, 100, 32, 0, 64, 100}, {13, 67, 51, 67}};
        LETRAS[3] = new float[][]{arco(50, 50, 50, 50, 42, 318)};
        LETRAS[4] = e;
        LETRAS[5] = new float[][]{{50, 0, 0, 0, 0, 100}, {0, 49, 42, 49}};
        LETRAS[6] = new float[][]{junta(new float[]{0, 0}, arco(31, 69, 31, 31, 180, 0), new float[]{62, 0})};
        LETRAS[7] = new float[][]{{0, 0, 0, 100, 50, 100}};
    }
    private static final float[][] TORII = {arco(50, -58, 82, 78, 128, 52), {14, 32, 86, 32}, {29, 18, 24, 90}, {71, 18, 76, 90}, {50, 20, 50, 32}};
    private static final float[] GROSSURA = {9, 5, 7, 7, 4};

    private static float[] arco(float cx, float cy, float rx, float ry, float de, float ate) {
        float[] p = new float[50];
        for (int i = 0; i < 25; i++) {
            double a = Math.toRadians(de + (ate - de) * i / 24.0);
            p[i * 2] = cx + rx * (float) Math.cos(a);
            p[i * 2 + 1] = cy + ry * (float) Math.sin(a);
        }
        return p;
    }

    private static float[] junta(float[]... partes) {
        int n = 0, i = 0;
        for (float[] p : partes) n += p.length;
        float[] tudo = new float[n];
        for (float[] p : partes) { System.arraycopy(p, 0, tudo, i, p.length); i += p.length; }
        return tudo;
    }

    private static int feitoPara;
    private static List<int[]>[] letras;
    private static List<int[]> torii;

    /** Transforma as linhas em faixas {x, y, largura, opacidade}, uma vez por tamanho de janela. */
    private static List<int[]> formar(float[][] linhas, float[] grossuras, float grossura, float u) {
        float x0 = 1e9f, y0 = 1e9f, x1 = -1e9f, y1 = -1e9f;
        for (float[] l : linhas)
            for (int i = 0; i < l.length; i += 2) {
                x0 = Math.min(x0, l[i]); x1 = Math.max(x1, l[i]);
                y0 = Math.min(y0, l[i + 1]); y1 = Math.max(y1, l[i + 1]);
            }
        int ax = (int) Math.floor(x0 * u - 12), ay = (int) Math.floor(y0 * u - 12), bx = (int) Math.ceil(x1 * u + 12), by = (int) Math.ceil(y1 * u + 12);
        float[] mapa = new float[(bx - ax) * (by - ay)];
        for (int k = 0; k < linhas.length; k++) {
            float[] l = linhas[k];
            float raio = Math.max(.6f, (grossuras == null ? grossura : grossuras[k]) * u / 2);
            for (int i = 0; i + 3 < l.length; i += 2) {
                float px = l[i] * u, py = l[i + 1] * u, dx = l[i + 2] * u - px, dy = l[i + 3] * u - py, q = dx * dx + dy * dy;
                int de = Math.max(ay, (int) (Math.min(py, py + dy) - raio - 1)), ate = Math.min(by, (int) (Math.max(py, py + dy) + raio + 2));
                int esq = Math.max(ax, (int) (Math.min(px, px + dx) - raio - 1)), dir = Math.min(bx, (int) (Math.max(px, px + dx) + raio + 2));
                for (int y = de; y < ate; y++)
                    for (int x = esq; x < dir; x++) {
                        float t = q == 0 ? 0 : Math.max(0, Math.min(1, ((x + .5f - px) * dx + (y + .5f - py) * dy) / q));
                        float c = raio + .5f - (float) Math.hypot(x + .5f - px - t * dx, y + .5f - py - t * dy);
                        int n = (y - ay) * (bx - ax) + (x - ax);
                        if (c > mapa[n]) mapa[n] = Math.min(1, c);
                    }
            }
        }
        List<int[]> faixas = new ArrayList<>();
        for (int y = 0; y < by - ay; y++)
            for (int x = 0, f; x < bx - ax; x = f) {
                int a = Math.round(mapa[y * (bx - ax) + x] * 15);
                for (f = x + 1; f < bx - ax && Math.round(mapa[y * (bx - ax) + f] * 15) == a; f++) { }
                if (a > 0) faixas.add(new int[]{ax + x, ay + y, f - x, a * 17});
            }
        return faixas;
    }

    private static void pintar(DrawContext ctx, List<int[]> faixas, int x, int y, float alfa, int cor) {
        for (int[] f : faixas) {
            int a = (int) (f[3] * alfa);
            if (a > 3) ctx.fill(x + f[0], y + f[1], x + f[0] + f[2], y + f[1] + 1, a << 24 | cor);
        }
    }

    private static float suave(float t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    /** w, h em unidades da interface; ms desde o começo. */
    public static void desenhar(DrawContext ctx, int w, int h, long ms) {
        int s = Math.max(1, (int) Math.round((double) MinecraftClient.getInstance().getWindow().getScaleFactor()));
        int pw = w * s, ph = h * s;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 500);   // acima de qualquer tela que esteja atrás
        ctx.getMatrices().scale(1f / s, 1f / s, 1);
        ctx.draw(() -> cena(ctx, pw, ph, ms));
        ctx.getMatrices().pop();
    }

    @SuppressWarnings("unchecked")
    private static void cena(DrawContext ctx, int pw, int ph, long ms) {
        ctx.fill(0, 0, pw, ph, 0xFF08090A);
        int cor = Theme.tint(0xFFF4F6F5) & 0xFFFFFF;
        float u = Math.min(ph * .00078f, pw * .00044f);   // unidade das letras (altura = 100u)
        float cheia = 0, vao = 46;
        for (float l : LARGURA) cheia += l + vao;
        cheia -= vao;
        if (primeira) {
            if (feitoPara != pw * 31 + ph) {
                feitoPara = pw * 31 + ph;
                letras = new List[8];
                for (int i = 0; i < 8; i++) letras[i] = formar(LETRAS[i], null, 7, u);
                torii = formar(TORII, GROSSURA, 0, u * 1.5f);
            }
            float t = suave(ms / 700f);
            pintar(ctx, torii, Math.round(pw / 2f - 75 * u), Math.round(ph / 2f - (215 + (1 - t) * 24) * u), t, cor);
            float x = (pw - cheia * u) / 2;
            for (int i = 0; i < 8; i++) {
                float k = suave((ms - 200 - i * 75) / 600f);
                pintar(ctx, letras[i], Math.round(x), Math.round(ph / 2f + (-20 + (1 - k) * 26) * u), k, cor);
                x += (LARGURA[i] + vao) * u;
            }
        }
        // linha de carregamento: fina, com um brilho que desliza
        int largura = Math.round((primeira ? cheia * .5f : 300) * u), alto = Math.max(2, Math.round(3 * u));
        int x = (pw - largura) / 2, y = Math.round(ph / 2f + (primeira ? 138 : 0) * u);
        ctx.fill(x, y, x + largura, y + alto, 0x22FFFFFF);
        float centro = (ms % 1500) / 1500f * 1.4f - .2f;
        for (int i = 0; i < largura; i += 4) {
            float d = Math.abs((i + 2f) / largura - centro) / .22f;
            if (d < 1) ctx.fill(x + i, y, x + Math.min(largura, i + 4), y + alto, (int) (255 * (1 - d * d)) << 24 | cor);
        }
    }
}
