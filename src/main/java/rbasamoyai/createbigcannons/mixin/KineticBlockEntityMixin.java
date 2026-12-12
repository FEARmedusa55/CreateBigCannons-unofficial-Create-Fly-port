package rbasamoyai.createbigcannons.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.zurrtum.create.content.kinetics.base.KineticBlock;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rbasamoyai.createbigcannons.base.multiple_kinetic_interface.HasMultipleKineticInterfaces;

@Mixin(KineticBlockEntity.class)
public abstract class KineticBlockEntityMixin {
    @Shadow public BlockPos source;

    @ModifyExpressionValue(method = "validateKinetics", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity createbigcannons$validateKinetics(BlockEntity original) {
        return HasMultipleKineticInterfaces.replaceGetBlockEntity(original,
                ((BlockEntity) (Object) this).getBlockPos().subtract(this.source));
    }

    @ModifyExpressionValue(method = "setSource", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity createbigcannons$setSource(BlockEntity original) {
        return HasMultipleKineticInterfaces.replaceGetBlockEntity(original,
                ((BlockEntity) (Object) this).getBlockPos().subtract(this.source));
    }

    /** Takes the inner block entities out of their networks before the shafts of the block move. */
    @Inject(method = "switchToBlockState", at = @At("HEAD"))
    private static void createbigcannons$switchToBlockState(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof HasMultipleKineticInterfaces multiple)
                || !(state.getBlock() instanceof KineticBlock)) return;
        BlockState current = level.getBlockState(pos);
        if (current == state) return;
        for (KineticBlockEntity inner : multiple.getAllKineticBlockEntities()) {
            if (inner.hasNetwork()) inner.getOrCreateNetwork().remove(inner);
            inner.detachKinetics();
            inner.removeSource();
        }
    }
}
