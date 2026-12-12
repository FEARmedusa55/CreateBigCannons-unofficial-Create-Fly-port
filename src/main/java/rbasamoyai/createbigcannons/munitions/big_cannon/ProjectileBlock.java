package rbasamoyai.createbigcannons.munitions.big_cannon;

import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import java.util.function.Supplier;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.catnip.math.VoxelShaper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;

/** A one-block projectile. Tracer tips are not ported yet. */
public class ProjectileBlock extends DirectionalBlock
        implements BigCannonMunitionBlock, SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private final VoxelShaper shapes = new AllShapes.Builder(Block.box(3, 0, 3, 13, 16, 13)).forDirectional();
    private final Supplier<EntityType<? extends AbstractBigCannonProjectile>> entityType;

    public ProjectileBlock(Properties properties, Supplier<EntityType<? extends AbstractBigCannonProjectile>> entityType) {
        super(properties);
        this.entityType = entityType;
        this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.UP).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    /** Placed against a cannon's mouth, the nose points out of it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Player player = context.getPlayer();
        Direction facing = context.getClickedFace();
        BlockState clicked = context.getLevel().getBlockState(context.getClickedPos().relative(facing.getOpposite()));
        if (clicked.getBlock() instanceof BigCannonBlock cannon && cannon.getFacing(clicked).getAxis() == facing.getAxis()
                && (player == null || !player.isShiftKeyDown())) {
            facing = facing.getOpposite();
        }
        boolean inWater = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState().setValue(FACING, facing).setValue(WATERLOGGED, inWater);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state.getValue(FACING));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    /** The projectile for this block as it sits loaded in a cannon. */
    public AbstractBigCannonProjectile createProjectile(Level level, StructureBlockInfo loaded) {
        return this.entityType.get().create(level, EntitySpawnReason.TRIGGERED);
    }

    @Override
    public boolean canBeLoaded(BlockState state, Direction.Axis facing) {
        return state.getValue(FACING).getAxis() == facing;
    }

    @Override
    public BlockState onCannonRotate(BlockState oldState, Direction.Axis rotationAxis, Rotation rotation) {
        Direction facing = oldState.getValue(FACING);
        for (int i = 0; i < rotation.ordinal(); ++i) facing = facing.getClockWise(rotationAxis);
        return oldState.setValue(FACING, facing);
    }

    @Override
    public StructureBlockInfo getHandloadingInfo(ItemStack stack, BlockPos localPos, Direction cannonOrientation,
                                                 HolderLookup.Provider registries) {
        return new StructureBlockInfo(localPos, this.defaultBlockState().setValue(FACING, cannonOrientation), null);
    }

    @Override
    public ItemStack getExtractedItem(StructureBlockInfo info, HolderLookup.Provider registries) {
        return new ItemStack(this);
    }
}
