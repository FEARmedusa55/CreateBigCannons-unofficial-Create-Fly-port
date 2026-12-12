package rbasamoyai.createbigcannons.cannon_loading;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllShapes;
import com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/** A piston without a head of its own: extension poles with a ram or worm head on the end. */
public class CannonLoaderBlock extends DirectionalAxisKineticBlock implements IBE<CannonLoaderBlockEntity> {

    public static final BooleanProperty MOVING = BooleanProperty.create("moving");

    public CannonLoaderBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(MOVING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MOVING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.MECHANICAL_PISTON_EXTENDED.get(state.getValue(FACING));
    }

    @Override
    public Class<CannonLoaderBlockEntity> getBlockEntityClass() {
        return CannonLoaderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CannonLoaderBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.CANNON_LOADER;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        destroyExtensionPoles(level, pos, state, !player.isCreative());
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** Takes the poles and head with it, like a mechanical piston, looking inside cannons for them. */
    public static void destroyExtensionPoles(Level level, BlockPos pos, BlockState state, boolean dropBlocks) {
        Direction direction = state.getValue(FACING);
        BlockPos head = null;

        for (int offset = 1; offset < CBCDefaults.MAX_LOADER_LENGTH; offset++) {
            BlockPos current = pos.relative(direction, offset);
            BlockState block = CannonContents.innerState(level, level.getBlockState(current), current, direction);
            if (isPole(block, direction)) continue;
            if (isLoaderHead(block) && block.getValue(BlockStateProperties.FACING) == direction) head = current;
            break;
        }

        if (head != null) {
            for (int offset = 1; offset <= pos.distManhattan(head); offset++) {
                remove(level, pos.relative(direction, offset), dropBlocks);
            }
        }

        for (int offset = 1; offset < CBCDefaults.MAX_LOADER_LENGTH; offset++) {
            BlockPos current = pos.relative(direction.getOpposite(), offset);
            BlockState block = CannonContents.innerState(level, level.getBlockState(current), current, direction);
            if (!isPole(block, direction)) break;
            remove(level, current, dropBlocks);
        }
    }

    private static void remove(Level level, BlockPos pos, boolean drops) {
        if (!CannonContents.removeContents(level, pos, drops)) level.destroyBlock(pos, drops);
    }

    private static boolean isPole(BlockState state, Direction direction) {
        return state.is(AllBlocks.PISTON_EXTENSION_POLE)
                && state.getValue(BlockStateProperties.FACING).getAxis() == direction.getAxis();
    }

    public static boolean isLoaderHead(BlockState state) {
        return state.is(CBCBlocks.RAM_HEAD) || state.is(CBCBlocks.WORM_HEAD);
    }
}
