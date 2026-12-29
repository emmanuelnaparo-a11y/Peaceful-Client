package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/** Cor do fundo do inventário e dos baús: repinta as texturas quando a escolha muda. */
public final class Inventario {
    private static final String[] TELAS = {"anvil.png", "beacon.png", "blast_furnace.png", "brewing_stand.png", "cartography_table.png", "crafting_table.png", "creative_inventory/tab_inventory.png", "creative_inventory/tab_item_search.png", "creative_inventory/tab_items.png", "creative_inventory/tabs.png", "dispenser.png", "enchanting_table.png", "furnace.png", "generic_54.png", "grindstone.png", "hopper.png", "horse.png", "inventory.png", "legacy_smithing.png", "loom.png", "shulker_box.png", "smithing.png", "smoker.png", "stonecutter.png", "villager2.png"};
    private static String aplicada = "original";

    private static String escolha() { return Module.THEMES.get("inv"); }

    /** Fundo escuro pede título claro. */
    public static int titulo(int original) {
        return aplicada.equals("original") || aplicada.equals("suave") ? original : 0xFFE4E6EA;
    }

    static void aplicar(MinecraftClient mc) {
        String cor = escolha();
        if (cor.equals(aplicada)) return;
        float[] f = switch (cor) {
            case "suave" -> new float[]{.72f, .72f, .74f};
            case "escuro" -> new float[]{.27f, .28f, .31f};
            case "azul" -> new float[]{.26f, .33f, .52f};
            case "roxo" -> new float[]{.36f, .27f, .50f};
            case "verde" -> new float[]{.25f, .40f, .30f};
            default -> new float[]{1, 1, 1};
        };
        for (String nome : TELAS) {
            String caminho = "textures/gui/container/" + nome;
            try (var in = Inventario.class.getResourceAsStream("/assets/minecraft/" + caminho)) {
                if (in == null) continue;
                NativeImage img = NativeImage.read(in);
                for (int y = 0; y < img.getHeight(); y++)
                    for (int x = 0; x < img.getWidth(); x++) {
                        int c = ler(img, x, y);
                        if ((c >>> 24) == 0) continue;
                        gravar(img, x, y, c & 0xFF000000 | (int) ((c >> 16 & 255) * f[0]) << 16 | (int) ((c >> 8 & 255) * f[1]) << 8 | (int) ((c & 255) * f[2]));
                    }
                mc.getTextureManager().registerTexture(Identifier.of("minecraft", caminho), new NativeImageBackedTexture(img));
            } catch (Exception e) {
                System.err.println("Peaceful inventário: " + nome + " " + e.getMessage());
            }
        }
        aplicada = cor;
    }

    private static int ler(NativeImage i, int x, int y) { int c = i.getColor(x, y); return c & 0xFF00FF00 | (c >> 16 & 255) | (c & 255) << 16; }
    private static void gravar(NativeImage i, int x, int y, int c) { i.setColor(x, y, c & 0xFF00FF00 | (c >> 16 & 255) | (c & 255) << 16); }
}
