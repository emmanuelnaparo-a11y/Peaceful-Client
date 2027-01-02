package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import java.util.*;
import static peaceful.Module.*;

final class Arena {
    private static final Map<UUID,int[]> rivals=new LinkedHashMap<>();
    private static final Deque<String> notices=new ArrayDeque<>();
    private static final Deque<Step> steps=new ArrayDeque<>();
    private record Step(Vec3d pos,long time){}
    private static Object connection,scene;
    private static LivingEntity enemy;
    private static UUID killer,scoreKey;
    private static String rival="",lastDeath="",summary="",deathSummary="",winner="";
    private static boolean dead,revenge;
    private static long won,died,hit,marker,hurt,start,ended,trail,noticeAt;
    private static float hp,own,loss,dealt;
    private static double angle;
    private static int hits,totems,selfPops,best;
    private static Vec3d swing;
    private static float facing;
    private static final Style medium=Style.EMPTY.withFont(Identifier.of("peaceful","medium"));
    private static final Style bold=Style.EMPTY.withBold(true), italic=Style.EMPTY.withItalic(true);
    static Style font(Style fallback){
        if(!DESIGN.active())return fallback;
        return switch(DESIGN.get("font")){case "Minecraft"->Style.EMPTY;case "Bold"->bold;case "Italic"->italic;case "Medium"->medium;default->fallback;};
    }
    static void notifyHud(String value){
        if(!HISTORY.active())return;
        if(notices.size()>=3)notices.removeLast();
        notices.addFirst(value);noticeAt=System.currentTimeMillis();
    }
    private static int[] score(PlayerEntity p){
        scoreKey=p.getUuid();rival=p.getName().getString();
        if(rivals.size()>=256&&!rivals.containsKey(scoreKey))rivals.remove(rivals.keySet().iterator().next());
        return rivals.computeIfAbsent(scoreKey,k->new int[2]);
    }
    private static float health(LivingEntity p){return p.getHealth()+p.getAbsorptionAmount();}
    static void attack(LivingEntity e){
        var p=MinecraftClient.getInstance().player;
        if(p==null)return;
        long now=System.currentTimeMillis();
        if(e!=enemy||now-hit>8000){
            start=now;hits=totems=selfPops=0;loss=dealt=0;enemy=e;
            if(e instanceof PlayerEntity player)score(player);
        }
        hit=now;hp=health(e);
        if(TRAIL.active() && net.minecraft.registry.Registries.ITEM.getId(p.getMainHandStack().getItem()).getPath().endsWith("_sword")){
            trail=now;swing=new Vec3d(p.getX(),p.getY()+1.25,p.getZ());facing=p.getYaw();
        }
    }
    static void pop(Entity e){
        if(e==enemy)totems++;
        if(e==MinecraftClient.getInstance().player)selfPops++;
    }
    private static void sample(long now){
        if(enemy==null||enemy.isRemoved())return;
        float cur=health(enemy);
        if(cur<hp && now-hit<=650){dealt+=hp-cur;hits++;marker=now;}
        hp=cur;
    }
    private static void recap(long now){
        summary=String.format(Locale.ROOT,"%.1fs   %d hits   %.1f ↑  %.1f ↓   Totem %d / %d",Math.max(0,now-start)/1000.,hits,dealt,loss,selfPops,totems);
        ended=now;enemy=null;
    }
    static void win(PlayerEntity other){
        won=System.currentTimeMillis();sample(won);score(other)[0]++;
        winner=other.getName().getString();
        revenge=other.getUuid().equals(killer);if(revenge)killer=null;
        best=Combat.streak;recap(won);Stats.event(true,best);
    }
    static void tick(MinecraftClient mc){
        var p=mc.player;long now=System.currentTimeMillis();
        Stats.tick(mc);
        if(connection!=mc.getNetworkHandler()){
            connection=mc.getNetworkHandler();rivals.clear();killer=scoreKey=null;
            notices.clear();died=won=ended=noticeAt=0;dead=false;
        }
        if(scene!=mc.world||p==null){
            scene=mc.world;steps.clear();swing=null;enemy=null;
            own=p==null?0:health(p);hurt=marker=hit=0;
        }
        if(p==null)return;
        if(mc.isPaused())return;
        float life=health(p);
        if(dead && p.isAlive()){dead=false;died=now;own=life;won=0;}
        if(life<own){
            var attacker=p.getAttacker();
            if(attacker!=null){
                angle=Math.atan2(attacker.getZ()-p.getZ(),attacker.getX()-p.getX())-Math.PI/2;
                hurt=now;
            }
            if(enemy!=null)loss+=own-life;
        }
        own=life;sample(now);
        if(!dead&&!p.isAlive()){
            dead=true;Match.deaths++;died=now;Stats.event(false,0);
            var attacker=p.getAttacker();
            killer=null;lastDeath="?";
            if(attacker!=null){
                lastDeath=attacker.getName().getString();
                if(attacker instanceof PlayerEntity other){score(other)[1]++;killer=other.getUuid();}
            }
            deathSummary="";
            if(enemy!=null){recap(now);deathSummary=summary;}
        }
        if(enemy!=null && (now-hit>8000||enemy.isRemoved()))recap(now);
        while(!steps.isEmpty()&&now-steps.getFirst().time>1250)steps.removeFirst();
        if(STEPS.active()&&p.isOnGround()){
            var point=new Vec3d(p.getX(),p.getY()+.055,p.getZ());
            if(steps.isEmpty()||steps.getLast().pos.squaredDistanceTo(point)>.32)steps.addLast(new Step(point,now));
        }
    }
    static List<String> lines(MinecraftClient mc,Module m,long now){
        String name=Pulse.streamer()?"Player":winner;
        switch(m){
            case RIVAL -> {if(scoreKey!=null){int[] s=rivals.get(scoreKey);return List.of((Pulse.streamer()?"Player":rival)+"   "+s[0]+" : "+s[1]);}}
            case REVENGE -> {if(revenge&&now-won<3500)return List.of("REVENGE   "+name);}
            case RECAP -> {if(now-ended<7500)return List.of("COMBAT RECAP",summary);}
            case TRACKER -> {if(enemy instanceof PlayerEntity&&now-hit<8000)return List.of("Totem   ×"+Totems.used(enemy));}
            case VICTORY -> {if(now-won<2600&&!dead)return List.of("VICTORY   ·   "+name);}
            case MILESTONE -> {if(best>0&&best%5==0&&now-won<4000)return List.of("★   STREAK ×"+best+"   ★");}
            case COMBOTIME -> {if(Extra.combo(now)>0)return List.of(String.format(Locale.ROOT,"Combo   %.1fs",(now-Extra.start)/1000.));}
            case LASTDEATH -> {if(!dead&&now-died<8500)return List.of("DEFEAT   ·   "+(Pulse.streamer()?"Player":lastDeath),deathSummary);}
            case PEARL -> {
                float f=mc.player.getItemCooldownManager().getCooldownProgress(Items.ENDER_PEARL,0f);
                if(f>0)return List.of("Pearl   "+Math.round(100*f)+"%");
            }
            case WATERMARK -> {return List.of("PEACEFUL"+(m.is("nick")&&!Pulse.streamer()?"  /  "+mc.player.getName().getString():""));}
            case HISTORY -> {if(now-noticeAt<9000&&!Pulse.streamer())return notices.stream().map(Lang::t).toList();}
            default -> {}
        }
        return List.of();
    }
    static void overlay(DrawContext c,MinecraftClient mc){
        int w=c.getScaledWindowWidth(),h=c.getScaledWindowHeight(),x=w/2,y=h/2;
        long now=System.currentTimeMillis();
        if(LIFE.active()){
            float amount=1-2*mc.player.getHealth()/Math.max(1,mc.player.getMaxHealth());
            if(amount>0)for(int i=0;i<18;i++){
                int col=((int)(amount*(18-i)*7)<<24)|0xCA1639;
                c.fill(i,i,w-i,i+1,col);c.fill(i,h-i-1,w-i,h-i,col);
                c.fill(i,i,i+1,h-i,col);c.fill(w-i-1,i,w-i,h-i,col);
            }
        }
        if(CINEMA.active()&&now-won<1400){
            int b=(int)(h*.07*Math.sin((now-won)*Math.PI/1400));
            c.fill(0,0,w,b,0xDD030305);c.fill(0,h-b,w,h,0xDD030305);
        }
        if(MARKER.active()&&now-marker<220)
            Burst.marker(c,x,y,(now-marker)/220.);
        if(DIRECTION.active()&&now-hurt<1200){
            double r=angle-Math.toRadians(mc.player.getYaw());
            for(int i=-10;i<=10;i++){
                int u=x+(int)(40*Math.sin(r+i*.025)),v=y-(int)(40*Math.cos(r+i*.025));
                c.fill(u,v,u+3,v+3,0xEEFF5044);
            }
        }
    }
    static boolean effects(){return SKY.active()||WEATHER.active()||AURA.active()||HALO.active()||CRYSTALWINGS.active()||STEPS.active()||(TRAIL.active()&&System.currentTimeMillis()-trail<340);}
    static void world(Vec3d cam,long now){
        if(!effects())return;
        var p=MinecraftClient.getInstance().player;if(p==null)return;
        Fx.flat=false;Fx.sc=Fx.esp=Fx.al=1;Fx.glow=false;Fx.ox=Fx.oy=Fx.oz=0;
        double t=(now%3600000)/1000.,x=p.getX()-cam.x,y=p.getY()-cam.y,z=p.getZ()-cam.z;
        Fx.tr=.75;Fx.tg=.9;Fx.tb=1;
        if(Theme.global())Fx.cor(0);
        if(SKY.active())for(int i=0;i<180;i++){
            double a=i*2.4,v=(i+.5)/180,r=72*Math.sqrt(1-v*v);
            Fx.dot(r*Math.cos(a),72*v,r*Math.sin(a),.08+.07*(i%3),1,.65+.3*Math.sin(t*2+i));
        }
        if(AURA.active())for(int i=0;i<32;i++){
            double a=i*2.4+t*1.8;
            Fx.dot(x+.76*Math.cos(a),y+.1+(i*.31+t*.4)%1.85,z+.76*Math.sin(a),.025,1,.7);
        }
        boolean fora=!MinecraftClient.getInstance().options.getPerspective().isFirstPerson();
        if(fora && HALO.active()){
            double hy=y+(p.isSneaking()?1.85:2.15)+.03*Math.sin(t*2);
            for(int i=0;i<64;i++){
                double a=i*Math.PI/32+t;
                Fx.dot(x+.34*Math.cos(a),hy,z+.34*Math.sin(a),.022,1,.75+.25*Math.sin(a*3-t*4));
            }
        }
        if(fora && CRYSTALWINGS.active()){
            double yaw=Math.toRadians(p.bodyYaw),fx=-Math.sin(yaw),fz=Math.cos(yaw),rx=Math.cos(yaw),rz=Math.sin(yaw);
            double flap=.18+.14*Math.sin(t*3),base=y+(p.isSneaking()?1.05:1.3);
            for(int side=-1;side<=1;side+=2)for(int f=0;f<5;f++)for(int i=1;i<=14;i++){
                double d=i/14.,out=.1+d*(1-f*.11),back=.18+out*flap;
                double up=base+.55*Math.sin(d*2.2)-f*.17*d-.04*f;
                Fx.dot(x+side*rx*out-fx*back,up,z+side*rz*out-fz*back,.024,1,1-d*.45);
            }
        }
        if(STEPS.active())for(var s:steps){
            var d=s.pos.subtract(cam);double f=1-(now-s.time)/1250.;
            for(int i=0;i<10;i++)Fx.dot(d.x+.11*Math.cos(i*.628),d.y,d.z+.18*Math.sin(i*.628),.022,1,f);
        }
        if(TRAIL.active()&&swing!=null&&now-trail<340){
            var d=swing.subtract(cam);double f=(now-trail)/340.;
            for(int i=0;i<34;i++){
                double a=Math.toRadians(facing)+1.15-2.3*Math.min(1,f*2)+i*.028;
                Fx.dot(d.x-1.3*Math.sin(a),d.y+.45-f*.9+i*.012,d.z+1.3*Math.cos(a),.045,1,(1-f)*(1-i/34.));
            }
        }
        if(WEATHER.active()){
            String style=WEATHER.get("style");
            Fx.tr=1;Fx.tg=style.equals("Snow")?1:.52;Fx.tb=style.equals("Ember")?.12:.86;
            if(Theme.global())Fx.cor(0);
            for(int i=0;i<120;i++){
                double v=(i*1.731+t*1.4)%8;
                Fx.dot(x+Math.sin(i*43)*8+Math.sin(t+i),y+(style.equals("Ember")?v:8-v)-2,z+Math.cos(i*12)*8,.024,1,.8);
            }
        }
        Fx.tr=Fx.tg=Fx.tb=1;
    }
    static void stop(){Stats.stop();}
}
