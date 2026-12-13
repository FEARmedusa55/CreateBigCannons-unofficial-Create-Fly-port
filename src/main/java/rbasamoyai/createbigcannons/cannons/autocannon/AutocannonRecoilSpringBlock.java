package rbasamoyai.createbigcannons.cannons.autocannon;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

/** Goes right in front of the breech. Its moving barrel is not animated yet. */
public class AutocannonRecoilSpringBlock extends AutocannonBaseBlock implements IBE<AutocannonBlockEntity> {
    public AutocannonRecoilSpringBlock(Properties properties, AutocannonMaterial material) {
        super(properties, material);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.SIX_VOXEL_POLE.get(state.getValue(FACING).getAxis());
    }

    @Override
    public Class<AutocannonBlockEntity> getBlockEntityClass() {
        return AutocannonBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AutocannonBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.AUTOCANNON;
    }
}
