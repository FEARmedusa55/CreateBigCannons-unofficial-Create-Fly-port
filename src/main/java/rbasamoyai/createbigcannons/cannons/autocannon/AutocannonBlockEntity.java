package rbasamoyai.createbigcannons.cannons.autocannon;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class AutocannonBlockEntity extends SmartBlockEntity {
    private AutocannonBehavior cannonBehavior;

    public AutocannonBlockEntity(BlockPos pos, BlockState state) {
        this(CBCBlockEntities.AUTOCANNON, pos, state);
    }

    protected AutocannonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(this.cannonBehavior = new AutocannonBehavior(this));
    }

    public AutocannonBehavior cannonBehavior() {
        return this.cannonBehavior;
    }

    /** What falls out when the part is broken. */
    public List<ItemStack> contents() {
        List<ItemStack> list = new ArrayList<>();
        if (!this.cannonBehavior.stuck().isEmpty()) list.add(this.cannonBehavior.stuck().copy());
        return list;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null) AutocannonBaseBlock.disconnect(this.level, pos, state);
        super.preRemoveSideEffects(pos, state);
    }
}
