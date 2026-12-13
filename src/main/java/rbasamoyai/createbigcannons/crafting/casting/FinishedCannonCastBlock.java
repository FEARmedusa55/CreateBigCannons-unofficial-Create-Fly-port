package rbasamoyai.createbigcannons.crafting.casting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The sand left around a cooled casting. Knock it off with an empty hand. */
public class FinishedCannonCastBlock extends Block {
    public FinishedCannonCastBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            clear(level, pos, 2);
        }
        return InteractionResult.SUCCESS;
    }

    /** Takes away the sand of this layer that is joined to the block clicked. */
    private void clear(Level level, BlockPos pos, int reach) {
        level.destroyBlock(pos, false);
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-reach, 0, -reach), pos.offset(reach, 0, reach))) {
            if (level.getBlockState(near).is(this)) level.destroyBlock(near.immutable(), false);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level,
                                        net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return 15;
    }
}
