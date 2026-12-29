package peaceful;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

/**
 * Barra de itens e avisos redondos na 1.19.2 a 1.20.1, sem mixin: amplia 4x a textura do próprio jogo
 * e troca só os pedaços da barra e dos avisos. Se algo falhar, fica o visual original.
 */
final class HudAntigo {
    private static final int SIZE = 1024;
    // x, y, largura e altura na textura de 256x256
    private static final int[][] WIDGETS = {{0, 0, 182, 22}, {0, 22, 24, 22}, {24, 22, 29, 24}, {53, 22, 29, 24}};
    private static final int[][] TOASTS = {{0, 0, 160, 32}, {0, 32, 160, 32}, {0, 64, 160, 32}, {0, 96, 160, 32}};
    private static final int[][] ICONS = {{16, 0, 9, 9}, {16, 9, 9, 9}, {16, 18, 9, 9}, {16, 27, 9, 9}, {16, 45, 9, 9}, {25, 0, 9, 9}, {25, 9, 9, 9}, {25, 18, 9, 9}, {25, 27, 9, 9}, {25, 45, 9, 9}, {34, 9, 9, 9}, {52, 0, 9, 9}, {52, 9, 9, 9}, {52, 27, 9, 9}, {52, 45, 9, 9}, {61, 0, 9, 9}, {61, 27, 9, 9}, {61, 45, 9, 9}, {70, 0, 9, 9}, {70, 45, 9, 9}, {79, 0, 9, 9}, {79, 45, 9, 9}, {88, 0, 9, 9}, {88, 9, 9, 9}, {88, 27, 9, 9}, {88, 45, 9, 9}, {97, 0, 9, 9}, {97, 9, 9, 9}, {97, 27, 9, 9}, {97, 45, 9, 9}, {106, 0, 9, 9}, {106, 45, 9, 9}, {115, 0, 9, 9}, {115, 45, 9, 9}, {124, 0, 9, 9}, {124, 45, 9, 9}, {133, 0, 9, 9}, {133, 27, 9, 9}, {133, 45, 9, 9}, {142, 0, 9, 9}, {142, 45, 9, 9}, {151, 0, 9, 9}, {151, 45, 9, 9}, {160, 0, 9, 9}, {160, 45, 9, 9}, {169, 0, 9, 9}, {169, 45, 9, 9}, {178, 0, 9, 9}, {178, 45, 9, 9}, {187, 0, 9, 9}, {187, 45, 9, 9}, {0, 64, 182, 5}, {0, 69, 182, 5}, {0, 74, 182, 5}, {0, 84, 182, 5}, {0, 89, 182, 5}};
    private static final int[][] BARS = {{0, 0, 182, 70}};
    private static final Set<String> changed = new HashSet<>();

    static void register() {
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() { return new Identifier("peaceful", "hud_antigo"); }

            @Override
            public void reload(ResourceManager manager) {
                replace(manager, "widgets", WIDGETS);
                replace(manager, "toasts", TOASTS);
                replace(manager, "icons", ICONS);
                replace(manager, "bars", BARS);
            }
        });
    }

    private static void replace(ResourceManager manager, String name, int[][] areas) {
        var id = new Identifier("minecraft", "textures/gui/" + name + ".png");
        var textures = MinecraftClient.getInstance().getTextureManager();
        try {
            var original = manager.getResource(id).orElseThrow();
            String pack = original.getResourcePackName();
            // Mesclar só os quatro recortes da hotbar, inclusive sobre packs externos.
            if (!name.equals("widgets") && (pack.startsWith("file/") || pack.startsWith("server"))) {
                if (changed.remove(name)) textures.registerTexture(id, new ResourceTexture(id));
                return;
            }
            var mine = manager.getResource(new Identifier("peaceful", "textures/antigo/" + name + ".png")).orElseThrow();
            try (InputStream a = original.getInputStream(); InputStream b = mine.getInputStream();
                 NativeImage source = NativeImage.read(a); NativeImage round = NativeImage.read(b)) {
                if (round.getWidth() != SIZE || round.getHeight() != SIZE) throw new java.io.IOException(name);
                var out = new NativeImage(SIZE, SIZE, false);
                for (int y = 0; y < SIZE; y++)
                    for (int x = 0; x < SIZE; x++)
                        out.setColor(x, y, source.getColor(x * source.getWidth() / SIZE, y * source.getHeight() / SIZE));
                for (int[] r : areas)
                    for (int y = r[1] * 4; y < (r[1] + r[3]) * 4; y++)
                        for (int x = r[0] * 4; x < (r[0] + r[2]) * 4; x++) out.setColor(x, y, round.getColor(x, y));
                textures.registerTexture(id, new NativeImageBackedTexture(out));
                changed.add(name);
            }
        } catch (Exception e) {
            System.err.println("Peaceful: barra redonda indisponível: " + e);
        }
    }
}
