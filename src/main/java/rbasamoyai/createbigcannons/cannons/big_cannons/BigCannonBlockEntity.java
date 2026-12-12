package rbasamoyai.createbigcannons.cannons.big_cannons;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class BigCannonBlockEntity extends SmartBlockEntity implements IBigCannonBlockEntity {
    private BigCannonBehavior cannonBehavior;

    public BigCannonBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(this.cannonBehavior = new BigCannonBehavior(this, this::canLoadBlock));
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
