package peaceful;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/** Separado da vítima usada pelos efeitos e pelo Target Ring. */
public final class CombatStats {
    private static final MatchLog log=new MatchLog();
    private static final Map<PlayerEntity,Long> targets=new IdentityHashMap<>();
    private static Object connection,world;
    private static PlayerEntity local;
    private static int reported;
    private static long deathPacket;
    private static String kd="0.00";
    private static int previousK=-1,previousD=-1;
    static int kills(){return log.kills;}
    static int deaths(){return log.deaths;}
    static String ratio(){
        if(previousK!=log.kills||previousD!=log.deaths){
            previousK=log.kills;previousD=log.deaths;
            kd=String.format(Locale.ROOT,"%.2f",log.kills/(double)Math.max(1,log.deaths));
        }
        return kd;
    }
    static void reset(){log.clear();reported=0;targets.clear();}
    private static long now(){return System.nanoTime()/1000000L;}
    static void hit(Entity e){
        if(!(e instanceof PlayerEntity player)||player==local||player.isDead())return;
        long time=now();
        if(targets.size()>=64&&!targets.containsKey(player))return;
        targets.put(player,time);
        log.hit(player.getName().getString(),time);
    }
    public static void status(Entity e,int code){
        if(!(e instanceof PlayerEntity p))return;
        if(p==MinecraftClient.getInstance().player){
            if(code==3){deathPacket=now();log.alive(false);}
            return;
        }
        if(code==35){targets.remove(p);log.revive(p.getName().getString());}
        if(code==3){targets.remove(p);log.death(p.getName().getString(),now());}
    }
    public static void message(String text){
        var p=MinecraftClient.getInstance().player;
        if(p!=null)log.message(p.getName().getString(),text,now());
    }
    static void tick(MinecraftClient mc){
        var net=mc.getNetworkHandler();
        if(connection!=net){
            connection=net;reset();log.dead=false;local=null;deathPacket=0;
        }
        if(world!=mc.world){world=mc.world;targets.clear();log.clearTargets();}
        var p=mc.player;
        if(p==null){local=null;return;}
        if(p!=local){local=p;if(deathPacket==0||now()-deathPacket>750)log.dead=false;}
        if(p.isDead()||p.getHealth()<=0)log.alive(false);
        else if(deathPacket==0||now()-deathPacket>750)log.alive(true);
        long time=now();
        if(!targets.isEmpty()){
            var it=targets.entrySet().iterator();
            while(it.hasNext()){
                var entry=it.next();var other=entry.getKey();
                if(time-entry.getValue()>MatchLog.WINDOW){it.remove();continue;}
                if(other.isDead()||other.getHealth()<=0){
                    log.death(other.getName().getString(),time);it.remove();
                }else if(other.isRemoved())it.remove();
            }
        }
        log.tick(time,Module.COMBATSTATS.is("estimate"));
        if(reported!=log.kills){
            if(Module.KILLCOUNT.active())Pulse.addKills(log.kills-reported);
            reported=log.kills;
        }
    }
}
