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

    private static int count(net.minecraft.item.ItemStack stack){
        return stack.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)?stack.getCount():0;
    }
    static String remaining(net.minecraft.entity.LivingEntity entity){
        if(!(entity instanceof net.minecraft.entity.player.PlayerEntity p))return "?";
        if(p==MinecraftClient.getInstance().player){
            int n=count(p.getOffHandStack());
            for(int i=0;i<36;i++) n+=count(p.getInventory().getStack(i));
            return String.valueOf(n);
        }
        var board=p.getScoreboard();
        var objective=board.getNullableObjective("pf_totems");
        if(objective!=null){
            var score=board.getScore(p,objective);
            if(score!=null&&score.getScore()>=0)return String.valueOf(score.getScore());
        }
        int visible=count(p.getMainHandStack())+count(p.getOffHandStack());
        return visible==0?"?":visible+"+";
    }

    static int used(Entity e) {
        sameWorld();
        return USED.getOrDefault(e.getUuid(), 0);
    }
}
