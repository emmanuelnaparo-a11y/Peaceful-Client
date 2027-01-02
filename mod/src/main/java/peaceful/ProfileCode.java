package peaceful;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * Perfil em código para mandar a outra pessoa: módulos, ajustes e posições do HUD.
 * Teclas, atalhos e favoritos ficam de fora. O código vem de fora: tudo é conferido e limitado.
 * Linha compacta: NOME ligado tamanho x y chave=índice...
 */
final class ProfileCode {
    static final String MARK = "@compartilhado", PREFIX = "PAZ1-";
    private static final int MAX_CODE = 8000, MAX_TEXT = 32768;

    private record Entry(Module m, boolean on, int scale, float x, float y, List<String> values) {
        String line() {
            return m.name() + " " + on + " " + scale + " " + x + " " + y + (values.isEmpty() ? "" : " " + String.join(" ", values));
        }
    }

    private static float unit(String s) {
        float f = Float.parseFloat(s);
        if (!Float.isFinite(f)) throw new IllegalArgumentException(s);
        return Math.max(0, Math.min(1, f));
    }

    /** Lê uma linha compacta; null se não der para confiar nela. */
    private static Entry parse(String line) {
        try {
            String[] v = line.split(" ");
            Module m = Module.valueOf(v[0]);
            if (!v[1].equals("true") && !v[1].equals("false")) return null;
            int scale = Math.max(50, Math.min(200, Integer.parseInt(v[2])));
            List<String> values = new ArrayList<>();
            for (int i = 5; i < v.length; i++) {
                String[] kv = v[i].split("=");
                Module.Opt o = m.options.get(kv[0]);
                if (o == null) continue;
                int n = Math.floorMod(Integer.parseInt(kv[1]), o.values().length);
                if (n != 0) values.add(kv[0] + "=" + n);
            }
            return new Entry(m, Boolean.parseBoolean(v[1]), scale, unit(v[3]), unit(v[4]), values);
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) { return null; }
    }

    private static boolean checkMove(String line) {
        float[] keep = new float[Movable.values().length * 2];
        for (Movable m : Movable.values()) { keep[m.ordinal() * 2] = m.dx; keep[m.ordinal() * 2 + 1] = m.dy; }
        boolean good = Movable.load(line);
        for (Movable m : Movable.values()) { m.dx = keep[m.ordinal() * 2]; m.dy = keep[m.ordinal() * 2 + 1]; }
        return good;
    }

    /** Recebe as linhas de um arquivo de perfil (completo ou já compartilhado). */
    static String encode(List<String> file) {
        boolean shared = !file.isEmpty() && file.get(0).equals(MARK);
        StringBuilder text = new StringBuilder();
        for (String line : file) {
            if (line.startsWith("@sprint ")) {text.append(SprintLabel.line(line.substring(8))).append('\n');continue;}
            if (line.startsWith("@mover ")) { text.append(line).append('\n'); continue; }
            if (line.startsWith("@")) continue;
            if (!shared) { // tira favorito e atalho
                String[] v = line.split(" ");
                if (v.length < 7) continue;
                List<String> keep = new ArrayList<>(List.of(v));
                keep.subList(2, 4).clear();
                line = String.join(" ", keep);
            }
            Entry e = parse(line);
            if (e != null && !e.m.isDefault(e.on, e.scale, e.x, e.y, e.values.isEmpty())) text.append(e.line()).append('\n');
        }
        Deflater d = new Deflater(Deflater.BEST_COMPRESSION);
        d.setInput(text.toString().getBytes(StandardCharsets.UTF_8));
        d.finish();
        var out = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        while (!d.finished()) out.write(buf, 0, d.deflate(buf));
        d.end();
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    /** Linhas do arquivo de um perfil recebido, ou null se o código não presta. */
    static List<String> decode(String code) {
        if (code == null) return null;
        code = code.replaceAll("\\s", ""); // chats quebram o código em linhas
        if (!code.startsWith(PREFIX) || code.length() > MAX_CODE) return null;
        Inflater in = new Inflater();
        try {
            in.setInput(Base64.getUrlDecoder().decode(code.substring(PREFIX.length())));
            var out = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            while (!in.finished()) {
                int n = in.inflate(buf);
                if (n == 0 && !in.finished()) return null; // cortado ou estragado
                out.write(buf, 0, n);
                if (out.size() > MAX_TEXT) return null;
            }
            String text = out.toString(StandardCharsets.UTF_8);
            List<String> lines = new ArrayList<>(List.of(MARK));
            for (String line : text.split("\n")) {
                if (line.startsWith("@sprint ")) {lines.add(SprintLabel.line(line.substring(8)));continue;}
                if (line.startsWith("@mover ")) { // confere sem mexer nas posições atuais
                    if (checkMove(line)) lines.add(line);
                    continue;
                }
                Entry e = parse(line);
                if (e != null) lines.add(e.line());
            }
            return lines.size() == 1 && !text.isEmpty() ? null : lines;
        } catch (IllegalArgumentException | DataFormatException e) {
            return null;
        } finally {
            in.end();
        }
    }

    /** Aplica um perfil recebido: o que não vier volta ao padrão; teclas e favoritos ficam. */
    static void apply(List<String> file) {
        for (Module m : Module.values()) m.resetLook();
        Movable.resetAll();
        SprintLabel.restore(file);
        for (String line : file) {
            if (line.startsWith("@mover ")) { Movable.load(line); continue; }
            Entry e = parse(line);
            if (e == null) continue;
            e.m.on = e.on;
            e.m.scale = e.scale;
            e.m.px = e.x;
            e.m.py = e.y;
            for (String kv : e.values) {
                String[] p = kv.split("=");
                if(e.m==Module.SPRINT&&p[0].equals("ind")&&file.stream().noneMatch(v->v.startsWith("@sprint ")))continue;
                e.m.values.put(p[0], Integer.parseInt(p[1]));
            }
        }
    }
}
