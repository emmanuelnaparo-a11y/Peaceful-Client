package peaceful;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Idiomas: o texto em português é a chave; assets/peaceful/idiomas.tsv traz inglês e espanhol. */
public final class Lang {
    private static final Map<String, String[]> T = new HashMap<>();

    static {
        try (var in = Lang.class.getResourceAsStream("/assets/peaceful/idiomas.tsv")) {
            for (String l : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\r?\n")) {
                String[] p = l.split("\t");
                if (p.length == 3) T.put(p[0], new String[] {p[1], p[2]});
            }
        } catch (Exception e) {
            System.err.println("Peaceful: idiomas: " + e);
        }
    }

    private static final Map<String, String> PRONTO = new HashMap<>();   // evita refazer a cada quadro
    private static String ultimo = "";

    public static String t(String s) {
        String idioma = Module.MENUS.get("idioma");
        if (idioma.equals("Português")) return s;
        if (!idioma.equals(ultimo) || PRONTO.size() > 2000) { PRONTO.clear(); ultimo = idioma; }
        String pronto = PRONTO.get(s);
        if (pronto != null) return pronto;
        int i = idioma.equals("Español") ? 1 : 0;
        var v = T.get(s);
        String r = v != null ? v[i] : s;
        if (v == null) {
            for (var e : T.entrySet()) {   // pedaços de textos montados, ex.: "3 módulos ligados"
                String k = e.getKey();
                if ((k.startsWith(" ") && r.endsWith(k)) || (k.endsWith(" ") && r.startsWith(k))) r = r.replace(k, e.getValue()[i]);
            }
        }
        PRONTO.put(s, r);
        return r;
    }
}
