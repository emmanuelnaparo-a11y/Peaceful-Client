package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.OutlineRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public final class Mundo9 {
    /** Fim do desenho do mundo: HITBOX, Kill Effect, anel e waypoints. */
    public static void fim(Matrix4f vista) {
        if (MinecraftClient.getInstance().world == null) return;
        MatrixStack matrices = new MatrixStack();
        matrices.multiplyPositionMatrix(vista);
        var consumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        var context = new WorldRenderContext(matrices, consumers);
        World.hitboxes(context);
        Combat.render(context);
        Waypoints.render(context);
        consumers.draw();
    }

    /** true = desenhar o contorno original. */
    public static boolean contorno(MatrixStack matrices, OutlineRenderState state) {
        var consumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        boolean original = World.blockOutline(new WorldRenderContext(matrices, consumers), state);
        if (!original) consumers.draw();
        return original;
    }
}
