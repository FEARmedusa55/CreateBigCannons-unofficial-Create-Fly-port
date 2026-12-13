package rbasamoyai.createbigcannons.cannon_control.cannon_mount;

import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class YawControllerBlockEntity extends KineticBlockEntity implements ExtendsCannonMount {
    public YawControllerBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.YAW_CONTROLLER, pos, state);
    }

    @Override
    public @Nullable CannonMountBlockEntity getCannonMount() {
        return this.level != null && this.level.getBlockEntity(this.worldPosition.above()) instanceof CannonMountBlockEntity mount ? mount : null;
    }
}
