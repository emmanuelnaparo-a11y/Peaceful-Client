package peaceful;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.util.InputUtil;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Perfis do usuário: módulos, ajustes, posições do HUD e teclas, um arquivo por nome. */
final class Profiles {
    static final int MAX = 8;
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("peaceful-perfis");

    /** Só letras, números, espaço, hífen e sublinhado: o nome vira nome de arquivo. */
    static String clean(String name) { return name.replaceAll("[^\\p{L}\\p{N} _-]", "").trim(); }

    static List<String> list() {
        if (!Files.isDirectory(DIR)) return List.of();
        try (var files = Files.list(DIR)) {
            return files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".txt"))
                    .map(n -> n.substring(0, n.length() - 4)).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        } catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); return List.of(); }
    }

    private static Path file(String name) { return DIR.resolve(name + ".txt"); }

    static boolean save(String name) {
        List<String> lines = new ArrayList<>(Peaceful.lines());
        for (int i = 0; i < Keys.main.length; i++)
            lines.add("@tecla " + i + " " + KeyBindingHelper.getBoundKeyOf(Keys.main[i]).getTranslationKey());
        try {
            Files.createDirectories(DIR);
            Files.write(file(name), lines);
            return true;
        } catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); return false; }
    }

    static boolean use(String name) {
        try {
            List<String> modules = new ArrayList<>();
            List<String> all = Files.readAllLines(file(name));
            if (!all.isEmpty() && all.get(0).equals(ProfileCode.MARK)) {
                ProfileCode.apply(all);
                Peaceful.save();
                return true;
            }
            for (String line : all) {
                if (!line.startsWith("@tecla ")) { modules.add(line); continue; }
                String[] v = line.split(" ");
                try {
                    Keys.set(Integer.parseInt(v[1]), InputUtil.fromTranslationKey(v[2]));
                } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) { System.err.println("Peaceful: linha ignorada " + line); }
            }
            Peaceful.apply(modules);
            Peaceful.save();
            return true;
        } catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); return false; }
    }

    /** Código do perfil salvo, ou null se não der para ler. */
    static String code(String name) {
        try { return ProfileCode.encode(Files.readAllLines(file(name))); }
        catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); return null; }
    }

    /** Guarda um perfil recebido sem aplicar e sem passar por cima de outro. Devolve o nome, ou null. */
    static String add(String wanted, List<String> lines) {
        String base = clean(wanted).isEmpty() ? "Importado" : clean(wanted), name = base;
        List<String> used = list();
        for (int i = 2; used.stream().anyMatch(name::equalsIgnoreCase); i++)
            name = base.substring(0, Math.min(base.length(), 14)) + " " + i;
        try {
            Files.createDirectories(DIR);
            Files.write(file(name), lines);
            return name;
        } catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); return null; }
    }

    static void delete(String name) {
        try { Files.deleteIfExists(file(name)); } catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
    }
}
