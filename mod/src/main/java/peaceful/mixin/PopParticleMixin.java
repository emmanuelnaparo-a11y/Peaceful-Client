package peaceful.mixin;

import peaceful.PopTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.particle.ParticleManager.class)
abstract class PopParticleMixin {
    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void peaceful$noTotem(net.minecraft.entity.Entity e, net.minecraft.particle.ParticleEffect effect, int age, CallbackInfo ci) {
        if (effect.getType() == net.minecraft.particle.ParticleTypes.TOTEM_OF_UNDYING && PopTweaks.noParticles()) ci.cancel();
    }
}
