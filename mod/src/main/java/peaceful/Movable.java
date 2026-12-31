package peaceful;

/** Partes do próprio jogo que o editor de HUD move. A posição é um desvio em fração da tela. */
public enum Movable {
    SCORE("Placar", 90, 80), BOSS("Barra de chefe", 182, 19), EFFECTS("Efeitos", 50, 26);

    public final String title;
    public final int w, h;
    public float dx, dy;
    int scale=100;
    int width(){return Math.round(w*scale/100f);}
    int height(){return Math.round(h*scale/100f);}

    Movable(String title, int w, int h) { this.title = title; this.w = w; this.h = h; }

    /** Canto de cima onde o jogo desenha, numa tela lógica sw x sh. */
    int homeX(int sw) { return this == SCORE ? sw - w - 3 : this == BOSS ? (sw - w) / 2 : sw - w - 2; }
    int homeY(int sh) { return this == SCORE ? (sh - h) / 2 : this == BOSS ? 3 : 1; }

    /** Leva o canto para (x, y) sem sair da tela; perto do lugar original, gruda nele. */
    void moveTo(double x, double y, int sw, int sh) {
        double nx = Math.max(0, Math.min(sw - width(), x)) - homeX(sw), ny = Math.max(0, Math.min(sh - height(), y)) - homeY(sh);
        dx = Math.abs(nx) < 4 ? 0 : (float) (nx / sw);
        dy = Math.abs(ny) < 4 ? 0 : (float) (ny / sh);
    }

    String line() { return "@mover " + name() + " " + dx + " " + dy + " " + scale; }

    static void resetAll() { for (Movable m : values()) {m.dx = m.dy = 0; m.scale=100;} }

    /** Aplica uma linha "@mover NOME dx dy"; false se ela não presta (vem de arquivo ou de código de outra pessoa). */
    static boolean load(String line) {
        try {
            String[] v = line.split(" ");
            if (!v[0].equals("@mover")) return false;
            Movable m = valueOf(v[1]);
            float x = Float.parseFloat(v[2]), y = Float.parseFloat(v[3]);
            if (!Float.isFinite(x) || !Float.isFinite(y)) return false;
            m.scale=v.length>4?Math.max(50,Math.min(200,Integer.parseInt(v[4]))):100;
            m.dx = Math.max(-1, Math.min(1, x));
            m.dy = Math.max(-1, Math.min(1, y));
            return true;
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) { return false; }
    }
}
