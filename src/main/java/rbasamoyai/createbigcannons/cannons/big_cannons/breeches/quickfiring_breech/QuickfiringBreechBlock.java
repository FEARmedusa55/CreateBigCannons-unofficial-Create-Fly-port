package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech;

import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.zurrtum.create.foundation.block.IBE;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.equipment.manual_loading.HandloadingTool;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;

/**
 * A sliding breech with a lever, opened by hand once the cannon is on a mount. Open, it pushes out whatever sits next
 * to it and takes a round straight in; closed, it is a plain closed end.
 */
public class QuickfiringBreechBlock extends BigCannonBaseBlock implements IBE<QuickfiringBreechBlockEntity>, IWrenchable {
    public static final BooleanProperty AXIS = DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE;

    public QuickfiringBreechBlock(Properties properties, BigCannonMaterial material) {
        super(properties, material);
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context)
                .setValue(AXIS, context.getNearestLookingDirection().getAxis() == Direction.Axis.Z);
    }

    @Override
    public Class<QuickfiringBreechBlockEntity> getBlockEntityClass() {
        return QuickfiringBreechBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends QuickfiringBreechBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.QUICKFIRING_BREECH;
    }

    @Override
    public CannonCastShape getCannonShape() {
        return CannonCastShape.SLIDING_BREECH;
    }

    @Override
    public BigCannonEnd getDefaultOpeningType() {
        return BigCannonEnd.CLOSED;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation.ordinal() % 2 == 1) state = state.cycle(AXIS);
        return super.rotate(state, rotation);
    }

    /**
     * Right-click on the lever side of an assembled cannon: empty hand opens or closes it, and opening pushes out what was
     * loaded; while open, a round in hand is loaded past the breech and a loading tool works the barrel.
     */
    public boolean interactWhileAssembled(Player player, BlockPos localPos, Direction side, InteractionHand hand, Level level,
                                          MountedBigCannonContraption cannon, PitchOrientedContraptionEntity entity) {
        StructureBlockInfo info = cannon.getBlocks().get(localPos);
        if (info == null || !(cannon.cannonAt(level, localPos) instanceof QuickfiringBreechBlockEntity breech)
                || breech.cannonBehavior().isConnectedTo(side)) return false;
        Direction breechFacing = this.getFacing(info.state());
        if (breechFacing.getAxis() != side.getAxis()) {
            if (breechFacing.getAxis().isHorizontal()) {
                if (breechFacing.getCounterClockWise() != side) return false;
            } else {
                Direction.Axis leverAxis = info.state().getValue(AXIS) ? Direction.Axis.X : Direction.Axis.Z;
                boolean flag = (leverAxis == Direction.Axis.X) == (breechFacing.getAxisDirection() == Direction.AxisDirection.POSITIVE);
                Direction.AxisDirection leverDir = flag ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE;
                if (Direction.fromAxisAndDirection(leverAxis, leverDir) != side) return false;
            }
        }
        ItemStack stack = player.getItemInHand(hand);
        Direction pushDirection = cannon.initialOrientation();
        BlockPos nextPos = localPos.relative(pushDirection);

        if (stack.isEmpty()) {
            if (level instanceof ServerLevel server) {
                if (!breech.isMoving()) {
                    SoundEvent sound = breech.isOpen() ? SoundEvents.IRON_TRAPDOOR_CLOSE : SoundEvents.IRON_TRAPDOOR_OPEN;
                    level.playSound(null, player.blockPosition(), sound, SoundSource.BLOCKS, 1.0f, 1.5f);
                }
                breech.toggleOpening();
                // what sits beside the breech comes out as it opens
                if (breech.getOpenDirection() > 0 && cannon.cannonAt(level, nextPos) instanceof IBigCannonBlockEntity next) {
                    StructureBlockInfo held = next.cannonBehavior().block();
                    if (!held.state().isAir()) {
                        ItemStack extract = held.state().getBlock() instanceof BigCannonMunitionBlock munition
                                ? munition.getExtractedItem(held, level.registryAccess()) : ItemStack.EMPTY;
                        if (!extract.isEmpty()) this.eject(player, entity, localPos, pushDirection, extract, server);
                        next.cannonBehavior().removeBlock();
                        cannon.saveCannonAt(level, entity, nextPos);
                    }
                }
                // smoke after a shot, whether or not there was anything left to push out
                if (breech.getOpenDirection() > 0 && cannon.takeSmoke()) {
                    Vec3 back = Vec3.atLowerCornerOf(pushDirection.getOpposite().getUnitVec3i());
                    Vec3 at = entity.toGlobalVector(Vec3.atCenterOf(localPos).add(back.scale(0.6)), 0);
                    server.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 12, 0.15, 0.15, 0.15, 0.02);
                }
                cannon.saveCannonAt(level, entity, localPos);
            }
            return true;
        }
        if (!breech.isOpen()) return false;

        if (net.minecraft.world.level.block.Block.byItem(stack.getItem()) instanceof BigCannonMunitionBlock munition
                && breechFacing.getAxis() == side.getAxis()) {
            if (!(cannon.cannonAt(level, nextPos) instanceof IBigCannonBlockEntity next)) return false;
            StructureBlockInfo loadInfo = munition.getHandloadingInfo(stack, nextPos, pushDirection, level.registryAccess());
            if (!level.isClientSide()) {
                Set<BlockPos> changes = new HashSet<>(2);
                StructureBlockInfo held = next.cannonBehavior().block();
                if (!held.state().isAir()) {
                    BlockPos after = nextPos.relative(pushDirection);
                    if (!(cannon.cannonAt(level, after) instanceof IBigCannonBlockEntity beyond)
                            || !beyond.cannonBehavior().canLoadBlock(held)) return false;
                    beyond.cannonBehavior().loadBlock(held);
                    next.cannonBehavior().removeBlock();
                    changes.add(after);
                }
                next.cannonBehavior().tryLoadingBlock(loadInfo);
                changes.add(nextPos);
                for (BlockPos changed : changes) cannon.saveCannonAt(level, entity, changed);
                SoundType sound = loadInfo.state().getSoundType();
                level.playSound(null, player.blockPosition(), sound.getPlaceSound(), SoundSource.BLOCKS, sound.getVolume(), sound.getPitch());
                if (!player.isCreative()) stack.shrink(1);
            }
            return true;
        }
        if (stack.getItem() instanceof HandloadingTool tool && !player.getCooldowns().isOnCooldown(stack)) {
            if (!level.isClientSide()) tool.onUseOnCannon(player, level, nextPos, side, cannon, entity);
            return true;
        }
        return false;
    }

    private void eject(Player player, PitchOrientedContraptionEntity entity, BlockPos localPos, Direction pushDirection,
                       ItemStack extract, ServerLevel level) {
        if (CBCDefaults.QUICKFIRING_BREECH_ITEM_TO_INVENTORY) {
            QuickfiringMechanismItem.giveOrDrop(player, extract);
            return;
        }
        Vec3 normal = Vec3.atLowerCornerOf(pushDirection.getOpposite().getUnitVec3i());
        Vec3 dir = entity.applyRotation(normal, 0);
        Vec3 at = entity.toGlobalVector(Vec3.atCenterOf(localPos).add(normal.scale(1.1)), 0);
        Vec3 vel = dir.scale(0.075);
        ItemEntity item = new ItemEntity(level, at.x, at.y, at.z, extract, vel.x, vel.y, vel.z);
        item.setPickUpDelay(CBCDefaults.QUICKFIRING_BREECH_ITEM_PICKUP_DELAY);
        level.addFreshEntity(item);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof IBigCannonBlockEntity old)) return InteractionResult.PASS;
        BlockState newState = CBCBlocks.slidingFor(this, state);
        if (newState == null) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            Player player = context.getPlayer();
            StructureBlockInfo loaded = old.cannonBehavior().block();
            boolean[] connected = new boolean[6];
            for (Direction dir : Direction.values()) connected[dir.ordinal()] = old.cannonBehavior().isConnectedTo(dir);
            level.setBlock(pos, newState, 11);
            if (player != null) {
                QuickfiringMechanismItem.giveBack(player, loaded, level);
                QuickfiringMechanismItem.giveOrDrop(player, new ItemStack(CBCBlocks.quickfiringMechanism()));
            }
            if (level.getBlockEntity(pos) instanceof IBigCannonBlockEntity converted) {
                for (Direction dir : Direction.values()) {
                    boolean flag = connected[dir.ordinal()];
                    converted.cannonBehavior().setConnectedFace(dir, flag);
                    if (level.getBlockEntity(pos.relative(dir)) instanceof IBigCannonBlockEntity neighbour) {
                        neighbour.cannonBehavior().setConnectedFace(dir.getOpposite(), flag);
                    }
                }
                ((BlockEntity) converted).setChanged();
            }
            AllSoundEvents.WRENCH_REMOVE.playOnServer(level, pos, 1, level.getRandom().nextFloat() * .5f + .5f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }
}
