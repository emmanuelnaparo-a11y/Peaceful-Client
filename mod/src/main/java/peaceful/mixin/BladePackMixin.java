package peaceful.mixin;

import net.minecraft.resource.LifecycledResourceManagerImpl;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import peaceful.BladeResources;
import java.util.*;
import java.util.function.Predicate;

@Mixin(LifecycledResourceManagerImpl.class)
abstract class BladePackMixin {
    @Inject(method="getResource",at=@At("RETURN"),cancellable=true)
    private void peaceful$blade(Identifier id,CallbackInfoReturnable<Optional<Resource>> ci){
        if(!BladeResources.sword(id))return;
        var old=ci.getReturnValue();
        if(old.isEmpty())return;
        Resource next=BladeResources.convert((ResourceManager)(Object)this,id,old.get());
        if(next!=old.get())ci.setReturnValue(Optional.of(next));
    }
    @Inject(method="findResources",at=@At("RETURN"),cancellable=true)
    private void peaceful$blades(String root,Predicate<Identifier> filter,CallbackInfoReturnable<Map<Identifier,Resource>> ci){
        if(!root.equals("models")&&!root.equals("models/item"))return;
        var old=ci.getReturnValue();
        var next=BladeResources.adaptAll((ResourceManager)(Object)this,old);
        if(next!=old)ci.setReturnValue(next);
    }
}
