package rbasamoyai.createbigcannons.crafting.casting;

import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

/** The sand around the space the metal is poured into. */
public class CannonCastBlock extends Block implements IBE<CannonCastBlockEntity> {
    public CannonCastBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<CannonCastBlockEntity> getBlockEntityClass() {
        return CannonCastBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CannonCastBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.CANNON_CAST;
    }

    @Override
    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState state) {
        return true;
    }

    /** 0 to 14 by how full the column is. A finished cast gives 15. */
    @Override
    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level,
                                        net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return level.getBlockEntity(pos) instanceof CannonCastBlockEntity cast
                ? (int) (Math.min(cast.fillFraction(), 1) * 14) : 0;
    }
}
