package peaceful.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Posição do painel do inventário, para a moldura do tema. */
@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
    @Accessor("focusedSlot") net.minecraft.screen.slot.Slot peaceful$slot();
    @Accessor("x") int peaceful$x();
    @Accessor("y") int peaceful$y();
    @Accessor("backgroundWidth") int peaceful$width();
    @Accessor("backgroundHeight") int peaceful$height();
}
