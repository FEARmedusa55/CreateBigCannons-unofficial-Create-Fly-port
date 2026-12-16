package rbasamoyai.createbigcannons.crafting.builtup;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.crafting.UnboredCannonBlock;

/** One bored layer. The narrowest takes the next layer by using it on the block. */
public class BigCannonLayerBlock extends UnboredCannonBlock {
    private final String metal;
    private final int size;

    public BigCannonLayerBlock(Properties properties, String metal, int size) {
        super(properties);
        this.metal = metal;
        this.size = size;
    }

    String metal() {
        return this.metal;
    }

    int size() {
        return this.size;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (this.size != 0 || !stack.is(CannonLayers.block(CannonLayers.SIZES[1] + "_" + this.metal + "_cannon_layer").asItem())) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, CannonLayers.block("built_up_cannon").defaultBlockState()
                    .setValue(FACING, state.getValue(FACING))
                    .setValue(BuiltUpCannonBlock.LAYERS, 2)
                    .setValue(BuiltUpCannonBlock.NETHER, this.metal.equals("nethersteel")), Block.UPDATE_ALL);
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.5f, 1.2f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (this.size == 0) level.scheduleTick(pos, this, CannonLayers.HEATING_TICKS);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (this.size == 0 && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, CannonLayers.HEATING_TICKS);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (this.size == 0 && CannonLayers.heated(level, pos)) CannonLayers.fuse(level, pos, state, this.metal, 1);
    }
}
