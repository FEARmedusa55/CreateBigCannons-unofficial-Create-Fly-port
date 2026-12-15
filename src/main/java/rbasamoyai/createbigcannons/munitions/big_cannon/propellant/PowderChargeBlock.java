package rbasamoyai.createbigcannons.munitions.big_cannon.propellant;

import java.util.function.BiConsumer;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.catnip.math.VoxelShaper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;

/** Standard big cannon propellant. Outside a cannon it can be set off like TNT. */
public class PowderChargeBlock extends RotatedPillarBlock implements BigCannonMunitionBlock, IgnitablePropellant {
    public static final BooleanProperty DAMP = BooleanProperty.create("damp");

    private final VoxelShaper shapes = new AllShapes.Builder(Block.box(3, 0, 3, 13, 16, 13)).forAxis();

    public PowderChargeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(DAMP, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DAMP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean inWater = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        boolean damp = (inWater || context.getItemInHand().getOrDefault(CBCDataComponents.DAMP, false))
                // like a wet sponge, it dries at once where water boils away
                && !context.getLevel().environmentAttributes().getValue(
                        net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES, context.getClickedPos());
        return super.getStateForPlacement(context).setValue(DAMP, damp);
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state.getValue(AXIS));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!IgnitablePropellant.isIgniter(stack) || this.doesntIgnite(state)) {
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
        return CBCDefaults.CHARGE_EXPLOSION_POWER;
    }

    public float powerMultiplier(BlockState state) {
        return state.getValue(DAMP) ? CBCDefaults.DAMP_STRENGTH_DEBUFF : 1;
    }

    /** A damp bag next to the breech does not catch. */
    public boolean canBeIgnited(BlockState state) {
        return !state.getValue(DAMP);
    }

    @Override
    public boolean canBeLoaded(BlockState state, Direction.Axis axis) {
        return axis == state.getValue(AXIS);
    }

    @Override
    public BlockState onCannonRotate(BlockState oldState, Direction.Axis rotationAxis, Rotation rotation) {
        Direction.Axis axis = oldState.getValue(AXIS);
        if (axis == rotationAxis) return oldState;
        Direction facing = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
        for (int i = 0; i < rotation.ordinal(); ++i) facing = facing.getClockWise(rotationAxis);
        return oldState.setValue(AXIS, facing.getAxis());
    }

    @Override
    public StructureBlockInfo getHandloadingInfo(ItemStack stack, BlockPos localPos, Direction cannonOrientation,
                                                 HolderLookup.Provider registries) {
        BlockState state = this.defaultBlockState().setValue(AXIS, cannonOrientation.getAxis())
                .setValue(DAMP, stack.getOrDefault(CBCDataComponents.DAMP, false));
        return new StructureBlockInfo(localPos, state, null);
    }

    @Override
    public ItemStack getExtractedItem(StructureBlockInfo info, HolderLookup.Provider registries) {
        ItemStack result = new ItemStack(this);
        if (info.state().getValue(DAMP)) result.set(CBCDataComponents.DAMP, true);
        return result;
    }
}
