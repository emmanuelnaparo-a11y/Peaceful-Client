package peaceful.mixin;

import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.entity.ItemEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.Module;

@Mixin(ItemEntityRenderer.class)
abstract class DropMixin {
    @Unique private boolean peaceful$ground;
    @Unique private boolean peaceful$block;
    @Unique private float peaceful$angle;
    @Unique private static final String peaceful$render="render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";
    @Unique private void peaceful$prepare(ItemEntity item,float delta){
        peaceful$ground=item.isOnGround();
        peaceful$block=item.getStack().getItem() instanceof net.minecraft.item.BlockItem;
        peaceful$angle=(item.getId()*137)%360;
        if(!peaceful$ground)peaceful$angle+=(item.age+delta)*Module.PHYSICS.number("spin")*.09f;
    }
    @Inject(method=peaceful$render,at=@At("HEAD"))
    private void peaceful$read(ItemEntity item,float yaw,float delta,MatrixStack matrices,VertexConsumerProvider consumers,int light,CallbackInfo ci){
        peaceful$prepare(item,delta);
    }
    @ModifyArg(method=peaceful$render,at=@At(value="INVOKE",target="Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V",ordinal=0),index=1)
    private float peaceful$height(float y){
        return !Module.PHYSICS.active()?y:peaceful$ground?(peaceful$block?.135f:.04f):.13f;
    }
    @ModifyArg(method=peaceful$render,at=@At(value="INVOKE",target="Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V",ordinal=0),index=0)
    private org.joml.Quaternionf peaceful$rotate(org.joml.Quaternionf original){
        if(!Module.PHYSICS.active())return original;
        float tilt=peaceful$ground?(peaceful$block?0:90):peaceful$angle;
        return new org.joml.Quaternionf().rotationY((float)Math.toRadians(peaceful$angle)).rotateX((float)Math.toRadians(tilt));
    }
}
