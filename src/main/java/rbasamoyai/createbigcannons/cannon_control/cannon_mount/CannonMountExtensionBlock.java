package rbasamoyai.createbigcannons.cannon_control.cannon_mount;

import com.zurrtum.create.content.kinetics.base.DirectionalKineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/** A shaft piece for the side of a cannon mount that shows the mount's angles. */
public class CannonMountExtensionBlock extends DirectionalKineticBlock implements IBE<CannonMountExtensionBlockEntity> {
    public CannonMountExtensionBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == this.getRotationAxis(state);
    }

    @Override
    public Direction getPreferredFacing(BlockPlaceContext context) {
        for (Direction direction : Direction.values()) {
            if (context.getLevel().getBlockState(context.getClickedPos().relative(direction)).is(CBCBlocks.CANNON_MOUNT)) {
                return direction.getOpposite();
            }
        }
        return super.getPreferredFacing(context);
    }

    @Override
    public Class<CannonMountExtensionBlockEntity> getBlockEntityClass() {
        return CannonMountExtensionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CannonMountExtensionBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.CANNON_MOUNT_EXTENSION;
    }
}
