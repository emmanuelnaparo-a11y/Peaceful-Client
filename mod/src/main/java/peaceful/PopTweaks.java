package peaceful;

/** Tamanho, posição e partículas da animação do totem. O som não muda. */
public final class PopTweaks {
    public static boolean unchanged() { return scale()==1f && side()==0 && down()==0; }
    public static boolean hidden() { return Module.POPTWEAKS.active() && scale() == 0; }
    public static float scale() { return Module.POPTWEAKS.active() ? Module.POPTWEAKS.number("tam") / 100f : 1; }
    public static boolean noParticles() { return Module.POPTWEAKS.active() && !Module.POPTWEAKS.is("part"); }
    /** -1, 0 ou 1 (direita). */
    public static int side() {
        if (!Module.POPTWEAKS.active()) return 0;
        String p = Module.POPTWEAKS.get("pos");
        return p.equals("esquerda") ? -1 : p.equals("direita") ? 1 : 0;
    }
    /** -1, 0 ou 1 (baixo). */
    public static int down() {
        if (!Module.POPTWEAKS.active()) return 0;
        String p = Module.POPTWEAKS.get("pos");
        return p.equals("cima") ? -1 : p.equals("baixo") ? 1 : 0;
    }
}
