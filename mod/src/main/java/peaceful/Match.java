package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import java.util.*;
import java.util.regex.*;
import static peaceful.Module.*;

public final class Match {
    private static final class Entry {
        long attacked, confirmed, credited;
        boolean rejected;
        boolean mine; // o último golpe confirmado foi seu
    }
    private static final Map<LivingEntity,Entry> targets=new LinkedHashMap<>();
    private static final Pattern FEED=Pattern.compile("(?iu)(?:^|[|:»>]\\s*|\\]\\s*)([a-z0-9_]{1,16})\\s+(?:(killed|slew|eliminated|matou|eliminou|abateu|mató a|eliminó a|⚔|➜|→)|(?:was (?:slain|killed|shot|eliminated|knocked into the void|thrown into the void) by|foi (?:mort[oa]|eliminad[oa]|abatid[oa]|assassinad[oa]|jogad[oa] no void) (?:por|pelo|pela)|fue (?:asesinad[oa]|eliminad[oa]) por))\\s+([a-z0-9_]{1,16})(?![a-z0-9_])");
    static int kills,deaths,best,attempts,hits;
    static long tag,announced;
    static String announcement="";
    private static int chain;
    private static Object connection,world;
    static void tick(MinecraftClient mc){
        if(connection!=mc.getNetworkHandler()){
            connection=mc.getNetworkHandler();kills=deaths=best=attempts=hits=0;
        }
        if(world!=mc.world||mc.player==null||!mc.player.isAlive()){
            targets.clear();world=mc.world;tag=announced=0;chain=0;return;
        }
        long now=System.currentTimeMillis();
        targets.entrySet().removeIf(x->now-Math.max(x.getValue().attacked,x.getValue().confirmed)>12000);
        for(var x:List.copyOf(targets.entrySet())){
            var e=x.getKey();
            if(x.getValue().credited==0 && !e.isRemoved() && (e.isDead()||e.getHealth()<=0))Combat.deathNotice(e);
        }
    }
    static void attack(LivingEntity e){
        if(e instanceof PlayerEntity)attempts++;
        if(targets.size()>=64)targets.remove(targets.keySet().iterator().next());
        Entry x=targets.computeIfAbsent(e,k->new Entry());
        if((x.credited!=0||x.rejected) && e.isAlive() && System.currentTimeMillis()-x.credited>500)targets.put(e,x=new Entry());
        x.attacked=System.currentTimeMillis();
    }
    static void damage(PlayerEntity other,boolean outgoing){
        long now=tag=System.currentTimeMillis();
        if(!outgoing)return;
        Entry x=targets.computeIfAbsent(other,k->new Entry());
        if(x.attacked>x.confirmed && now-x.attacked<1000)hits++;
        x.confirmed=now;x.mine=true;
    }
    /** Outra pessoa acertou depois de você: se morrer agora, foi assistência. */
    static void stolen(LivingEntity e){
        Entry x=targets.get(e);
        if(x!=null)x.mine=false;
    }
    static boolean credit(LivingEntity e,boolean server){
        Entry x=targets.get(e);
        if(x==null||x.credited!=0||x.rejected)return false;
        long now=System.currentTimeMillis();
        if(server && now-Math.max(x.confirmed,x.attacked)>12000)return false;
        if(!server && now-Math.max(x.confirmed,x.attacked)>5000)return false;
        if(!server && e instanceof PlayerEntity && !(x.mine && now-x.confirmed<=5000))return false;
        x.credited=now;
        return true;
    }
    public static void message(String msg){
        var self=MinecraftClient.getInstance().player;
        if(self==null || targets.isEmpty() || msg.length()>512)return;
        Matcher m=FEED.matcher(msg.replaceAll("§.","").trim());
        if(!m.find())return;
        String victim=m.group(m.group(2)==null?1:3), killer=m.group(m.group(2)==null?3:1);
        boolean own=killer.equalsIgnoreCase(self.getName().getString())||killer.matches("(?iu)you|você|voce|tú");
        for(var e:targets.keySet())if(e instanceof PlayerEntity && e.getName().getString().equalsIgnoreCase(victim)){
            if(!own)targets.get(e).rejected=true;
            else if(targets.get(e).credited==0)Combat.credit(e,true);
        }
    }
    static void win(){
        kills++;best=Math.max(best,Combat.streak);
        long now=System.currentTimeMillis();
        chain=now-announced<ANNOUNCE.number("window")*1000L?chain+1:1;
        announced=now;
        announcement=chain==1?"":chain==2?"DOUBLE KILL":chain==3?"TRIPLE KILL":"MULTI KILL ×"+chain;
        if(chain>1&&ANNOUNCE.active())Combat.sound(ANNOUNCE,chain==2?"double":chain==3?"triple":"multi");
    }
    static int seconds(){return (int)Math.max(0,(tag+TAG.number("time")*1000L-System.currentTimeMillis()+999)/1000);}
    static boolean visible(Module m){
        if(!FOCUS.active()||seconds()==0)return true;
        return switch(m){
            case FPS,PING -> FOCUS.is("fps");
            case BAG -> FOCUS.is("bag");
            case TARGET,ARMOR,ITEMS,POTIONS,COOLDOWN,KILLCOUNT,STREAKS,KILLFEED,COMBO,TAG,PVPSTATS,CPS,REACH,PEARL,TRACKER,COMBOTIME,RECAP,REVENGE,VICTORY,MILESTONE,RIVAL,BENCH -> true;
            default -> false;
        };
    }
}
