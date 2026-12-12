package rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class BigCannonEndBlockEntity extends SmartBlockEntity implements IBigCannonBlockEntity {
    private BigCannonBehavior cannonBehavior;

    public BigCannonEndBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON_END, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(this.cannonBehavior = new BigCannonBehavior(this, this::canLoadBlock));
    }

    /** Loaded from the barrel side only. */
    @Override
    public boolean canLoadBlock(StructureBlockInfo info) {
        return false;
    }

    @Override
    public BigCannonBehavior cannonBehavior() {
        return this.cannonBehavior;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && state.getBlock() instanceof BigCannonBlock cannon) {
            cannon.onRemoveCannon(state, this.level, pos);
        }
        super.preRemoveSideEffects(pos, state);
    }
}
