package peaceful;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

@SuppressWarnings({"rawtypes","unchecked"})
final class HandGlowFeature extends FeatureRenderer<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> {
    private HandGlowFeature(FeatureRendererContext context){super(context);}
    static void register(){
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type,renderer,features,context)->{
            if(renderer instanceof PlayerEntityRenderer)features.register(new HandGlowFeature(renderer));
        });
    }
    @Override public void render(MatrixStack matrices,VertexConsumerProvider buffers,int light,AbstractClientPlayerEntity state,
                                 float limb,float stride,float delta,float progress,float yaw,float pitch){
        if(!Module.HANDGLOW.active()||!Module.HANDGLOW.is("third"))return;
        var mc=MinecraftClient.getInstance();
        if(mc.player==null||state!=mc.player||mc.player.isInvisible()||mc.player.isSpectator()||mc.options.getPerspective().isFirstPerson())return;
        var model=getContextModel();
        HandGlow.arm(matrices,buffers,model.rightArm,false,false);
        HandGlow.arm(matrices,buffers,model.leftArm,true,false);
    }
}
