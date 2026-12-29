package peaceful;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;

/** 1.19.x não tem as camadas de cor usadas nos efeitos: desenha direto pelo Tessellator. */
final class Imediato {
    static BufferBuilder comecar() {
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        return b;
    }

    static void desenhar() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tessellator.getInstance().draw();
        RenderSystem.enableCull();
        RenderSystem.enableTexture();
    }

    static net.minecraft.util.math.Vec3d girar(net.minecraft.client.render.Camera camera, float x, float y, float z) {
        //GIRAR
    }

    static void caixa(MatrixStack s, VertexConsumer v, double x1, double y1, double z1, double x2, double y2, double z2,
                      float r, float g, float b, float a) {
        double[][] c = {{x1, y1, z1}, {x2, y1, z1}, {x2, y1, z2}, {x1, y1, z2}, {x1, y2, z1}, {x2, y2, z1}, {x2, y2, z2}, {x1, y2, z2}};
        for (int i : new int[]{0, 1, 2, 3, 4, 7, 6, 5, 0, 4, 5, 1, 1, 5, 6, 2, 2, 6, 7, 3, 3, 7, 4, 0})
            v.vertex(s.peek().getPositionMatrix(), (float) c[i][0], (float) c[i][1], (float) c[i][2]).color(r, g, b, a).next();
    }
}
