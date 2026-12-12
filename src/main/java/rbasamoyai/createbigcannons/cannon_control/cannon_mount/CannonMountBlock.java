package rbasamoyai.createbigcannons.cannon_control.cannon_mount;

import com.zurrtum.create.content.kinetics.base.KineticBlock;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

/**
 * Holds a cannon two blocks above (or below) itself. Redstone behind assembles it, the side shafts
 * pitch it and the shaft underneath turns it.
 */
public class CannonMountBlock extends KineticBlock implements IBE<CannonMountBlockEntity> {
    public static final EnumProperty<Direction> HORIZONTAL_FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ASSEMBLY_POWERED = BooleanProperty.create("assembly_powered");
    public static final BooleanProperty FIRE_POWERED = BooleanProperty.create("fire_powered");
    public static final EnumProperty<Direction> VERTICAL_DIRECTION = BlockStateProperties.VERTICAL_DIRECTION;

    public CannonMountBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(HORIZONTAL_FACING, Direction.NORTH)
                .setValue(ASSEMBLY_POWERED, false)
                .setValue(FIRE_POWERED, false)
                .setValue(VERTICAL_DIRECTION, Direction.DOWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HORIZONTAL_FACING, ASSEMBLY_POWERED, FIRE_POWERED, VERTICAL_DIRECTION);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(HORIZONTAL_FACING, context.getHorizontalDirection())
                .setValue(VERTICAL_DIRECTION, context.getNearestLookingVerticalDirection());
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == this.getRotationAxis(state) || face == state.getValue(VERTICAL_DIRECTION);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HORIZONTAL_FACING, rotation.rotate(state.getValue(HORIZONTAL_FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(HORIZONTAL_FACING, mirror.mirror(state.getValue(HORIZONTAL_FACING)));
    }

    @Override
    public Class<CannonMountBlockEntity> getBlockEntityClass() {
        return CannonMountBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CannonMountBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.CANNON_MOUNT;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide() && !level.getBlockTicks().willTickThisTick(pos, this)) {
            level.scheduleTick(pos, this, 0);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean prevAssemblyPowered = state.getValue(ASSEMBLY_POWERED);
        boolean prevFirePowered = state.getValue(FIRE_POWERED);
        Direction facing = state.getValue(HORIZONTAL_FACING);
        Direction behind = facing.getOpposite();
        boolean assemblyPowered = level.getSignal(pos.relative(behind), behind) > 0;
        boolean firePowered = level.getSignal(pos.relative(facing), facing) > 0;
        this.withBlockEntityDo(level, pos,
                mount -> mount.onRedstoneUpdate(assemblyPowered, prevAssemblyPowered, firePowered, prevFirePowered));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        // as the super method does, but for the inner block entities
        if (level.getBlockEntity(pos) instanceof CannonMountBlockEntity mount) {
            for (KineticBlockEntity inner : mount.getAllKineticBlockEntities()) {
                inner.preventSpeedUpdate = 0;
                if (oldState.getBlock() == state.getBlock() && state.hasBlockEntity() == oldState.hasBlockEntity()
                        && this.areStatesKineticallyEquivalent(oldState, state)) {
                    inner.preventSpeedUpdate = 2;
                }
            }
        }
    }

    @Override
    public void updateIndirectNeighbourShapes(BlockState state, LevelAccessor level, BlockPos pos, int flags, int count) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CannonMountBlockEntity mount) {
            mount.tryUpdatingSpeed();
        }
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        InteractionResult result = super.onWrenched(state, context);
        if (!context.getLevel().isClientSide() && result.consumesAction()
                && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof CannonMountBlockEntity mount) {
            mount.disassemble();
        }
        return result;
    }

    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        BlockState newState = super.getRotatedBlockState(originalState, targetedFace);
        if (newState != originalState) return newState;
        return targetedFace.getAxis().isHorizontal() ? originalState.cycle(VERTICAL_DIRECTION) : originalState;
    }
}
