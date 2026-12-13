package pl.visualiti.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pl.visualiti.VisualitiState;

import java.util.function.Predicate;

/** Ukryte encje nie sa celowane (nie zaslaniaja celu i nie da sie ich uderzyc). */
@Mixin(ProjectileUtil.class)
public class ProjectileUtilMixin {
    @ModifyVariable(
            method = "raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private static Predicate<Entity> visualiti$skipHidden(Predicate<Entity> original) {
        return entity -> !VisualitiState.shouldHide(entity) && original.test(entity);
    }
}
