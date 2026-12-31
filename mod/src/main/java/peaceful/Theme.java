package peaceful;

/** Temas: troca o branco da interface pela cor escolhida. Desligado, nada muda. */
public final class Theme {
    private static final int[] TONES = {0, 0xF4F6F5, 0xFF5A5A, 0xFF9A30, 0xFFE040, 0x50E070, 0x50E0E0, 0x6090FF, 0xB070FF, 0xFF70C8};

    static boolean global() {
        Module m=Module.THEMES;
        return m.active() && (m.is("globalRGB") || m.get("cor").equals("rainbow"));
    }
    static int accent(int color) {
        return global() ? (color & 0xff000000) | rgb() : color;
    }
    static int rgb() {
        Module m = Module.THEMES;
        int i = Math.floorMod(m.values.get("cor"), m.options.get("cor").values().length);
        float strength = m.number("forca") / 100f;
        if (i == 0 || m.is("globalRGB")) return java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, strength, 1) & 0xFFFFFF;
        if (i == TONES.length) return java.awt.Color.HSBtoRGB(m.number("hue") / 360f, strength, 1) & 0xFFFFFF;
        return TONES[i];
    }

    /** Só o branco vira cor; fundos escuros e textos cinza ficam como estão. A transparência é mantida. */
    /** Momento em que a abertura acabou, para o menu clarear a partir do escuro. */
    public static long introFim;

    public static int tint(int argb) {
        if (!Module.THEMES.active() || (argb >> 16 & 255) < 0xE8 || (argb >> 8 & 255) < 0xE8 || (argb & 255) < 0xE8) return argb;
        return argb & 0xFF000000 | rgb();
    }
}
