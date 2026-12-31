package peaceful;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import peaceful.mixin.OverlayTextureAccessor;

import static peaceful.Module.*;

/** Cor de dano, saturação, HITBOX e contorno de bloco. */
public final class World {
    private static final int VANILLA_HURT = 0xB20000FF; // ABGR
    private static int hurt = VANILLA_HURT;
    private static PostEffectProcessor saturation;
    private static int width, height;

    static int hitRgb(){
        if(Theme.global())return Theme.rgb();
        if(HURTCOLOR.is("rainbow"))return java.awt.Color.HSBtoRGB(System.currentTimeMillis()%4000/4000f,.85f,1)&0xffffff;
        return switch(HURTCOLOR.get("tone")){
            case "RGB" -> HURTCOLOR.number("red")<<16 | HURTCOLOR.number("green")<<8 | HURTCOLOR.number("blue");
            case "cinza" -> 0x808080;
            case "preto" -> 0;
            default -> 0xffffff;
        };
    }
    static void tick(MinecraftClient mc) {
        int want = VANILLA_HURT;
        if (HURTCOLOR.active()) {
            int rgb=hitRgb();
            int tone=(rgb&255)<<16 | (rgb&0xff00) | (rgb>>16);
            // no shader do jogo, alfa menor = cor mais forte
            want = (int) (255 * (1 - HURTCOLOR.number("alpha") / 100f)) << 24 | tone;
        }
        if (want == hurt) return;
        var texture = ((OverlayTextureAccessor) mc.gameRenderer.getOverlayTexture()).peaceful$texture();
        var image = texture.getImage();
        if (image == null) return;
        for (int y = 0; y < 8; y++) for (int x = 0; x < 16; x++) image.setColor(x, y, want);
        texture.upload();
        hurt = want;
    }

    /** Chamado depois do mundo e antes do HUD. */
    public static void saturate(float delta) {
        var mc = MinecraftClient.getInstance();
        if (!SATURATION.active()) {
            if (saturation != null) { saturation.close(); saturation = null; }
            return;
        }
        try {
            int w = mc.getWindow().getFramebufferWidth(), h = mc.getWindow().getFramebufferHeight();
            if (saturation == null) {
                saturation = new PostEffectProcessor(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(),
                        Identifier.ofVanilla("shaders/post/peaceful_sat.json"));
                width = 0;
            }
            if (w != width || h != height) saturation.setupDimensions(width = w, height = h);
            saturation.setUniforms("Saturation", SATURATION.number("n") / 100f);
            saturation.render(delta);
            mc.getFramebuffer().beginWrite(false);
        } catch (Exception e) {
            System.err.println("Peaceful: saturação indisponível: " + e.getMessage());
            SATURATION.on = false;
        }
    }

    static void hitboxes(WorldRenderContext context) {
        var mc = MinecraftClient.getInstance();
        if (!HITBOX.active() || mc.world == null || context.consumers() == null) return;
        VertexConsumer buffer = context.consumers().getBuffer(RenderLayer.getDebugFilledBox());
        Vec3d camera = context.camera().getPos();
        float delta = context.tickCounter().getTickDelta(false);
        for (var e : mc.world.getEntities()) {
            boolean wanted = e instanceof PlayerEntity && HITBOX.is("players") || e instanceof MobEntity && HITBOX.is("mobs")
                    || e instanceof ItemEntity && HITBOX.is("items");
            if (!wanted || e.isInvisible() || e.squaredDistanceTo(camera) > 4096
                    || e == mc.player && mc.options.getPerspective().isFirstPerson()) continue;
            Vec3d move = e.getLerpedPos(delta).subtract(e.getPos()).subtract(camera);
            edges(context.matrixStack(), buffer, e.getBoundingBox().offset(move), HITBOX.number("thick") * .006, HITBOX.get("tone"));
        }
    }

    /** false = o contorno original não é desenhado. */
    static boolean blockOutline(WorldRenderContext context, WorldRenderContext.BlockOutlineContext block) {
        if (!BLOCKOUTLINE.active() || context.consumers() == null) return true;
        var pos = block.blockPos();
        var shape = block.blockState().getOutlineShape(context.world(), pos, ShapeContext.of(context.camera().getFocusedEntity()));
        VertexConsumer buffer = context.consumers().getBuffer(RenderLayer.getDebugFilledBox());
        Vec3d camera = context.camera().getPos();
        for (Box part : shape.getBoundingBoxes()) {
            Box box = part.offset(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z).expand(.002);
            if (BLOCKOUTLINE.is("fill")) fill(context.matrixStack(), buffer, box, shade(BLOCKOUTLINE.get("tone")), .22f);
            edges(context.matrixStack(), buffer, box, BLOCKOUTLINE.number("thick") * .006, BLOCKOUTLINE.get("tone"));
        }
        return false;
    }

    private static float shade(String tone) { return tone.equals("cinza") ? .55f : tone.equals("preto") ? 0 : 1; }

    private static void fill(MatrixStack m, VertexConsumer buffer, Box b, float c, float alpha) {
        int rgb=Theme.global()?Theme.rgb():Math.round(c*255)*0x010101;
        WorldRenderer.renderFilledBox(m, buffer, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, (rgb>>16&255)/255f, (rgb>>8&255)/255f, (rgb&255)/255f, alpha);
    }

    /** 12 arestas como barras finas, para a espessura funcionar em qualquer placa. */
    private static void edges(MatrixStack m, VertexConsumer buffer, Box b, double r, String tone) {
        float c = shade(tone);
        double[] xs = {b.minX, b.maxX}, ys = {b.minY, b.maxY}, zs = {b.minZ, b.maxZ};
        for (double y : ys) for (double z : zs) fill(m, buffer, new Box(b.minX - r, y - r, z - r, b.maxX + r, y + r, z + r), c, 1);
        for (double x : xs) for (double z : zs) fill(m, buffer, new Box(x - r, b.minY - r, z - r, x + r, b.maxY + r, z + r), c, 1);
        for (double x : xs) for (double y : ys) fill(m, buffer, new Box(x - r, y - r, b.minZ - r, x + r, y + r, b.maxZ + r), c, 1);
    }
}
