package peaceful.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import peaceful.Guarda;

/** 1.21.4: a arma do guarda-roupa entra pelo componente item_model de uma cópia, só no desenho. */
@Mixin(ItemModelManager.class)
abstract class ItemRendererMixin {
    @ModifyVariable(method = "update(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;I)V",
            at = @At("HEAD"), argsOnly = true)
    private ItemStack peaceful$weapon(ItemStack stack, ItemRenderState state, ItemStack original, ModelTransformationMode mode,
                                      World world, LivingEntity entity, int seed) {
        // só os seus itens: os dos outros jogadores ficam como são
        if (entity != null && entity != MinecraftClient.getInstance().player) return stack;
        return Guarda.skin(stack);
    }
}
