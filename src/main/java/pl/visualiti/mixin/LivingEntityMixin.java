package pl.visualiti.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visualiti.VisualitiState;

/** LivingEntity nadpisuje canHit(), wiec ukryte moby i gracze musza byc obsluzone tez tutaj. */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "canHit()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void visualiti$noTarget(CallbackInfoReturnable<Boolean> cir) {
        if (VisualitiState.shouldHide((Entity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
