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
    private static final int[][] ICONS = {{0, 64, 182, 5}, {0, 69, 182, 5}, {0, 74, 182, 5}, {0, 84, 182, 5}, {0, 89, 182, 5}};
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
            // pacote de texturas do jogador ou do servidor tem prioridade
            if (pack.startsWith("file/") || pack.startsWith("server")) {
                if (changed.remove(name)) textures.registerTexture(id, new ResourceTexture(id));
                return;
            }
            var mine = manager.getResource(new Identifier("peaceful", "textures/antigo/" + name + ".png")).orElseThrow();
            try (InputStream a = original.getInputStream(); InputStream b = mine.getInputStream();
                 NativeImage source = NativeImage.read(a); NativeImage round = NativeImage.read(b)) {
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
