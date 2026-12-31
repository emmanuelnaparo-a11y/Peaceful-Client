package peaceful;

import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.item.*;
import net.minecraft.util.Identifier;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Armas do guarda-roupa: lista, o que está equipado e a troca do modelo (só visual). */
public final class Guarda {
    record Weapon(String id, int group) {
        boolean matches(String q) {
            String key = java.text.Normalizer.normalize(q.strip().toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('_',' ').replace("rita", "rhitta").replace("rhita", "rhitta");
            return title().toLowerCase(Locale.ROOT).contains(key) || id.replace('_',' ').contains(key);
        }
        String title() { if (id.equals("nova_machado_rhitta")) return "Machado Rhitta"; String t = id.replace("nova_", "").replace('_', ' '); return Character.toUpperCase(t.charAt(0)) + t.substring(1); }
    }
    static final String[] TOOLS = {"Espada", "Picareta", "Machado", "Pá", "Enxada", "Arco", "Besta"};
    static final List<Weapon> ALL = new ArrayList<>();
    static final Map<String,Weapon> byId = new LinkedHashMap<>();
    static final String[] equipped = new String[7];
    static final Set<String> favorites = new LinkedHashSet<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("peaceful-guarda.txt");

    static Identifier id(String weapon) { return Identifier.of("fallen", "item/w/" + weapon); }

    static boolean fits(int tool, int group) { return tool>=0 && tool<7 && (tool < 5 ? group>=1 && group<=3 : group == tool); }

    /** Nome do modelo: o da arma ou o do estágio de puxada. */
    private static String stage(ItemStack stack, int tool) {
        String w = equipped[tool];
        var player = MinecraftClient.getInstance().player;
        if (tool < 5 || player == null) return w;
        if (player.isUsingItem() && player.getActiveItem() == stack) {
            float p = player.getItemUseTime() / (tool == 5 ? 20f : 25f);
            return w + (p >= (tool == 5 ? .9f : 1f) ? "_2" : p >= (tool == 5 ? .65f : .58f) ? "_1" : "_0");
        }
        return tool == 6 && CrossbowItem.isCharged(stack) ? w + "_carregada" : w;
    }

    static List<String> models() {
        var out = new ArrayList<String>();
        for (Weapon w : ALL) {
            out.add(w.id());
            if (w.group() >= 5) for (String s : new String[]{"_0", "_1", "_2"}) out.add(w.id() + s);
            if (w.group() == 6) out.add(w.id() + "_carregada");
        }
        return out;
    }

    static void load() {
        ALL.clear();
        byId.clear();
        for (String res : new String[]{"/assets/fallen/guarda.txt", "/assets/peaceful/guarda_novas.txt"})
            try (var in = Guarda.class.getResourceAsStream(res)) {
                if (in == null) continue;
                for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                    String[] v = line.trim().split("\\s+");
                    if (v.length != 2 || !v[0].matches("[a-z0-9_]+") || !v[1].matches("[1-356]") || byId.containsKey(v[0])) continue;
                    Weapon weapon = new Weapon(v[0], Integer.parseInt(v[1]));
                    byId.put(weapon.id(),weapon);
                    ALL.add(weapon);
                }
            } catch (IOException | RuntimeException e) { System.err.println("Peaceful guarda-roupa: " + e); }
        restore(FILE);
    }

    static void restore(Path file) {
        Arrays.fill(equipped,null);
        favorites.clear();
        try {
            if (!Files.exists(file)) return;
            for (String line : Files.readAllLines(file,StandardCharsets.UTF_8)) {
                String[] v = line.strip().split("\\s+");
                if (v.length!=2 || !v[1].matches("[a-z0-9_]+")) continue;
                if ("f".equals(v[0])) { favorites.add(v[1]); continue; }
                if (!v[0].matches("[0-6]")) continue;
                int slot=v[0].charAt(0)-'0';
                Weapon weapon=byId.get(v[1]);
                if (weapon!=null && fits(slot,weapon.group())) equipped[slot]=weapon.id();
            }
        } catch(IOException e) { System.err.println("Peaceful guarda-roupa: "+e); }
    }

    static boolean save() { return persist(FILE); }

    static boolean persist(Path file) {
        var out=new ArrayList<String>();
        for(int i=0;i<equipped.length;i++) if(equipped[i]!=null) out.add(i+" "+equipped[i]);
        for(String fav:favorites) out.add("f "+fav);
        Path pending=null;
        try {
            Path dir=file.toAbsolutePath().getParent();
            Files.createDirectories(dir);
            pending=Files.createTempFile(dir,"peaceful-guarda-", ".tmp");
            Files.write(pending,out,StandardCharsets.UTF_8);
            try { Files.move(pending,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
            catch(AtomicMoveNotSupportedException e) { Files.move(pending,file,StandardCopyOption.REPLACE_EXISTING); }
            return true;
        } catch(IOException e) {
            System.err.println("Peaceful guarda-roupa: "+e);
            return false;
        } finally {
            if(pending!=null) try { Files.deleteIfExists(pending); } catch(IOException ignored) {}
        }
    }

    // Vanilla swords use the equipped skin even on servers with custom tags or item models.
    private static boolean vanillaSword(Item item) {
        return item == Items.WOODEN_SWORD || item == Items.STONE_SWORD
            || item == Items.IRON_SWORD || item == Items.GOLDEN_SWORD
            || item == Items.DIAMOND_SWORD || item == Items.NETHERITE_SWORD;
    }

    private static boolean doServidor(ItemStack stack) {
        return stack.contains(net.minecraft.component.DataComponentTypes.CUSTOM_MODEL_DATA);
    }

    public static BakedModel model(ItemStack stack) {
        Item item = stack.getItem();
        int tool = item instanceof SwordItem ? 0 : item instanceof PickaxeItem ? 1 : item instanceof AxeItem ? 2
                : item instanceof ShovelItem ? 3 : item instanceof HoeItem ? 4 : item instanceof BowItem ? 5 : item instanceof CrossbowItem ? 6 : -1;
        boolean sword = vanillaSword(stack.getItem());
        if (sword) tool = 0;
        if (tool < 0 || equipped[tool] == null) return null;
        if (!sword && doServidor(stack)) return null;
        String name = stage(stack, tool);
        var manager = MinecraftClient.getInstance().getBakedModelManager();
        return ((FabricBakedModelManager) manager).getModel(id(name));
    }
}
