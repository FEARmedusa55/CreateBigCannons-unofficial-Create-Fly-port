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
}
