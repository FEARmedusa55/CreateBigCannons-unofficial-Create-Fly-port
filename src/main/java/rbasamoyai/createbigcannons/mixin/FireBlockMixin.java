package rbasamoyai.createbigcannons.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.IgnitablePropellant;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.PowderChargeBlock;

/** Propellant burns, and goes off when fire takes it. The odds depend on whether a cartridge is filled. */
@Mixin(FireBlock.class)
public class FireBlockMixin {
    @Inject(method = "getIgniteOdds(Lnet/minecraft/world/level/block/state/BlockState;)I", at = @At("HEAD"),
            cancellable = true)
    private void createbigcannons$igniteOdds(BlockState state, CallbackInfoReturnable<Integer> cir) {
        if (state.getBlock() instanceof PowderChargeBlock) cir.setReturnValue(30);
        else if (state.getBlock() instanceof BigCartridgeBlock) {
            cir.setReturnValue(state.getValue(BigCartridgeBlock.FILLED) ? 8 : 0);
        }
    }

    @Inject(method = "getBurnOdds(Lnet/minecraft/world/level/block/state/BlockState;)I", at = @At("HEAD"),
            cancellable = true)
    private void createbigcannons$burnOdds(BlockState state, CallbackInfoReturnable<Integer> cir) {
        if (state.getBlock() instanceof PowderChargeBlock) cir.setReturnValue(100);
        else if (state.getBlock() instanceof BigCartridgeBlock) {
            cir.setReturnValue(state.getValue(BigCartridgeBlock.FILLED) ? 30 : 0);
        }
    }

    // the second random roll is the first thing after fire has won the block, while it is still there
    @Inject(method = "checkBurnOut", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 1))
    private void createbigcannons$burnOut(Level level, BlockPos pos, int chance, RandomSource random, int age,
                                          CallbackInfo ci) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof IgnitablePropellant propellant) {
            propellant.prime(level, pos, state);
            level.removeBlock(pos, false);
            ci.cancel();
        }
    }
}
