package rbasamoyai.createbigcannons.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.kinetics.KineticNetwork;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import rbasamoyai.createbigcannons.base.multiple_kinetic_interface.HasMultipleKineticInterfaces;

/** Stops a network from dropping inner block entities, which are not the one the level holds at their position. */
@Mixin(KineticNetwork.class)
public class KineticNetworkMixin {
    @ModifyExpressionValue(method = {"calculateCapacity", "calculateStress"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity createbigcannons$keepInner(BlockEntity original, @Local KineticBlockEntity member) {
        return original instanceof HasMultipleKineticInterfaces multiple
                && multiple.getAllKineticBlockEntities().contains(member) ? member : original;
    }
}
