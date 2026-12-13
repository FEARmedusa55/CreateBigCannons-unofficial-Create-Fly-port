package rbasamoyai.createbigcannons.crafting.boring;

import com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

/** Bores the unbored cannon parts in line with its face. */
public class CannonDrillBlock extends DirectionalAxisKineticBlock implements IBE<CannonDrillBlockEntity> {
    public CannonDrillBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<CannonDrillBlockEntity> getBlockEntityClass() {
        return CannonDrillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CannonDrillBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.CANNON_DRILL;
    }
}
