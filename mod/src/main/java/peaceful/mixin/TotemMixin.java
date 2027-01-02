package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.Totems;

@Mixin(ClientPlayNetworkHandler.class)
abstract class TotemMixin {
    // TAIL: só roda já na thread do jogo, uma vez por aviso
    @Inject(method="onGameMessage",at=@At("TAIL"))
    private void peaceful$combatMessage(net.minecraft.network.packet.s2c.play.GameMessageS2CPacket packet,CallbackInfo ci){
        peaceful.CombatStats.message(packet.content().getString());
    }
    @Inject(method = "onEntityStatus", at = @At("TAIL"))
    private void peaceful$totem(EntityStatusS2CPacket packet, CallbackInfo ci) {
        var world = MinecraftClient.getInstance().world;
        if (world == null) return;
        var entity = packet.getEntity(world);
        if (entity != null) {
            peaceful.CombatStats.status(entity,packet.getStatus());
            Totems.status(entity, packet.getStatus());
            if (packet.getStatus()==3) peaceful.Combat.deathNotice(entity);
        }
    }
}
