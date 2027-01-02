package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;

final class Pulse {
    private static Object world;
    private static boolean ground;
    private static int slot = -1;
    private static long frame, started, noticeAt;
    private static double current, from;
    private static float yaw, pitch;
    private static int blur;
    private static String notice = "";
    private record Wave(Vec3d pos,long at,boolean jump,int size) {}
    private static final List<Wave> waves = new ArrayList<>();
    private record Mark(LivingEntity mob,float hp,long at) {}
    private static final List<Mark> marks = new ArrayList<>();
    private record NumberPop(Vec3d pos,long at,String text) {}
    private static final List<NumberPop> pops = new ArrayList<>();
    private static final int[] samples = new int[80];
    private static int head;
    static int kills;
    static void message(String s){
        if(!Module.ISLAND.active())return;
        notice = s;
        noticeAt = System.currentTimeMillis();
    }
    static boolean streamer(){return Module.STREAMER.active();}
    static void death(net.minecraft.entity.Entity e){
        if(!(e instanceof PlayerEntity)&&Module.KILLCOUNT.active()&&!Module.KILLCOUNT.is("players"))addKills(1);
    }
    static void addKills(int count){
        kills+=count;
        message("Abates  ·  "+kills);
    }
    static void critical(LivingEntity e){
        if(!Module.CRITICAL.active()||e.isInvisible())return;
        if(waves.size()>=12)waves.remove(0);
        waves.add(new Wave(new Vec3d(e.getX(),e.getY()+e.getHeight()*.63,e.getZ()),System.currentTimeMillis(),false,-Module.CRITICAL.number("count")));
    }
    static void hit(LivingEntity e){
        long now=System.currentTimeMillis();
        if(Module.HITSPARK.active() && !e.isInvisible()){
            if(waves.size()>=12)waves.remove(0);
            waves.add(new Wave(new Vec3d(e.getX(), e.getY()+e.getHeight()*.55, e.getZ()),now,false,Module.HITSPARK.number("density")));
        }
        if(Module.DAMAGENUM.active() && !e.isInvisible()){
            marks.removeIf(m->m.mob==e);
            if(marks.size()>=8)marks.remove(0);
            marks.add(new Mark(e,e.getHealth()+e.getAbsorptionAmount(),now));
        }
    }
    static void tick(MinecraftClient mc){
        var p=mc.player;
        if(p==null && world==null)return;
        if(world!=mc.world || p==null){
            world=mc.world;
            waves.clear(); marks.clear(); pops.clear();
            ground=false; slot=-1; blur=0; frame=0; noticeAt=0;
            if(p==null){kills=0;return;}
            yaw=p.getYaw(); pitch=p.getPitch();
        }
        long now=System.currentTimeMillis();
        if(ground && !p.isOnGround() && p.getVelocity().y>.07 && mc.options.jumpKey.isPressed() && Module.JUMPCIRCLE.active()){
            if(waves.size()>=12)waves.remove(0);
            waves.add(new Wave(new Vec3d(p.getX(),p.getY()-p.getVelocity().y+.02,p.getZ()),now,true,Module.JUMPCIRCLE.number("radius")));
        }
        ground=p.isOnGround();
        float dx=Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(p.getYaw()-yaw)),dy=Math.abs(p.getPitch()-pitch);
        yaw=p.getYaw(); pitch=p.getPitch();
        int level=Module.MOTION.active()?Math.min(Module.MOTION.number("level"),Math.round(Math.max(dx,dy)/2f)):0;
        blur=level==0?0:level+(dy>dx?3:0);
        waves.removeIf(w->now-w.at>(w.jump?720:420)||!(w.jump?Module.JUMPCIRCLE:w.size<0?Module.CRITICAL:Module.HITSPARK).active());
        pops.removeIf(n->now-n.at>850||!Module.DAMAGENUM.active());
        for(int i=marks.size()-1;i>=0;i--){
            Mark m=marks.get(i);
            if(!Module.DAMAGENUM.active()||now-m.at>480||m.mob.isRemoved()||m.mob.isInvisible()){marks.remove(i);continue;}
            float loss=m.hp-m.mob.getHealth()-m.mob.getAbsorptionAmount();
            if(loss>.01f){
                if(pops.size()>=8)pops.remove(0);
                pops.add(new NumberPop(new Vec3d(m.mob.getX(),m.mob.getY()+m.mob.getHeight(),m.mob.getZ()),now,
                    String.format(java.util.Locale.ROOT,Module.DAMAGENUM.is("decimal")?"%.1f":"%.0f",loss)));
                marks.remove(i);
            }
        }
    }
    static boolean moving(){return blur!=0 && Module.MOTION.active();}
    static int shader(){
        return (Module.SATURATION.active()?Module.SATURATION.number("n"):100)+(moving()?blur*400:0);
    }
    static boolean hasWorld(){return !waves.isEmpty()||!pops.isEmpty();}
    private static final String[] DIGITS={"111101101101111","010110010010111","111001111100111","111001111001111","101101111001001","111100111001111","111100111101111","111001001001001","111101111101111","111101111001111","000000000000010"};
    static void drawWorld(Vec3d cam,long now){
        if(!hasWorld())return;
        Fx.flat=false; Fx.sc=Fx.esp=Fx.al=1; Fx.glow=false;
        int c=Theme.tint(0xFFFFFFFF);
        Fx.tr=(c>>16&255)/255.;Fx.tg=(c>>8&255)/255.;Fx.tb=(c&255)/255.;
        for(Wave w:waves){
            Vec3d p=w.pos.subtract(cam);
            Fx.ox=p.x;Fx.oy=p.y;Fx.oz=p.z;
            double t=Math.min(1,Math.max(0,(now-w.at)/(w.jump?720.:420.)));
            if(w.size<0){
                String effect=Module.CRITICAL.get("effect");
                for(int i=0;i<-w.size;i++){
                    double a=i*6.283185/-w.size+2*t,r=.16+t*(.6+i%3*.14);
                    double x=r*Math.cos(a),z=r*Math.sin(a),y=.26*Math.sin(5*a)+t*.3;
                    if(effect.equals("chuva"))y=.8-1.6*t+i%4*.1;
                    else if(effect.equals("órbita"))y=Math.sin(a*2)*.45;
                    else {x*=i%2==0?1:.55;z*=i%2==0?1:.55;}
                    Fx.dot(x,y,z,.045,2,1-t*t);
                }
                continue;
            }
            int n=w.jump?96:w.size;
            for(int i=0;i<n;i++){
                double angle=i*2*Math.PI/n+t*.6;
                double r=w.jump?(.15+1.15*(1-(1-t)*(1-t)))*w.size/100.:.12+t*(.32+i%5*.09);
                Fx.dot(r*Math.cos(angle),w.jump?0:t*(.75+i%7*.12)-1.1*t*t,r*Math.sin(angle),w.jump?.026:.034*(1-t),1,1-t*t);
            }
        }
        for(NumberPop n:pops){
            Vec3d p=n.pos.subtract(cam);
            Fx.ox=p.x;Fx.oy=p.y;Fx.oz=p.z;
            double t=Math.min(1,(now-n.at)/850.);
            for(int i=0;i<n.text.length();i++){
                char ch=n.text.charAt(i);
                if(ch!='.'&&(ch<'0'||ch>'9'))continue;
                String bits=DIGITS[ch=='.'?10:ch-'0'];
                for(int k=0;k<15;k++)if(bits.charAt(k)=='1'){
                    double x=(4*i+k%3-2*n.text.length()+1)*.042;
                    Fx.dot(x*Fx.right.x,.16+.72*t+(4-k/3)*.042,x*Fx.right.z,.021,1,1-t*t);
                }
            }
        }
        Fx.tr=Fx.tg=Fx.tb=1;
    }
    static void overlay(net.minecraft.client.gui.DrawContext ctx,MinecraftClient mc){
        long now=System.currentTimeMillis();
        int mid=ctx.getScaledWindowWidth()/2,h=ctx.getScaledWindowHeight();
        BladeBadge.draw(ctx,mc);
        if(Module.SMOOTHSLOT.active() && !mc.player.isSpectator()){
            int selected=mc.player.getInventory().selectedSlot;
            if(slot<0){current=selected;from=selected;}
            if(slot!=selected){started=now;from=current;slot=selected;}
            double p=Math.max(0,1-(now-started)/(double)Module.SMOOTHSLOT.number("duration"));
            current=slot+(from-slot)*p*p*p;
            int x=mid-90+(int)Math.round(current*20);
            Ui.round(ctx,x+3,h-3,14,2,1,0xFFF4F6F5);
        }else slot=-1;
        if(Module.ISLAND.active() && now-noticeAt<Module.ISLAND.number("time")*1000L){
            long left=Module.ISLAND.number("time")*1000L-now+noticeAt;
            double f=Math.max(0,Math.min(1,Math.min(now-noticeAt,left)/180.));
            var label=Ui.text(notice);
            int width=mc.textRenderer.getWidth(label);
            int y=(int)(10-31*(1-f)*(1-f));
            Ui.round(ctx,mid-width/2-11,y,width+22,19,10,0xDC090B0F);
            ctx.drawText(mc.textRenderer,label,mid-width/2,y+5,Theme.tint(0xFFF4F6F5),false);
        }
        if(Module.FRAMES.active()){
            long t=System.nanoTime();
            if(frame>0) samples[head]=(int)Math.min(500,(t-frame)/1000000L);
            head=(head+1)%samples.length; frame=t;
            int x=ctx.getScaledWindowWidth()-96,y=Module.FRAMES.get("side").equals("alto")?8:h-65;
            Ui.round(ctx,x,y,88,38,7,0xA008090B);
            int max=0;
            int tint=Theme.tint(0xFFF4F6F5);
            for(int i=0;i<samples.length;i++){
                int ms=samples[(head+i)%samples.length];max=Math.max(ms,max);
                int v=Math.min(18,Math.max(1,ms/2));
                ctx.fill(x+4+i,y+33-v,x+5+i,y+33,ms>33?0xFFFF7777:tint);
            }
            ctx.drawText(mc.textRenderer,Ui.text("Pico "+max+" ms"),x+5,y+4,0xFFF4F6F5,false);
        }else frame=0;
    }
}