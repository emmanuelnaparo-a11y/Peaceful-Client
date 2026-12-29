package peaceful.mixin;

import com.google.gson.JsonObject;
import net.minecraft.util.JsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O 1.21.1 só aceita rotações de 22,5 em 22,5 graus; as armas usam ângulos livres. */
@Mixin(targets = "net.minecraft.client.render.model.json.ModelElement$Deserializer")
abstract class ModelElementMixin {
    @Inject(method = "deserializeRotationAngle", at = @At("HEAD"), cancellable = true)
    private void peaceful$anyAngle(JsonObject json, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(JsonHelper.getFloat(json, "angle"));
    }
}
