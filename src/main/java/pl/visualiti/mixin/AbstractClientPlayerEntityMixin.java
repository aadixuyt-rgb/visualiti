package pl.visualiti.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visualiti.VisualitiState;

/**
 * Ukryty gracz jest dla gry "spectatorem": nie jest celowany, nie zaslania celu
 * i nie odpycha (tak samo jak w oryginalnym BK-PlayerVisibility).
 */
@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {
    @Inject(method = "isSpectator()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void visualiti$hiddenIsSpectator(CallbackInfoReturnable<Boolean> cir) {
        if (VisualitiState.shouldHide((Entity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
