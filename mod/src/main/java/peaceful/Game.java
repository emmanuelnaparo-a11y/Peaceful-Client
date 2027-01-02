package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;
import peaceful.mixin.OptionAccessor;
import java.util.ArrayDeque;

/** Estado dos módulos que mexem no jogo. */
public final class Game {
    public static boolean zooming, looking;
    public static float lookYaw, lookPitch;
    public static int zoomLevel = 4;
    private static double zoomNow = 1;
    private static long zoomTime;
    static final long STARTED = System.currentTimeMillis();
    static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    static LivingEntity target;
    static double reach;
    static long hitAt;
    private static Double gammaBefore;
    private static Boolean sneakBefore, sprintBefore;
    private static boolean heldSneak;
    private static LivingEntity sprintOwner;
    private static Perspective perspective;
    private static final boolean[] warned = new boolean[4];
    static long warnAt;

    public static boolean slowZoom() { return Module.ZOOM.is("slow"); }

    public static void look(double dx, double dy) {
        float s = Module.FREELOOK.number("sens") / 100f * .15f;
        lookYaw += (float) dx * s;
        float pitch = lookPitch + (float) dy * s * (Module.FREELOOK.is("invert") ? -1 : 1);
        lookPitch = Math.max(-90, Math.min(90, pitch));
    }

    public static void click(int button) {
        if (button < 2) (button == 0 ? LEFT : RIGHT).add(System.currentTimeMillis());
    }

    static int cps(ArrayDeque<Long> q) {
        long limit = System.currentTimeMillis() - 1000;
        while (!q.isEmpty() && q.peek() < limit) q.poll();
        return q.size();
    }

    static boolean hypixel(MinecraftClient mc) {
        var s = mc.getCurrentServerEntry();
        return s != null && s.address.toLowerCase().contains("hypixel");
    }

    /** Multiplicador do FOV usado pelo zoom. */
    public static double zoomFactor() {
        long now = System.nanoTime();
        double goal = zooming ? 1.0 / zoomLevel : 1, step = Module.ZOOM.is("smooth") ? 1 - Math.exp(-(now - zoomTime) / 6e7) : 1;
        zoomTime = now;
        zoomNow += (goal - zoomNow) * step;
        if (Math.abs(zoomNow - goal) < .002) zoomNow = goal;
        return zoomNow;
    }

    static void tick(MinecraftClient mc, boolean zoomKey, boolean lookKey) {
        var o = mc.options;
        var p = mc.player;

        boolean zoom = Module.ZOOM.active() && zoomKey && mc.currentScreen == null;
        if (zoom && !zooming) zoomLevel = Module.ZOOM.number("level");
        zooming = zoom;

        boolean look = Module.FREELOOK.active() && lookKey && p != null && mc.currentScreen == null && !hypixel(mc);
        if (look && !looking) {
            perspective = o.getPerspective();
            lookYaw = p.getYaw(); lookPitch = p.getPitch();
            o.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (!look && looking) o.setPerspective(perspective);
        looking = look;

        if (Module.BRIGHT.active()) {
            if (gammaBefore == null) gammaBefore = o.getGamma().getValue();
            ((OptionAccessor) (Object) o.getGamma()).peaceful$set(Module.BRIGHT.get("power").equals("média") ? 4.0 : 12.0);
        } else restoreGamma(mc);

        if (Module.TSNEAK.active()) {
            if (sneakBefore == null) sneakBefore = o.getSneakToggled().getValue();
            o.getSneakToggled().setValue(true);
        } else if (sneakBefore != null) { o.getSneakToggled().setValue(sneakBefore); sneakBefore = null; }
        if (Module.TSPRINT.active()) {
            if (sprintBefore == null) sprintBefore = o.getSprintToggled().getValue();
            o.getSprintToggled().setValue(true);
        } else if (sprintBefore != null) { o.getSprintToggled().setValue(sprintBefore); sprintBefore = null; }

        boolean sneak = Module.SNEAK.active() && mc.currentScreen == null && p != null;
        if (sneak) o.sneakKey.setPressed(true);
        else if (heldSneak) o.sneakKey.setPressed(false);
        heldSneak = sneak;

        if (p == null) { target = sprintOwner = null; return; }
        if(sprintOwner!=p||!p.isSprinting()||o.sprintKey.isPressed())sprintOwner=null;
        if(sprintOwner==p&&!Module.SPRINT.active()){
            p.setSprinting(false);
            sprintOwner=null;
        }
        if (Module.SPRINT.active() && mc.currentScreen==null && p.isAlive() && !p.isSpectator() && !p.hasVehicle() && !p.isSprinting() && p.input.movementForward > 0 && !p.isSneaking() && !p.isUsingItem()
                && !p.horizontalCollision && (p.getAbilities().allowFlying || p.getHungerManager().getFoodLevel() > 6)
                && !p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.BLINDNESS)){
            p.setSprinting(true);
            if(!o.sprintKey.isPressed())sprintOwner=p;
        }

        if (target != null && (!target.isAlive() || target.isRemoved() || target.getWorld() != mc.world || p.distanceTo(target) > 24)) target = null;

        if (Module.ARMORWARN.active()) {
            var slots = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
            for (int i = 0; i < 4; i++) {
                var item = p.getEquippedStack(slots[i]);
                boolean low = item.isDamageable() && (item.getMaxDamage() - item.getDamage()) * 100 <= item.getMaxDamage() * Module.ARMORWARN.number("limit");
                if (low && !warned[i]) {
                    warnAt = System.currentTimeMillis();
                    if (Module.ARMORWARN.is("sound")) p.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1, .7f);
                }
                warned[i] = low;
            }
        }
    }

    static void restoreGamma(MinecraftClient mc) {
        if (gammaBefore == null) return;
        ((OptionAccessor) (Object) mc.options.getGamma()).peaceful$set(gammaBefore);
        gammaBefore = null;
    }
}
