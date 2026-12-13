package rbasamoyai.createbigcannons.cannon_control.cannon_mount;

import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class CannonMountExtensionBlockEntity extends KineticBlockEntity implements ExtendsCannonMount {
    public CannonMountExtensionBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON_MOUNT_EXTENSION, pos, state);
    }

    @Override
    public @Nullable CannonMountBlockEntity getCannonMount() {
        if (this.level == null) return null;
        Direction facing = this.getBlockState().getValue(CannonMountExtensionBlock.FACING);
        return this.level.getBlockEntity(this.worldPosition.relative(facing)) instanceof CannonMountBlockEntity mount ? mount : null;
    }
}
