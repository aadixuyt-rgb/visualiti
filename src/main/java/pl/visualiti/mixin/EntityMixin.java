package pl.visualiti.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visualiti.VisualitiState;

/** Ukryte (w fokusie) encje nie odpychaja Cie i nie blokuja ruchu - mozna przez nie przejsc. */
@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "pushAwayFrom(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void visualiti$noPush(Entity other, CallbackInfo ci) {
        if (VisualitiState.shouldHide((Entity) (Object) this) || VisualitiState.shouldHide(other)) {
            ci.cancel();
        }
    }

    /** Crosshair i pociski pomijaja encje, dla ktorych canHit() == false. */
    @Inject(method = "canHit()Z", at = @At("HEAD"), cancellable = true)
    private void visualiti$noTarget(CallbackInfoReturnable<Boolean> cir) {
        if (VisualitiState.shouldHide((Entity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "collidesWith(Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void visualiti$noCollide(Entity other, CallbackInfoReturnable<Boolean> cir) {
        if (VisualitiState.shouldHide(other)) {
            cir.setReturnValue(false);
        }
    }
}
