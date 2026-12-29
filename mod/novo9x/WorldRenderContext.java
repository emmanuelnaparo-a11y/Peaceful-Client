package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;

/** Só na 1.21.9: o mínimo que os efeitos usam do contexto da Fabric. */
record WorldRenderContext(MatrixStack matrices, VertexConsumerProvider.Immediate consumers) {
    GameRenderer gameRenderer() { return MinecraftClient.getInstance().gameRenderer; }
    ClientWorld world() { return MinecraftClient.getInstance().world; }
}
