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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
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

/** A one-block projectile, which can carry a tracer tip. */
public class ProjectileBlock extends DirectionalBlock
        implements BigCannonMunitionBlock, SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty TRACER = BooleanProperty.create("tracer");

    private final VoxelShaper shapes = new AllShapes.Builder(Block.box(3, 0, 3, 13, 16, 13)).forDirectional();
    private final Supplier<EntityType<? extends AbstractBigCannonProjectile>> entityType;

    public ProjectileBlock(Properties properties, Supplier<EntityType<? extends AbstractBigCannonProjectile>> entityType) {
        super(properties);
        this.entityType = entityType;
        this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.UP).setValue(WATERLOGGED, false)
                .setValue(TRACER, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED, TRACER);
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
        return this.defaultBlockState().setValue(FACING, facing).setValue(WATERLOGGED, inWater)
                .setValue(TRACER, context.getItemInHand().getOrDefault(CBCDataComponents.TRACER, false));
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
        AbstractBigCannonProjectile projectile = this.entityType.get().create(level, EntitySpawnReason.TRIGGERED);
        projectile.setTracer(loaded.state().getValue(TRACER));
        return projectile;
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
        return new StructureBlockInfo(localPos, this.defaultBlockState().setValue(FACING, cannonOrientation)
                .setValue(TRACER, stack.getOrDefault(CBCDataComponents.TRACER, false)), null);
    }

    @Override
    public ItemStack getExtractedItem(StructureBlockInfo info, HolderLookup.Provider registries) {
        ItemStack stack = new ItemStack(this);
        if (info.state().getValue(TRACER)) stack.set(CBCDataComponents.TRACER, true);
        return stack;
    }

    /** A tracer tip goes onto a placed round. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(TRACER) || !stack.is(tracerTip())) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(TRACER, true), Block.UPDATE_ALL);
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.NEUTRAL, 1, 1);
        }
        return InteractionResult.SUCCESS;
    }

    public static Item tracerTip() {
        return BuiltInRegistries.ITEM.getValue(CreateBigCannons.resource("tracer_tip"));
    }
}
