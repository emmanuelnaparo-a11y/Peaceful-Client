package peaceful;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.EnumSet;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;

public class Peaceful implements ClientModInitializer {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("peaceful.txt");

    @Override
    public void onInitializeClient() {
        load();
        Module.place = () -> {
            var mc = net.minecraft.client.MinecraftClient.getInstance();
            return mc.world == null ? 0 : mc.isInSingleplayer() ? 1 : 2;
        };
        Guarda.load();
        net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin.register(context ->
                Guarda.models().forEach(n -> context.addModels(Guarda.id(n))));
        Waypoints.load();
        HandGlowFeature.register();
        MenuFx.register();
        KeyBinding menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT), zoom = key("zoom", GLFW.GLFW_KEY_C),
                look = key("freelook", GLFW.GLFW_KEY_LEFT_ALT), mark = key("waypoint", GLFW.GLFW_KEY_B);
        Keys.main = new KeyBinding[]{menu, zoom, look, mark};
        Set<Module> down = EnumSet.noneOf(Module.class);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new ClickGui());
            while (mark.wasPressed()) if (Module.WAYPOINTS.active() && mc.player != null) Waypoints.press(mc);
            for (Module m : Module.values()) {
                boolean pressed = m.hotkey > 0 && GLFW.glfwGetKey(mc.getWindow().getHandle(), m.hotkey) == GLFW.GLFW_PRESS;
                if (!pressed) down.remove(m);
                else if (down.add(m) && mc.currentScreen == null) { m.toggle(); save(); }
            }
            Game.tick(mc, zoom.isPressed(), look.isPressed());
            Visual.tick(mc);
            Inventario.glint(mc);
            if(mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?>) Inventario.watch(mc);
            World.tick(mc);
            Arena.tick(mc);
            Combat.tick(mc);
            Pulse.tick(mc);
            Media.tick();
            PlayTime.tick(mc);
            CapeLocal.tick();
            Online.tick(mc);
            Extra.tick(mc);
            if (Module.MENUS.active() && mc.currentScreen != null && mc.currentScreen.getClass() == net.minecraft.client.gui.screen.TitleScreen.class) mc.setScreen(new MainMenu());
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(Game::restoreGamma);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> { Arena.stop(); Media.stop(); PlayTime.stop(); });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            var mc = MinecraftClient.getInstance();
            if (world.isClient && player == mc.player && entity instanceof LivingEntity living && mc.crosshairTarget != null) {
                Game.target = living;
                Game.reach = player.getEyePos().distanceTo(mc.crosshairTarget.getPos());
                Game.hitAt = System.currentTimeMillis();
                boolean crit = player.fallDistance > 0 && !player.isOnGround() && !player.isClimbing() && !player.isTouchingWater()
                        && !player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.BLINDNESS) && !player.hasVehicle()
                        && !player.isSprinting() && player.getAttackCooldownProgress(.5f) > .9f;
                Combat.hit(living, crit);
            }
            return ActionResult.PASS;
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(Waypoints::render);
        WorldRenderEvents.AFTER_ENTITIES.register(World::hitboxes);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Combat::render);
        WorldRenderEvents.BLOCK_OUTLINE.register(World::blockOutline);
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            var mc = MinecraftClient.getInstance();
            Stats.frame();
            Benchmark.frame(mc);
            if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof HudEditor) return;
            for (Module m : Module.values()) if (m.active() && m.isHud() && Match.visible(m)) Hud.draw(ctx, m, false);
            Arena.overlay(ctx,mc);
            Pulse.overlay(ctx,mc);
        });
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.peaceful." + name, InputUtil.Type.KEYSYM, code, "Peaceful"));
    }

    /** Uma linha por módulo: NOME ligado favorito tecla tamanho x y chave=índice... */
    static void save() {
        Stats.saveLayout();
        try { Files.write(FILE, lines()); } catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
    }

    static List<String> lines() {
        List<String> lines = new ArrayList<>();
        for (Module m : Module.values()) {
            if(m.retired())continue;
            StringBuilder b = new StringBuilder(m.name() + " " + m.on + " " + m.fav + " " + m.hotkey + " " + m.scale + " " + m.px + " " + m.py);
            m.values.forEach((k, v) -> b.append(' ').append(k).append('=').append(v));
            lines.add(b.toString());
        }
        for (Movable m : Movable.values()) if (m.dx != 0 || m.dy != 0 || m.scale != 100) lines.add(m.line());
        return lines;
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try { apply(Files.readAllLines(FILE)); } catch (IOException e) { System.err.println("Peaceful: " + e.getMessage()); }
    }

    static void apply(List<String> lines) {
        Movable.resetAll();
        for (String line : lines) {
            if (line.startsWith("@mover ")) { Movable.load(line); continue; }
            String[] v = line.split(" ");
            try {
                Module m = Module.valueOf(v[0]); if(m.retired()) continue;
                // formato da etapa 5: nome ligado rótulo fundo 24h extra tamanho x y
                boolean old = v.length == 9 && !v[8].contains("=") && (v[3].equals("true") || v[3].equals("false"));
                m.on = Boolean.parseBoolean(v[1]);
                m.fav = !old && Boolean.parseBoolean(v[2]);
                if (!old) m.hotkey = Integer.parseInt(v[3]);
                int at = old ? 6 : 4;
                m.scale = Math.max(25,Math.min(400,Integer.parseInt(v[at])));
                m.px = Float.parseFloat(v[at + 1]);
                m.py = Float.parseFloat(v[at + 2]);
                for (int i = 7; !old && i < v.length; i++) {
                    String[] kv = v[i].split("=");
                    if (m.values.containsKey(kv[0])) {
                        int idx=Integer.parseInt(kv[1]);
                        m.values.put(kv[0],idx>=0 && idx<m.options.get(kv[0]).values().length ? idx : 0);
                    }
                }
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) { System.err.println("Peaceful: linha ignorada " + line); }
        }
    }
}
