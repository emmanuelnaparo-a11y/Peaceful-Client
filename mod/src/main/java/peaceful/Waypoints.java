package peaceful;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Linha do arquivo: servidor|dimensão|x|y|z */
final class Waypoints {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("peaceful-waypoints.txt");
    private static final List<String[]> ALL = new ArrayList<>();

    static void load() {
        if (!Files.exists(FILE)) return;
        try {
            for (String l : Files.readAllLines(FILE)) if (l.split("\\|").length == 5) ALL.add(l.split("\\|"));
        } catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
    }

    private static boolean here(MinecraftClient mc, String[] w) {
        return w[0].equals(server(mc)) && w[1].equals(mc.world.getRegistryKey().getValue().toString());
    }

    private static String server(MinecraftClient mc) {
        var s = mc.getCurrentServerEntry();
        if (s != null) return s.address;
        var local = mc.getServer();
        return local == null ? "direto" : "solo:" + local.getSaveProperties().getLevelName();
    }

    private static Vec3d pos(String[] w) {
        return new Vec3d(Integer.parseInt(w[2]) + .5, Integer.parseInt(w[3]) + 1.5, Integer.parseInt(w[4]) + .5);
    }

    /** B cria; agachado + B apaga o mais próximo. */
    static void press(MinecraftClient mc) {
        var p = mc.player;
        if (p.isSneaking()) {
            ALL.stream().filter(w -> here(mc, w)).min(java.util.Comparator.comparingDouble(w -> pos(w).distanceTo(p.getPos()))).ifPresent(ALL::remove);
        } else {
            ALL.add(new String[]{server(mc), mc.world.getRegistryKey().getValue().toString(), "" + p.getBlockX(), "" + p.getBlockY(), "" + p.getBlockZ()});
        }
        try { Files.write(FILE, ALL.stream().map(w -> String.join("|", w)).toList()); }
        catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
    }

    static void render(WorldRenderContext context) {
        var mc = MinecraftClient.getInstance();
        if (!Module.WAYPOINTS.active() || mc.world == null || context.consumers() == null || mc.options.hudHidden) return;
        var camera = context.camera();
        var matrices = context.matrixStack();
        for (String[] w : ALL) {
            if (!here(mc, w)) continue;
            Vec3d d = pos(w).subtract(camera.getPos());
            double dist = d.length();
            Module o = Module.WAYPOINTS;
            if (!o.get("max").equals("sem limite") && dist > o.number("max")) continue;
            String tone = o.get("wtom");
            int color = Theme.global() ? 0xff000000|Theme.rgb() : tone.equals("preto") ? 0xFF0A0B0C : tone.equals("cinza") ? 0xFFA8AAAE : 0xFFFFFFFF;
            // texto preto precisa de fundo claro para continuar legível
            int back = !o.is("wfundo") ? 0 : tone.equals("preto") ? 0x80F4F6F5 : 0x8008090B;
            if (dist > 30) d = d.multiply(30 / dist);
            float size = .025f * (float) Math.max(1, Math.min(dist, 30) / 8) * o.number("wtam") / 100f;
            Text text = Text.literal(o.is("meters") ? "◆ " + Math.round(dist) + " m" : "◆");
            matrices.push();
            matrices.translate(d.x, d.y, d.z);
            matrices.multiply(camera.getRotation());
            matrices.scale(size, -size, size);
            mc.textRenderer.draw(text, -mc.textRenderer.getWidth(text) / 2f, 0, color, false, matrices.peek().getPositionMatrix(),
                    context.consumers(), TextRenderer.TextLayerType.SEE_THROUGH, back, 0xF000F0);
            matrices.pop();
        }
    }
}
