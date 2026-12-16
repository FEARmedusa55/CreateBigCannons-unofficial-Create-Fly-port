package rbasamoyai.createbigcannons.crafting.builtup;

import com.zurrtum.create.AllShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.crafting.boring.DrillBitBlock;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/** The builder's head when it has been pushed out. It has no item of its own: it is part of the builder. */
public class CannonBuilderHeadBlock extends DrillBitBlock {

    public static final BooleanProperty ATTACHED = BooleanProperty.create("attached");

    public CannonBuilderHeadBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ATTACHED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ATTACHED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.MECHANICAL_PISTON_HEAD.get(state.getValue(FACING));
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(CBCBlocks.CANNON_BUILDER);
    }

    @Override
    protected boolean isMover(BlockState state) {
        return state.is(CBCBlocks.CANNON_BUILDER);
    }

    @Override
    protected BlockState retractedMover(BlockState mover) {
        return mover.setValue(CannonBuilderBlock.STATE, CannonBuilderBlock.BuilderState.UNACTIVATED);
    }
}
