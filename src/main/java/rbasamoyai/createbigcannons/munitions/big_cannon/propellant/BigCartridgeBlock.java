package rbasamoyai.createbigcannons.munitions.big_cannon.propellant;

import java.util.function.BiConsumer;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.catnip.math.VoxelShaper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;

/**
 * A big cannon propellant bag that holds up to four levels of nitropowder. One bag counts for as many powder charges as it
 * holds levels, takes up one section, and stays in the cannon, empty, when it is fired. Outside a cannon it can be
 * set off like TNT, with a bigger blast the fuller it is.
 */
public class BigCartridgeBlock extends DirectionalBlock implements BigCannonMunitionBlock, EntityBlock, IgnitablePropellant {
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    public static final BooleanProperty DAMP = PowderChargeBlock.DAMP;

    private final VoxelShaper shapes = new AllShapes.Builder(Block.box(3, 0, 3, 13, 16, 13)).forDirectional();

    public BigCartridgeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.UP)
                .setValue(FILLED, false).setValue(DAMP, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FILLED, DAMP);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BigCartridgeBlockEntity(pos, state);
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

    /** Placed against a cannon's mouth, the base points out of it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Player player = context.getPlayer();
        Direction facing = context.getClickedFace();
        boolean sneaking = player != null && player.isShiftKeyDown();
        BlockState clicked = context.getLevel().getBlockState(context.getClickedPos().relative(facing.getOpposite()));
        if (!sneaking && (clicked.getBlock() instanceof BigCannonBlock cannon
                && cannon.getFacing(clicked).getAxis() == facing.getAxis()
                || clicked.getBlock() instanceof ProjectileBlock
                && clicked.getValue(ProjectileBlock.FACING).getAxis() == facing.getAxis())) {
            facing = facing.getOpposite();
        }
        ItemStack stack = context.getItemInHand();
        boolean inWater = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        boolean damp = (inWater || stack.getOrDefault(CBCDataComponents.DAMP, false))
                && !context.getLevel().environmentAttributes().getValue(
                        net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES, context.getClickedPos());
        return this.defaultBlockState().setValue(FACING, facing)
                .setValue(FILLED, BigCartridgeBlockItem.getPower(stack) > 0).setValue(DAMP, damp);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(DAMP);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(DAMP)) level.setBlock(pos, state.setValue(DAMP, false), 3);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!IgnitablePropellant.isIgniter(stack) || this.doesntIgnite(state)
                || !state.getValue(FILLED)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        this.light(stack, state, level, pos, player, hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        this.hitByProjectile(level, state, hit.getBlockPos(), projectile);
    }

    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion,
                                  BiConsumer<ItemStack, BlockPos> drops) {
        this.caughtInExplosion(state, level, pos, explosion);
        super.onExplosionHit(state, level, pos, explosion, drops);
    }

    @Override
    public float explosionPower(Level level, BlockPos pos, BlockState state) {
        BigCartridgeBlockEntity cartridge = at(level, pos);
        return cartridge == null ? 0 : CBCDefaults.BIG_CARTRIDGE_EXPLOSION_POWER * cartridge.getPower();
    }

    /** How full the bag is, as data from a block in a cannon. */
    public static int powerOf(StructureBlockInfo data) {
        return data.nbt() == null ? 0 : data.nbt().getIntOr("Power", 0);
    }

    public float powerMultiplier(BlockState state) {
        return state.getValue(DAMP) ? CBCDefaults.DAMP_STRENGTH_DEBUFF : 1;
    }

    /** A damp bag does not catch, and an empty one has nothing to burn. */
    public boolean canBeIgnited(StructureBlockInfo data, Direction dir) {
        // the original also wants the base toward the breech; here it fires whichever way a loader or hand left it
        return !data.state().getValue(DAMP) && data.state().getValue(FACING).getAxis() == dir.getAxis() && powerOf(data) > 0;
    }

    /** What is left in the cannon once the bag has gone off. */
    public static StructureBlockInfo spent(StructureBlockInfo data) {
        return new StructureBlockInfo(data.pos(), data.state().setValue(FILLED, false), new CompoundTag());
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
        int power = BigCartridgeBlockItem.getPower(stack);
        BlockState state = this.defaultBlockState().setValue(FACING, cannonOrientation)
                .setValue(FILLED, power > 0).setValue(DAMP, stack.getOrDefault(CBCDataComponents.DAMP, false));
        CompoundTag data = new CompoundTag();
        data.putInt("Power", power);
        return new StructureBlockInfo(localPos, state, data);
    }

    @Override
    public ItemStack getExtractedItem(StructureBlockInfo info, HolderLookup.Provider registries) {
        ItemStack stack = BigCartridgeBlockItem.withPower(this.asItem(), powerOf(info));
        if (info.state().getValue(DAMP)) stack.set(CBCDataComponents.DAMP, true);
        return stack;
    }

    @Override
    protected ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state,
                                          boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        if (level.getBlockEntity(pos) instanceof BigCartridgeBlockEntity cartridge && cartridge.getPower() > 0) {
            stack.set(CBCDataComponents.POWER, cartridge.getPower());
        }
        if (state.getValue(DAMP)) stack.set(CBCDataComponents.DAMP, true);
        return stack;
    }

    @Nullable
    public static BigCartridgeBlockEntity at(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BigCartridgeBlockEntity be ? be : null;
    }
}
