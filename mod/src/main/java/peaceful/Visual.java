package peaceful;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.option.SimpleOption;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static peaceful.Module.*;

/** Troca opções do jogo enquanto o módulo está ligado e devolve o valor anterior ao desligar. */
public final class Visual {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("peaceful-antes.properties");
    /** Valores do jogador, guardados em disco para sobreviver a reinícios. */
    private static final Properties BEFORE = new Properties();

    static {
        if (Files.exists(FILE)) try (var in = Files.newBufferedReader(FILE)) { BEFORE.load(in); }
        catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
    }

    static void tick(MinecraftClient mc) {
        GameOptions o = mc.options;
        Map<SimpleOption<?>, Object> want = new HashMap<>();
        if (RENDERDIST.active()) want.put(o.getViewDistance(), RENDERDIST.number("n"));
        if (SIMDIST.active()) want.put(o.getSimulationDistance(), SIMDIST.number("n"));
        if (MAXFPS.active()) want.put(o.getMaxFps(), MAXFPS.number("n"));
        if (NOVSYNC.active()) want.put(o.getEnableVsync(), false);
        if (NOAO.active()) want.put(o.getAo(), false);
        if (NOSHADOWS.active()) want.put(o.getEntityShadows(), false);
        if (NOFABULOUS.active() && (o.getGraphicsMode().getValue() == GraphicsMode.FABULOUS || "FABULOUS".equals(BEFORE.getProperty("graphics")))) want.put(o.getGraphicsMode(), GraphicsMode.FANCY);
        if (MINIMAL.active()) want.put(o.getParticles(), MINIMAL.get("n").equals("mínimas") ? ParticlesMode.MINIMAL : ParticlesMode.DECREASED);
        if (FOV.active()) want.put(o.getFov(), FOV.number("n"));
        if (NOTILT.active()) want.put(o.getDamageTiltStrength(), NOTILT.number("n") / 100.0);
        if (NOBOB.active()) want.put(o.getBobView(), false);
        if (NOFOVFX.active()) want.put(o.getFovEffectScale(), 0.0);
        if (NODISTORT.active()) want.put(o.getDistortionEffectScale(), NODISTORT.number("n") / 100.0);
        if (NODARKPULSE.active()) want.put(o.getDarknessEffectScale(), NODARKPULSE.number("n") / 100.0);
        if (NOGLINT.active()) want.put(o.getGlintStrength(), 0.0);
        if (NOLIGHTNING.active()) want.put(o.getHideLightningFlashes(), true);
        if (NOBLUR.active()) want.put(o.getMenuBackgroundBlurriness(), 0);
        if (LESSDEBUG.active()) want.put(o.getReducedDebugInfo(), true);

        boolean changed = false;
        changed |= apply("view", o.getViewDistance(), want);
        changed |= apply("sim", o.getSimulationDistance(), want);
        changed |= apply("fps", o.getMaxFps(), want);
        changed |= apply("vsync", o.getEnableVsync(), want);
        changed |= apply("ao", o.getAo(), want);
        changed |= apply("shadows", o.getEntityShadows(), want);
        changed |= apply("graphics", o.getGraphicsMode(), want);
        changed |= apply("particles", o.getParticles(), want);
        changed |= apply("fov", o.getFov(), want);
        changed |= apply("tilt", o.getDamageTiltStrength(), want);
        changed |= apply("bob", o.getBobView(), want);
        changed |= apply("fovfx", o.getFovEffectScale(), want);
        changed |= apply("distort", o.getDistortionEffectScale(), want);
        changed |= apply("dark", o.getDarknessEffectScale(), want);
        changed |= apply("glint", o.getGlintStrength(), want);
        changed |= apply("lightning", o.getHideLightningFlashes(), want);
        changed |= apply("blur", o.getMenuBackgroundBlurriness(), want);
        changed |= apply("debug", o.getReducedDebugInfo(), want);
        if (changed) try (var out = Files.newBufferedWriter(FILE)) { BEFORE.store(out, "Peaceful"); }
        catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
    }

    @SuppressWarnings("unchecked")
    private static <T> boolean apply(String key, SimpleOption<T> option, Map<SimpleOption<?>, Object> want) {
        Object goal = want.get(option);
        T now = option.getValue();
        if (goal != null) {
            boolean first = !BEFORE.containsKey(key);
            if (first) BEFORE.setProperty(key, now instanceof Enum<?> e ? e.name() : now.toString());
            if (!goal.equals(now)) option.setValue((T) goal);
            return first;
        }
        String old = (String) BEFORE.remove(key);
        if (old == null) return false;
        option.setValue((T) parse(now, old));
        return true;
    }

    private static Object parse(Object like, String s) {
        if (like instanceof Integer) return Integer.valueOf(s);
        if (like instanceof Double) return Double.valueOf(s);
        if (like instanceof Boolean) return Boolean.valueOf(s);
        for (Object c : ((Enum<?>) like).getDeclaringClass().getEnumConstants())
            if (((Enum<?>) c).name().equals(s)) return c;
        return like;
    }

    /** "Mostrar no Tab": o elemento volta enquanto a lista de jogadores está aberta. */
    public static boolean tabHeld(Module m) {
        return m.is("tab") && net.minecraft.client.MinecraftClient.getInstance().options.playerListKey.isPressed();
    }

    public static float fireDrop() { return !LOWFIRE.active() ? 0 : LOWFIRE.get("h").equals("baixo") ? .2f : .35f; }

    /** Viewmodel e Low Shield, aplicados antes de desenhar a mão. */
    static float arc(float t){
        float f=(float)Math.sin(Math.PI*t);
        return switch(Module.SWING.get("curve")){case "rápida" -> (float)Math.sqrt(Math.max(0,f)); case "lenta" -> f*f; default -> f;};
    }
    static float twist(float t){
        return arc(t)*switch(Module.SWING.get("arc")){case "estocada" -> 0f;case "onda" -> (float)Math.cos(t*Math.PI);case "reverso" -> -1f;default -> 1f;};
    }
    public static void swing(net.minecraft.client.util.math.MatrixStack matrices,float t,float side){
        Module m=Module.SWING;float f=arc(t),a=twist(t);
        matrices.translate(-side*.19f*a,m.signed("lift")*.01f*f,-m.number("reach")*.01f*f);
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(side*m.signed("angle")*a));
    }
    public static void hand(net.minecraft.client.util.math.MatrixStack matrices, boolean mainHand, boolean shield, net.minecraft.item.ItemStack held) {
        if (shield && LOWSHIELD.active()) matrices.translate(0, LOWSHIELD.get("h").equals("baixo") ? -.15f : -.3f, 0);
        if (!VIEWMODEL.active()) return;
        int side = mainHand ? 1 : -1;
        matrices.translate(side * Integer.parseInt(VIEWMODEL.get("x")) * .01f, Integer.parseInt(VIEWMODEL.get("y")) * .01f, Integer.parseInt(VIEWMODEL.get("z")) * -.01f);
        float s = Integer.parseInt(VIEWMODEL.get("size")) / 100f;
        if (!held.isEmpty()) { // qualquer item, nas duas mãos (totem incluído)
            float height = Integer.parseInt(VIEWMODEL.get("flat")) * .01f;
            matrices.translate(0, -.48f*(1-height), 0);
            matrices.scale(1,height,1);
        }
        matrices.scale(s, s, s);
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(side * Integer.parseInt(VIEWMODEL.get("rot"))));
    }

    public static float stretch(int width, int height) {
        if (!STRETCH.active() || height == 0) return 1;
        float goal = switch (STRETCH.get("r")) { case "5:4" -> 1.25f; case "16:10" -> 1.6f; default -> 4f / 3; };
        return (float) width / height / goal;
    }

    public static void crosshair(DrawContext ctx) {
        crosshair(ctx, ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() / 2);
    }

    static void crosshair(DrawContext ctx, int x, int y) {
        var m = CROSSHAIR;
        int len = m.number("len"), gap = m.number("gap"), t = m.number("thick"), h = t / 2;
        int color = switch (m.get("tone")) { case "cinza" -> 0xFF9A9A9A; case "preto" -> 0xFF000000; default -> 0xFFFFFFFF; };
        String shape = m.get("shape");
        if (shape.equals("desenho")) {
            int[] px = Arte.mira();
            int e = Math.max(1, len / 4);
            for (int i = 0; i < px.length; i++)
                if ((px[i] >>> 24) != 0) ctx.fill(x + (i % 15 - 7) * e, y + (i / 15 - 7) * e, x + (i % 15 - 6) * e, y + (i / 15 - 6) * e, px[i]);
            return;
        }
        if (shape.equals("bolinha")) ball(ctx, x, y, len, color);
        else if (m.is("dot")) ball(ctx, x, y, t + 1, color);
        if (shape.equals("cruz") && gap == 0) {
            int all = len * 2 + 1;
            if (CROSSHAIR.is("out")) { // contornos primeiro, para um não cobrir o outro no meio
                int edge = color == 0xFF000000 ? 0x90FFFFFF : 0x90000000;
                ctx.fill(x - len - 1, y - h - 1, x - len + all + 1, y - h + t + 1, edge);
                ctx.fill(x - h - 1, y - len - 1, x - h + t + 1, y - len + all + 1, edge);
            }
            ctx.fill(x - len, y - h, x - len + all, y - h + t, color);
            ctx.fill(x - h, y - len, x - h + t, y - len + all, color);
        } else if (shape.equals("cruz")) {
            part(ctx, x - gap - len, y - h, len, t, color);
            part(ctx, x + gap + 1, y - h, len, t, color);
            part(ctx, x - h, y - gap - len, t, len, color);
            part(ctx, x - h, y + gap + 1, t, len, color);
        } else if (shape.equals("quadrado")) {
            int r = gap + len;
            part(ctx, x - r, y - r, r * 2, t, color);
            part(ctx, x - r, y + r - t, r * 2, t, color);
            part(ctx, x - r, y - r + t, t, r * 2 - t * 2, color);
            part(ctx, x + r - t, y - r + t, t, r * 2 - t * 2, color);
        }
    }

    private static void ball(DrawContext ctx, int x, int y, int size, int color) {
        if (CROSSHAIR.is("out")) circle(ctx, x, y, size + 2, color == 0xFF000000 ? 0x90FFFFFF : 0x90000000);
        circle(ctx, x, y, size, color);
    }

    private static void circle(DrawContext ctx, int x, int y, int size, int color) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x - size / 2f, y - size / 2f, 0);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        ctx.setShaderColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
        ctx.drawTexture(net.minecraft.util.Identifier.of("peaceful", "textures/gui/dot.png"), 0, 0, size, size, 0, 0, 96, 96, 96, 96);
        ctx.setShaderColor(1, 1, 1, 1);
        ctx.getMatrices().pop();
    }

    private static void part(DrawContext ctx, int x, int y, int w, int h, int color) {
        if (CROSSHAIR.is("out")) ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, color == 0xFF000000 ? 0x90FFFFFF : 0x90000000);
        ctx.fill(x, y, x + w, y + h, color);
    }
}
