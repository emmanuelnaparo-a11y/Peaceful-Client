package peaceful.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.state.OutlineRenderState;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peaceful.Mundo9;

@Mixin(WorldRenderer.class)
public class Mundo9Mixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void peaceful$world(ObjectAllocator allocator, RenderTickCounter tick, boolean outline, Camera camera,
                                Matrix4f position, Matrix4f matrix, Matrix4f projection, GpuBufferSlice fog, Vector4f fogColor,
                                boolean sky, CallbackInfo ci) {
        Mundo9.fim(position);
    }

    @Inject(method = "drawBlockOutline", at = @At("HEAD"), cancellable = true)
    private void peaceful$outline(MatrixStack matrices, VertexConsumer vertices, double x, double y, double z,
                                  OutlineRenderState state, int color, CallbackInfo ci) {
        if (!Mundo9.contorno(matrices, state)) ci.cancel();
    }
}
