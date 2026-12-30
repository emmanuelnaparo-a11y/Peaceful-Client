package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Totens usados por cada alvo. O servidor não manda o inventário dos outros,
 * só o aviso de que um totem foi gasto (status 35).
 */
public final class Totems {
    private static final Map<UUID, Integer> USED = new HashMap<>();
    private static Object world;

    private static void sameWorld() {
        var now = MinecraftClient.getInstance().world;
        if (now != world) { USED.clear(); world = now; }
    }

    public static void status(Entity e, byte status) {
        sameWorld();
        if (status == 35) { USED.merge(e.getUuid(), 1, Integer::sum); Arena.pop(e); }
        else if (status == 3) USED.remove(e.getUuid()); // morreu: recomeça a conta
    }

    static int used(Entity e) {
        sameWorld();
        return USED.getOrDefault(e.getUuid(), 0);
    }
}
