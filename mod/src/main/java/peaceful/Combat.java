package peaceful;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import java.util.*;

/** Alvo na hitbox, Kill Effect (Abismo) e Hit Sound. */
public final class Combat {
    private record Kill(Vec3d pos, long at, String style, double speed, double size, Echo echo, boolean demo) {}
    private static final String[] ALL = {"abismo", "raio", "petalas", "buraco", "almas", "laminas", "galaxia", "gelo", "inferno", "glitch"};
    private static long lastSound;
    private static final List<Kill> FX = new ArrayList<>();
    static LivingEntity victim;
    static long hitAt;

    static void hit(LivingEntity e, boolean crit) {
        victim = e; hitAt = System.currentTimeMillis();
        Match.attack(e);
        Duel.attack(e);
        Arena.attack(e);
        Extra.hit(e);
        Pulse.hit(e);
        if (Module.HITSOUND.active() && hitAt - lastSound > 60) { lastSound = hitAt; sound(crit ? "crit" : "som"); }
    }

    /** Toca o som escolhido para "som" (acerto), "crit" ou "abate". */
    static void sound(String key) { sound(Module.HITSOUND, key); }

    static void sound(Module m, String key) {
        String name = m.get(key), tone = m.get("tom");
        float pitch = tone.equals("grave") ? .8f : tone.equals("agudo") ? 1.25f : 1;
        if (m.is("var")) pitch *= .95f + (float) Math.random() * .1f;
        if (name.equals("proprio")) OwnSound.play(pitch, m.number("vol") / 100f);
        else play(name, pitch, m.number("vol") / 100f);
    }

    private static void play(String id, float pitch, float volume) {
        if(java.util.Set.of("Bell","Chime","Flute","Harp","Pling","Snare","Bass","Cowbell").contains(id)){
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(
                SoundEvent.of(Identifier.of("minecraft","block.note_block."+id.toLowerCase(java.util.Locale.ROOT))),pitch,volume));
            return;
        }
        MinecraftClient.getInstance().getSoundManager().play(
                PositionedSoundInstance.master(SoundEvent.of(Identifier.of("peaceful", id)), pitch, volume));
    }

    private static void spawn(Vec3d pos, Echo echo, boolean demo) {
        Module m = Module.KILLFX;
        String style = m.get("estilo");
        if (style.equals("sortear")) style = ALL[(int) (Math.random() * ALL.length)];
        String d = m.get("dur");
        if (FX.size() == 3) FX.remove(0);
        FX.add(new Kill(pos, System.currentTimeMillis(), style, d.equals("longa") ? 1 / 1.5 : d.equals("curta") ? 1 / .7 : 1, m.number("tam") / 100.0, echo, demo));
    }

    /** Botão Testar: o efeito aparece 3 blocos à frente. */
    static void test(MinecraftClient mc) {
        if (mc.player == null) return;
        spawn(mc.player.getPos().add(Vec3d.fromPolar(0, mc.player.getYaw()).multiply(3)), Echo.capture(mc.player), true);
    }

    private static double length(Kill k) { return (k.style.equals("abismo") ? 2.65 : 3.0) / k.speed; }

    private static Object scene;
    public static boolean replaces(net.minecraft.entity.Entity entity) {
        if (FX.isEmpty() || !(entity instanceof PlayerEntity player) || !player.isDead() || !Module.KILLFX.active()) return false;
        for (Kill k:FX) if (!k.demo && k.echo!=null && k.echo.id==player.getId()) return true;
        return false;
    }

    // O pacote pode chegar antes da vida atualizada ou no mesmo tick da remoção.
    public static void deathNotice(net.minecraft.entity.Entity target) {
        Duel.death(target);
        if(target instanceof LivingEntity e)credit(e,false);
    }
    static void credit(LivingEntity victim,boolean confirmed) {
        if(!Match.credit(victim,confirmed))return;
        var target=victim;
        Duel.death(target);
        if (Module.KILLFX.active() && (!Module.KILLFX.is("players") || victim instanceof PlayerEntity))
            spawn(victim.getPos(),Echo.capture(victim),false);
        var self = MinecraftClient.getInstance().player;
        if (self != null && self.isAlive() && target != self && target instanceof net.minecraft.client.network.AbstractClientPlayerEntity other) {
            lastOpponent = other;
            streak++;
            Match.win();
            Arena.win(other);
            lastKill = System.currentTimeMillis();
        }
        if(Combat.victim==target)Combat.victim=null;
        Pulse.death(target);
        if (Module.KILLSOUND.active()) sound(Module.KILLSOUND, "som");
        else if (Module.HITSOUND.active()) sound("abate");
    }

    static int streak;
    static long lastKill;
    static net.minecraft.client.network.AbstractClientPlayerEntity lastOpponent;
    private static PlayerEntity owner;
    static void tick(MinecraftClient mc) {
        Duel.tick(mc);
        Match.tick(mc);
        if (scene != mc.world || owner != mc.player || mc.player == null || !mc.player.isAlive()) {
            owner = mc.player;
            streak = 0;
            victim = null;
            lastOpponent = null;
        }
        if (System.currentTimeMillis() - lastKill >= 6000) lastOpponent = null;
        if (scene!=mc.world) { scene=mc.world; FX.clear(); victim=null; }
        if (mc.world == null) { victim = null; FX.clear(); return; }
        if (!FX.isEmpty()) {
            long now = System.currentTimeMillis();
            FX.removeIf(f -> (!f.demo && !Module.KILLFX.active()) || (now-f.at)/1000.0 > length(f));
        }
        if (victim == null) return;
        if (System.currentTimeMillis() - hitAt > 5000) victim = null;
        else if (victim.isDead() || victim.getHealth() <= 0) deathNotice(victim);
    }

    /** Prévia com a skin local, só com a tela aberta, sem som. */
    private static void kill(String style,double t,double duration){
        double f=Math.max(0,Math.min(1,Math.min(t*5,(duration-t)*2)));
        f=f*f*(3-2*f);
        Fx.play(style,t,f);
        Fx.finish(style,t,f);
    }
    private static Module ring(){
            Fx.mode = switch (Module.TARGETRING.get("cor")) { case "branco" -> -2f; case "vermelho" -> 0f; case "laranja" -> .07f; case "amarelo" -> .15f; case "verde" -> .33f; case "ciano" -> .5f; case "azul" -> .62f; case "roxo" -> .76f; case "rosa" -> .9f; default -> -1f; };
            Module r = Module.TARGETRING;
            Fx.sc = 1; Fx.esp = r.number("esp") / 100.0; Fx.al = r.number("op") / 100.0; Fx.glow = r.is("glow");
            return r;
    }
    static void preview(Module m, DrawContext ctx, int cx, int ground, float alpha) {
        boolean extra=Burst.previewed(m),targetRing=m==Module.TARGETRING||extra;
        long now = System.currentTimeMillis();
        String style = extra?"":m.get("estilo"), d = targetRing?"":m.get("dur");
        if (style.equals("sortear")) style = ALL[(int) (now / 5000 % ALL.length)];
        double speed = d.equals("longa") ? 1 / 1.5 : d.equals("curta") ? 1 / .7 : 1, end = style.equals("abismo") ? 2.65 : 3.0;
        double t = now % (long) ((end / speed + .4) * 1000) / 1000.0 * speed;
        if(extra)t=(now%1200)/1200.;
        else if(targetRing)t=now%100000/1000.0*m.number("vel")/100.;
        else if (t >= end) return;
        var self=MinecraftClient.getInstance().player;
        if (self!=null&&!extra) {
            Echo previewBody=Echo.capture(self);
            if(previewBody!=null) previewBody.preview(ctx,style,targetRing?0:t,cx,ground);
        }
        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, ground, 0);
        ctx.getMatrices().scale(22, 22, 1);
        Fx.buf = ctx.getVertexConsumers().getBuffer(RenderLayer.getGui());
        Fx.mat = ctx.getMatrices().peek().getPositionMatrix();
        Fx.right = new org.joml.Vector3f(1, 0, 0);
        Fx.up = new org.joml.Vector3f(0, 1, 0);
        Fx.ox = Fx.oy = Fx.oz = 0;
        if(extra){
            Fx.flat=true;Fx.sc=1.5;Fx.al=alpha;Fx.esp=1;Fx.glow=false;
            if(m==Module.HITSPARK)Burst.sparks(t,m.number("density"));else Burst.jump(t,m.number("radius"));
        }
        else if(targetRing){ring(); Fx.flat=true;Fx.al*=alpha; Fx.play(style,t,1);}
        else {
        Fx.sc = m.number("tam") / 100.0; Fx.esp = 1; Fx.al = alpha; Fx.glow = false; Fx.mode = -2; Fx.flat = true;
        kill(style,t,end);
        }
        Fx.flat = false;
        ctx.draw();
        ctx.getMatrices().pop();
    }

    static void render(WorldRenderContext ctx) {
        if (ctx.matrixStack() == null || (!Arena.effects() && !Pulse.hasWorld() && FX.isEmpty() && (victim==null || !Module.TARGETRING.active()))) return;
        Fx.mat = ctx.matrixStack().peek().getPositionMatrix();
        Vec3d cam = ctx.camera().getPos();
        long now = System.currentTimeMillis();
        var late=MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        for (Kill k:FX) if (k.echo!=null) {
            double age=(now-k.at)*.001*k.speed;
            k.echo.draw(late,k.style,age,k.pos.x-cam.x,k.pos.y-cam.y,k.pos.z-cam.z);
        }
        Fx.buf = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        Fx.right = ctx.camera().getRotation().transform(new org.joml.Vector3f(1, 0, 0));
        Fx.up = ctx.camera().getRotation().transform(new org.joml.Vector3f(0, 1, 0));
        Arena.world(cam,now);
        Pulse.drawWorld(cam,now);
        var e = victim;
        if (Module.TARGETRING.active() && e != null && !e.isInvisible()) {
            Vec3d p = e.getLerpedPos(ctx.tickCounter().getTickDelta(false)).subtract(cam);
            Fx.ox = p.x; Fx.oy = p.y; Fx.oz = p.z;
            Module r = ring();
            Fx.play(r.get("estilo"), now % 100000 / 1000.0 * r.number("vel") / 100.0, 1);
        }
        for (Kill k : FX) {
            double t = (now - k.at) / 1000.0 * k.speed, dur = k.style.equals("abismo") ? 2.65 : 3.0;
            Fx.sc = k.size; Fx.esp = 1; Fx.al = 1; Fx.glow = true; Fx.mode = -2;
            Fx.ox = k.pos.x - cam.x; Fx.oy = k.pos.y - cam.y; Fx.oz = k.pos.z - cam.z;
            if (t < dur) kill(k.style,t,dur);
        }
        late.draw();
    }
}
