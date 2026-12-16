package rbasamoyai.createbigcannons.crafting.boring;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.catnip.math.VoxelShaper;
import com.zurrtum.create.content.contraptions.piston.MechanicalPistonBlock;
import com.zurrtum.create.foundation.block.WrenchableDirectionalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/** The drill's head when it has been pushed out. It has no item of its own: it is part of the drill. */
public class DrillBitBlock extends WrenchableDirectionalBlock implements SimpleWaterloggedBlock {

    private final VoxelShaper shapes = new AllShapes.Builder(
            Shapes.or(Block.box(6, 0, 6, 10, 16, 10), Block.box(5, 16, 5, 11, 22, 11))).forDirectional();

    public DrillBitBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.WATERLOGGED);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(CBCBlocks.CANNON_DRILL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state.getValue(FACING));
    }

    protected boolean isMover(BlockState state) {
        return state.is(CBCBlocks.CANNON_DRILL);
    }

    protected BlockState retractedMover(BlockState mover) {
        return mover.setValue(CannonDrillBlock.STATE, MechanicalPistonBlock.PistonState.RETRACTED);
    }

    /** Breaking the bit takes the poles back to the drill and retracts it. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        Direction direction = state.getValue(FACING);
        BlockPos base = null;
        for (int offset = 1; offset < CBCDefaults.MAX_DRILL_LENGTH; offset++) {
            BlockPos current = pos.relative(direction.getOpposite(), offset);
            BlockState block = level.getBlockState(current);
            if (CannonDrillBlock.isPole(block, direction)) continue;
            if (this.isMover(block) && block.getValue(CannonDrillBlock.FACING) == direction) base = current;
            break;
        }
        if (base != null) {
            for (int offset = 1; offset < base.distManhattan(pos); offset++) {
                level.destroyBlock(base.relative(direction, offset), !player.isCreative());
            }
            level.setBlockAndUpdate(base, this.retractedMover(level.getBlockState(base)));
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState().setValue(FACING, context.getClickedFace())
                .setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighbourPos, BlockState neighbourState,
                                     RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return state;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
