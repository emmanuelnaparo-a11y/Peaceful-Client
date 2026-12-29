package peaceful.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Título claro no inventário escuro. As versões novas guardam a mesma cor com transparência cheia. */
@Mixin({net.minecraft.client.gui.screen.ingame.HandledScreen.class, net.minecraft.client.gui.screen.ingame.InventoryScreen.class,
        net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen.class})
abstract class RotuloMixin {
    @ModifyConstant(method = "drawForeground", constant = @Constant(intValue = 4210752), require = 0)
    private int peaceful$antigo(int cor) { return peaceful.Inventario.titulo(cor); }

    @ModifyConstant(method = "drawForeground", constant = @Constant(intValue = -12566464), require = 0)
    private int peaceful$novo(int cor) { return peaceful.Inventario.titulo(cor); }
}
