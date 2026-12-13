package rbasamoyai.createbigcannons.cannon_control.carriage;

import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;

/** A wheeled cannon stand. Put a cannon on it, facing the same way, and wrench it to set it rolling. */
public class CannonCarriageBlock extends Block implements IWrenchable {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty SADDLED = BooleanProperty.create("saddled");

    public CannonCarriageBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(SADDLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SADDLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getHorizontalDirection();
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        return this.defaultBlockState().setValue(FACING, sneaking ? direction.getOpposite() : direction);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(SADDLED) || !stack.is(Items.SADDLE)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(SADDLED, true), Block.UPDATE_ALL);
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null, pos, SoundEvents.HORSE_SADDLE.value(), SoundSource.BLOCKS, 0.5f, 1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel level) assemble(level, context.getClickedPos(), state, context.getPlayer());
        return InteractionResult.SUCCESS;
    }

    private static void assemble(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        Direction facing = state.getValue(FACING);
        BlockPos above = pos.above();
        AbstractMountedCannonContraption cannon = AbstractMountedCannonContraption.forBlock(level.getBlockState(above));
        try {
            if (cannon != null && (!cannon.assemble(level, above) || cannon.initialOrientation() != facing)) cannon = null;
        } catch (AssemblyException e) {
            if (player != null) player.sendOverlayMessage(e.component);
            return;
        }
        CannonCarriageEntity carriage = CBCEntityTypes.CANNON_CARRIAGE.create(level, EntitySpawnReason.TRIGGERED);
        if (carriage == null) return;
        carriage.setPos(Vec3.atBottomCenterOf(pos).add(0, 0.125, 0));
        carriage.setYRot(facing.toYRot());
        carriage.setSaddled(state.getValue(SADDLED));
        level.addFreshEntity(carriage);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        if (cannon != null) {
            cannon.removeBlocksFromWorld(level, BlockPos.ZERO);
            PitchOrientedContraptionEntity entity = PitchOrientedContraptionEntity.create(level, cannon, facing);
            entity.setPos(carriage.getX(), carriage.getY() + CannonCarriageEntity.CANNON_HEIGHT, carriage.getZ());
            entity.yaw = facing.toYRot();
            entity.prevYaw = entity.yaw;
            level.addFreshEntity(entity);
            entity.startRiding(carriage);
        }
        AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(level, pos);
    }
}
