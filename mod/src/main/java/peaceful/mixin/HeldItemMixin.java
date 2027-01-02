package peaceful.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import peaceful.Visual;
import peaceful.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
abstract class HeldItemMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void peaceful$push(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing, ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        if(!item.isEmpty() && swing>0 && Module.SWING.active()){
            float side=(player.getMainArm()==net.minecraft.util.Arm.RIGHT)==(hand==Hand.MAIN_HAND)?1:-1;
            Visual.swing(matrices,swing,side);
        }
        Visual.hand(matrices, hand == Hand.MAIN_HAND, item.isOf(Items.SHIELD), item);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void peaceful$pop(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing, ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) { matrices.pop(); }
}
