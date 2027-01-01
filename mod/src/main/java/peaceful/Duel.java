package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;

/** Live PvP only. Never feeds a guessed attacker into kill credit. */
public final class Duel {
    static AbstractClientPlayerEntity opponent;
    static long at;
    private static Object world, self;
    private static Entity pending;
    private static long attackAt, hurtAt;
    private static int previousAttack;

    private static boolean ready(MinecraftClient mc) {
        if (world != mc.world || self != mc.player) {
            world = mc.world;
            self = mc.player;
            clear();
            previousAttack = mc.player == null ? 0 : mc.player.getLastAttackedTime();
        }
        if (world == null || self == null || !mc.player.isAlive() || mc.player.isSpectator()) {
            clear();
            return false;
        }
        return true;
    }

    private static void clear() {
        opponent = null;
        pending = null;
        hurtAt = at = 0;
    }

    public static void damage(Entity victim, Entity source) {
        var mc = MinecraftClient.getInstance();
        if (!ready(mc) || victim == null) return;
        if (victim != self && source != self && victim instanceof AbstractClientPlayerEntity v) Match.stolen(v);
        if (victim == source || source == null) return;
        Entity other = victim == self ? source : source == self ? victim : null;
        if (other instanceof AbstractClientPlayerEntity p && p.isAlive() && !p.isSpectator()
                && !p.getUuid().equals(mc.player.getUuid())) {
            Match.damage(p,source==self);
            opponent = p;
            at = System.currentTimeMillis();
            hurtAt = 0;
        }
    }

    static void death(Entity e) {
        if (e == self || e == opponent) clear();
        if (e == pending) pending = null;
    }

    // 1.19.2/3 have no damage-source packet. Match a local swing to hurt status.
    static void attack(Entity e) {
        if (ready(MinecraftClient.getInstance())) {
            pending = e instanceof AbstractClientPlayerEntity ? e : null;
            attackAt = System.currentTimeMillis();
        }
    }

    public static void hurt(Entity e) {
        if (!ready(MinecraftClient.getInstance())) return;
        long now = System.currentTimeMillis();
        if (e == self) hurtAt = now;
        else if (e == pending && now - attackAt < 800) {
            damage(e, MinecraftClient.getInstance().player);
            pending = null;
        }
        else if (e instanceof AbstractClientPlayerEntity v) Match.stolen(v);
    }

    static void tick(MinecraftClient mc) {
        if (!ready(mc)) return;
        long now = System.currentTimeMillis();
        if (opponent != null && (!opponent.isAlive() || opponent.isRemoved() ||
                now-at >= 1000L*Module.KILLFEED.number("dur"))) opponent = null;
        if (now-attackAt >= 800) pending = null;
        int stamp = mc.player.getLastAttackedTime();
        boolean fresh = stamp != previousAttack;
        previousAttack = stamp;
        if (hurtAt == 0) return;
        if (fresh && mc.player.getAttacker() != null) {
            hurtAt = 0;
            damage(mc.player, mc.player.getAttacker());
            return;
        }
        if (now-hurtAt < 50) return;
        long elapsed = now-hurtAt;
        hurtAt = 0;
        if (elapsed > 300) return;
        AbstractClientPlayerEntity candidate = null;
        for (var p : mc.world.getPlayers()) {
            if (p == self || !p.isAlive() || p.isSpectator() || !p.handSwinging || p.handSwingTicks > 4) continue;
            var delta = mc.player.getEyePos().add(0,-.45,0).subtract(p.getEyePos());
            if (delta.lengthSquared() > 20.25 || delta.normalize().dotProduct(p.getRotationVec(1)) < .80) continue;
            if (candidate != null) return;
            candidate = p;
        }
        if (candidate != null) damage(mc.player, candidate);
    }
}
