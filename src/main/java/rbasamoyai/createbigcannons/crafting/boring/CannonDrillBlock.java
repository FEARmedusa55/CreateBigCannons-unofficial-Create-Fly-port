package rbasamoyai.createbigcannons.crafting.boring;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllShapes;
import com.zurrtum.create.catnip.math.VoxelShaper;
import com.zurrtum.create.content.contraptions.piston.MechanicalPistonBlock;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/** A piston that drives a drill bit, on extension poles, into a cannon spinning on a mechanical bearing. */
public class CannonDrillBlock extends DirectionalAxisKineticBlock implements IBE<CannonDrillBlockEntity> {

    public static final EnumProperty<MechanicalPistonBlock.PistonState> STATE = MechanicalPistonBlock.STATE;

    private final VoxelShaper shapesRetracted = new AllShapes.Builder(Block.box(5, 16, 5, 11, 22, 11)).forDirectional();

    public CannonDrillBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(STATE, MechanicalPistonBlock.PistonState.RETRACTED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STATE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape base = AllShapes.MECHANICAL_PISTON_EXTENDED.get(state.getValue(FACING));
        return state.getValue(STATE) == MechanicalPistonBlock.PistonState.RETRACTED
                ? Shapes.or(base, this.shapesRetracted.get(state.getValue(FACING))) : base;
    }

    @Override
    public Class<CannonDrillBlockEntity> getBlockEntityClass() {
        return CannonDrillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CannonDrillBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.CANNON_DRILL;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        destroyExtensionPoles(level, pos, state, !player.isCreative(), CBCBlocks.CANNON_DRILL_BIT);
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** Takes the poles and drill bit with it, like a mechanical piston. */
    public static void destroyExtensionPoles(Level level, BlockPos pos, BlockState state, boolean dropBlocks,
                                             Block headBlock) {
        Direction direction = state.getValue(FACING);
        BlockPos head = null;

        for (int offset = 1; offset < CBCDefaults.MAX_DRILL_LENGTH; offset++) {
            BlockPos current = pos.relative(direction, offset);
            BlockState block = level.getBlockState(current);
            if (isPole(block, direction)) continue;
            if (block.is(headBlock) && block.getValue(BlockStateProperties.FACING) == direction) {
                head = current;
            }
            break;
        }

        if (head != null) {
            for (int offset = 1; offset <= pos.distManhattan(head); offset++) {
                level.destroyBlock(pos.relative(direction, offset), dropBlocks);
            }
        }

        for (int offset = 1; offset < CBCDefaults.MAX_DRILL_LENGTH; offset++) {
            BlockPos current = pos.relative(direction.getOpposite(), offset);
            if (!isPole(level.getBlockState(current), direction)) break;
            level.destroyBlock(current, dropBlocks);
        }
    }

    public static boolean isPole(BlockState state, Direction direction) {
        return state.is(AllBlocks.PISTON_EXTENSION_POLE)
                && state.getValue(BlockStateProperties.FACING).getAxis() == direction.getAxis();
    }
}
