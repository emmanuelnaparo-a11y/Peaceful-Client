package peaceful;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

/** Desenhos do jogador: a mira (15x15) e as texturas de totem e espada (16x16), num pacote de recursos local. */
final class Arte {
    private static final String PACOTE = "Peaceful-Desenhos";
    private static int[] mira;

    private static Path arquivoMira() { return FabricLoader.getInstance().getConfigDir().resolve("peaceful-mira.png"); }
    private static Path pacote() { return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(PACOTE); }
    private static Path textura(String item) { return pacote().resolve("assets/minecraft/textures/item/" + item + ".png"); }

    static int[] mira() {
        if (mira == null) {
            mira = ler(arquivoMira(), 15);
            if (mira == null) { // começa como uma cruz
                mira = new int[225];
                for (int i = 4; i <= 10; i++) { mira[7 * 15 + i] = 0xFFFFFFFF; mira[i * 15 + 7] = 0xFFFFFFFF; }
            }
        }
        return mira;
    }

    private static int[] ler(Path p, int lado) {
        if (!Files.exists(p)) return null;
        try (var in = Files.newInputStream(p)) {
            BufferedImage img = ImageIO.read(in);
            if (img == null || img.getWidth() != img.getHeight()) return null;
            int n = img.getWidth();
            if (lado != 0 ? n != lado : n != 16 && n != 32 && n != 64) return null;   // lado 0 = item
            return img.getRGB(0, 0, n, n, null, 0, n);
        } catch (Exception e) { return null; }
    }

    private static void gravar(Path p, int[] px, int lado) throws java.io.IOException {
        Files.createDirectories(p.getParent());
        var img = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, lado, lado, px, 0, lado);
        ImageIO.write(img, "png", p.toFile());
    }

    static void salvarMira(int[] px) {
        mira = px.clone();
        try { gravar(arquivoMira(), px, 15); } catch (Exception e) { System.err.println("Peaceful mira: " + e.getMessage()); }
    }

    /** O desenho salvo ou, se não houver, a textura original do jogo. */
    static int[] item(String nome) {
        int[] salvo = ler(textura(nome), 0);
        return salvo != null ? salvo : original(nome);
    }

    static int[] original(String nome) {
        try (var in = MinecraftClient.class.getResourceAsStream("/assets/minecraft/textures/item/" + nome + ".png")) {
            BufferedImage img = ImageIO.read(in);
            return img.getRGB(0, 0, 16, 16, null, 0, 16);
        } catch (Exception e) { return new int[256]; }
    }

    private static Path arquivoModelo(String nome) { return pacote().resolve("assets/minecraft/models/item/" + nome + ".json"); }

    /** 0 normal, 1 grande, 2 enorme (conforme o modelo salvo). */
    static int tamanho(String nome) {
        try {
            String s = Files.readString(arquivoModelo(nome));
            return s.contains("\"peaceful_tamanho\":2") ? 2 : 1;
        } catch (Exception e) { return 0; }
    }

    /** Só muda o item na mão; no inventário continua igual. */
    private static void modelo(String nome, int tamanho) throws java.io.IOException {
        Path p = arquivoModelo(nome);
        if (tamanho == 0) { Files.deleteIfExists(p); return; }
        boolean espada = nome.endsWith("_sword");
        double k = tamanho == 1 ? 1.35 : 1.75;
        String terceira = espada ? vista(0, -90, 55, 0, 4, .5, .85 * k) : vista(0, 0, 0, 0, 3, 1, .55 * k);
        String terceiraE = espada ? vista(0, 90, -55, 0, 4, .5, .85 * k) : terceira;
        Files.createDirectories(p.getParent());
        Files.writeString(p, "{\"peaceful_tamanho\":" + tamanho + ",\"parent\":\"minecraft:item/" + (espada ? "handheld" : "generated")
                + "\",\"textures\":{\"layer0\":\"minecraft:item/" + nome + "\"},\"display\":{\"thirdperson_righthand\":" + terceira
                + ",\"thirdperson_lefthand\":" + terceiraE + ",\"firstperson_righthand\":" + vista(0, -90, 25, 1.13, 3.2, 1.13, .68 * k)
                + ",\"firstperson_lefthand\":" + vista(0, 90, -25, 1.13, 3.2, 1.13, .68 * k) + "}}");
    }

    private static String vista(int rx, int ry, int rz, double x, double y, double z, double s) {
        return "{\"rotation\":[" + rx + "," + ry + "," + rz + "],\"translation\":[" + x + "," + y + "," + z + "],\"scale\":[" + s + "," + s + "," + s + "]}";
    }

    static boolean salvarItem(MinecraftClient mc, String nome, int[] px, int tamanho) {
        try {
            gravar(textura(nome), px, (int) Math.sqrt(px.length));
            modelo(nome, tamanho);
            int formato;
            try (var in = MinecraftClient.class.getResourceAsStream("/version.json")) {
                var v = JsonParser.parseReader(new InputStreamReader(in)).getAsJsonObject().get("pack_version").getAsJsonObject();
                formato = v.get(v.has("resource") ? "resource" : "resource_major").getAsInt();
            }
            String faixa = formato >= 65 ? ",\"min_format\":" + formato + ",\"max_format\":" + formato : "";
            Files.writeString(pacote().resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":" + formato + faixa + ",\"description\":\"Desenhos do Peaceful\"}}");
            String id = "file/" + PACOTE;
            var lista = mc.options.resourcePacks;
            lista.remove(id);
            lista.add(id); // por último, para valer sobre os outros pacotes
            var gerente = mc.getResourcePackManager();
            gerente.scanPacks();
            gerente.setEnabledProfiles(lista);
            mc.options.write();
            mc.reloadResources();
            return true;
        } catch (Exception e) {
            System.err.println("Peaceful desenho: " + e.getMessage());
            return false;
        }
    }
}
