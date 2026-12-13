package rbasamoyai.createbigcannons.crafting.casting;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/** A mould: pack it with casting sand, then take it out again, leaving the cast. */
public class CannonCastMouldBlock extends Block {
    public static final BooleanProperty SAND = BooleanProperty.create("sand");
    private final VoxelShape bare;
    private final String shape;

    public CannonCastMouldBlock(Properties properties, VoxelShape bare, String shape) {
        super(properties);
        this.bare = bare;
        this.shape = shape;
        this.registerDefaultState(this.getStateDefinition().any().setValue(SAND, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SAND);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(SAND) ? Shapes.block() : this.bare;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(SAND) || !stack.is(CBCBlocks.CASTING_SAND.asItem())) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(SAND, true), Block.UPDATE_ALL);
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 1, 1);
        }
        return InteractionResult.SUCCESS;
    }

    /** Pulls the mould out. It needs room around it for the sand; without it the sand comes back. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(SAND)) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        boolean large = CastingTable.large(this.shape);
        boolean room = true;
        if (large) {
            for (BlockPos around : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
                if (!around.equals(pos) && !level.getBlockState(around).canBeReplaced()) room = false;
            }
        }
        ItemStack back;
        if (room) {
            back = new ItemStack(this);
            level.setBlock(pos, CBCBlocks.CANNON_CAST.defaultBlockState(), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof CannonCastBlockEntity center) center.setShape(this.shape);
            if (large) {
                for (BlockPos around : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
                    if (around.equals(pos)) continue;
                    level.setBlock(around, CBCBlocks.CANNON_CAST.defaultBlockState(), Block.UPDATE_ALL);
                    if (level.getBlockEntity(around) instanceof CannonCastBlockEntity part) part.setCenter(pos);
                }
            }
        } else {
            back = new ItemStack(CBCBlocks.CASTING_SAND);
            level.setBlock(pos, state.setValue(SAND, false), Block.UPDATE_ALL);
        }
        if (!player.addItem(back) && !player.isCreative()) popResource(level, pos, back);
        level.playSound(null, pos, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 1, 1);
        return InteractionResult.SUCCESS;
    }
}
