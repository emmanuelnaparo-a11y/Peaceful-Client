package peaceful.mixin;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
abstract class GlowItemMixin {
    @Inject(method="renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",at=@At("RETURN"))
    private void peaceful$grip(LivingEntity player,ItemStack item,net.minecraft.client.render.model.json.ModelTransformationMode mode,boolean left,
            MatrixStack matrices,VertexConsumerProvider buffers,int light,CallbackInfo ci){
        if(peaceful.Module.NSTUFF.active()&&!item.isEmpty()&&player==net.minecraft.client.MinecraftClient.getInstance().player){
            switch(mode){
                case FIRST_PERSON_RIGHT_HAND -> peaceful.ItemEdge.draw(item,matrices,buffers,false);
                case FIRST_PERSON_LEFT_HAND -> peaceful.ItemEdge.draw(item,matrices,buffers,true);
                default -> {}
            }
        }
        if(!peaceful.Module.HANDGLOW.active()||item.isEmpty()||player!=net.minecraft.client.MinecraftClient.getInstance().player)return;
        switch(mode){
            case FIRST_PERSON_RIGHT_HAND -> peaceful.HandGlow.grip(matrices,buffers,false);
            case FIRST_PERSON_LEFT_HAND -> peaceful.HandGlow.grip(matrices,buffers,true);
            default -> {}
        }
    }
}
