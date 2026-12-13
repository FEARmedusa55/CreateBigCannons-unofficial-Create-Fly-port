package rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount;

import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlock;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

/** Holds a cannon right against its face at a set angle. No shafts: one side assembles, the other fires. */
public class FixedCannonMountBlock extends DirectionalBlock implements IBE<FixedCannonMountBlockEntity>, IWrenchable {
    public static final BooleanProperty ASSEMBLY_POWERED = CannonMountBlock.ASSEMBLY_POWERED;
    public static final BooleanProperty FIRE_POWERED = CannonMountBlock.FIRE_POWERED;
    public static final EnumProperty<Direction> ROTATION = EnumProperty.create("rotation", Direction.class,
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);

    public FixedCannonMountBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ROTATION, Direction.NORTH)
                .setValue(ASSEMBLY_POWERED, false)
                .setValue(FIRE_POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ROTATION, ASSEMBLY_POWERED, FIRE_POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction look = context.getNearestLookingDirection();
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        BlockState state = this.defaultBlockState().setValue(FACING, sneaking ? look : look.getOpposite());
        if (look.getAxis().isVertical()) {
            Direction facing = context.getHorizontalDirection();
            state = state.setValue(ROTATION, look == Direction.UP ? facing : facing.getOpposite());
        }
        return state;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide() && !level.getBlockTicks().willTickThisTick(pos, this)) {
            level.scheduleTick(pos, this, 0);
        }
    }

    public Direction getAssemblyFace(BlockState state) {
        Direction facing = state.getValue(FACING);
        Direction rotation = state.getValue(ROTATION);
        if (facing.getAxis().isVertical()) {
            return facing == Direction.UP || rotation.getAxis() == Direction.Axis.X ? rotation : rotation.getOpposite();
        }
        Direction first = rotation.getAxis() == Direction.Axis.X ? rotation : rotation.getClockWise(Direction.Axis.X);
        if (first.getAxis().isVertical()) return first;
        Direction turned = first;
        for (int i = 0; i < facing.get2DDataValue(); ++i) turned = turned.getCounterClockWise();
        return facing.getAxis() == Direction.Axis.Z && rotation.getAxis() == Direction.Axis.X ? turned.getOpposite() : turned;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction assembly = this.getAssemblyFace(state);
        Direction firing = assembly.getOpposite();
        boolean assemblyPowered = level.getSignal(pos.relative(assembly), assembly) > 0;
        boolean firePowered = level.getSignal(pos.relative(firing), firing) > 0;
        this.withBlockEntityDo(level, pos, mount -> mount.onRedstoneUpdate(assemblyPowered,
                state.getValue(ASSEMBLY_POWERED), firePowered, state.getValue(FIRE_POWERED)));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.getValue(FACING).getAxis().isVertical()
                ? state.setValue(ROTATION, rotation.rotate(state.getValue(ROTATION)))
                : state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.getValue(FACING).getAxis().isVertical()
                ? state.setValue(ROTATION, mirror.mirror(state.getValue(ROTATION)))
                : state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    public BlockState getRotatedBlockState(BlockState state, Direction targetedFace) {
        Direction facing = state.getValue(FACING);
        if (targetedFace.getAxis() == facing.getAxis()) {
            return state.setValue(ROTATION, state.getValue(ROTATION).getClockWise());
        }
        Direction turned = facing.getClockWise(targetedFace.getAxis());
        BlockState result = state.setValue(FACING, turned);
        if (targetedFace.getAxis() == Direction.Axis.X && (facing == Direction.DOWN || turned == Direction.UP)) {
            result = result.setValue(ROTATION, result.getValue(ROTATION).getOpposite());
        }
        if (targetedFace.getAxis() == Direction.Axis.Z) {
            result = result.setValue(ROTATION, result.getValue(ROTATION).getCounterClockWise());
        }
        return result;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        InteractionResult result = IWrenchable.super.onWrenched(state, context);
        if (!context.getLevel().isClientSide() && result.consumesAction()
                && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FixedCannonMountBlockEntity mount) {
            mount.disassemble();
        }
        return result;
    }

    @Override
    public Class<FixedCannonMountBlockEntity> getBlockEntityClass() {
        return FixedCannonMountBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FixedCannonMountBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.FIXED_CANNON_MOUNT;
    }
}
