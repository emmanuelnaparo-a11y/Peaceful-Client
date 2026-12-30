package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

/** Contas dos módulos Velocidade e Combo. */
final class Extra {
    private static double x, y, z, flat, full;
    private static Object world;
    private static int combo, victim;
    private static long last;
    static long start;

    static void tick(MinecraftClient mc) {
        var p = mc.player;
        if (p == null || mc.world != world) {
            world = mc.world; flat = full = 0; combo = 0;
            if (p != null) { x = p.getX(); y = p.getY(); z = p.getZ(); }
            return;
        }
        double dx = p.getX() - x, dy = p.getY() - y, dz = p.getZ() - z;
        x = p.getX(); y = p.getY(); z = p.getZ();
        double a = Math.sqrt(dx * dx + dz * dz) * 20, b = Math.sqrt(dx * dx + dy * dy + dz * dz) * 20;
        if (b > 200) a = b = 0; // teleporte
        flat += (a - flat) * .35; full += (b - full) * .35;
        if (p.hurtTime > 0) combo = 0;
    }

    static double speed(boolean vertical) { double v = vertical ? full : flat; return v < .05 ? 0 : v; }

    /** Aproximado: o cliente não sabe se o servidor aceitou o golpe. */
    static void hit(LivingEntity e) {
        long now = System.currentTimeMillis();
        if (combo(now) == 0 || victim != e.getId()) { combo = 1; start=now; }
        else if (e.getId() == victim && now - last < 480) return; // ainda invulnerável
        else combo++;
        victim = e.getId(); last = now;
    }

    static int combo(long now) {
        if (now - last > Module.COMBO.number("time") * 1000L) combo = 0;
        return combo;
    }
}
