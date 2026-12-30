package peaceful.mixin;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
abstract class GlowArmMixin {
    @Inject(method="renderArm",at=@At("RETURN"))
    private void peaceful$arm(MatrixStack matrices,VertexConsumerProvider buffers,int light,
            net.minecraft.client.network.AbstractClientPlayerEntity player,ModelPart arm,ModelPart sleeve,CallbackInfo ci){
        if(!peaceful.Module.HANDGLOW.active())return;
        var model=(PlayerEntityModel)(Object)((PlayerEntityRenderer)(Object)this).getModel();
        peaceful.HandGlow.arm(matrices,buffers,arm,arm==model.leftArm,true);
    }
}
