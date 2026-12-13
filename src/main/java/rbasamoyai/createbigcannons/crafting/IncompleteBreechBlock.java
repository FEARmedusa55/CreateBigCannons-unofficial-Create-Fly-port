package rbasamoyai.createbigcannons.crafting;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A bored breech or recoil spring that becomes the finished part once its pieces are put in by hand. */
public class IncompleteBreechBlock extends UnboredCannonBlock {
    private final Supplier<Item[]> parts;
    private final Supplier<Block> result;

    public IncompleteBreechBlock(Properties properties, Supplier<Item[]> parts, Supplier<Block> result) {
        super(properties);
        this.parts = parts;
        this.result = result;
    }

    /** With two pieces to add, the models show the first. */
    public static class Staged extends IncompleteBreechBlock {
        public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 1);

        public Staged(Properties properties, Supplier<Item[]> parts, Supplier<Block> result) {
            super(properties, parts, result);
            this.registerDefaultState(this.getStateDefinition().any().setValue(STAGE, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(STAGE);
        }
    }

    public static class Sliding extends Staged {
        public static final BooleanProperty AXIS = UnboredSlidingBreechBlock.AXIS;

        public Sliding(Properties properties, Supplier<Item[]> parts, Supplier<Block> result) {
            super(properties, parts, result);
            this.registerDefaultState(this.getStateDefinition().any().setValue(STAGE, 0).setValue(AXIS, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(AXIS);
        }
    }

    public Item[] requiredItems() {
        return this.parts.get();
    }

    /** How many of them are already in. */
    public int progress(BlockState state) {
        return state.hasProperty(Staged.STAGE) ? state.getValue(Staged.STAGE) : 0;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        int stage = state.hasProperty(Staged.STAGE) ? state.getValue(Staged.STAGE) : 0;
        Item[] needed = this.parts.get();
        if (stage >= needed.length || !stack.is(needed[stage])) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            if (!player.isCreative()) stack.shrink(1);
            if (stage + 1 < needed.length) {
                level.setBlock(pos, state.setValue(Staged.STAGE, stage + 1), Block.UPDATE_ALL);
            } else {
                BlockState done = this.result.get().defaultBlockState().setValue(FACING, state.getValue(FACING));
                if (state.hasProperty(Sliding.AXIS) && done.hasProperty(Sliding.AXIS)) {
                    done = done.setValue(Sliding.AXIS, state.getValue(Sliding.AXIS));
                }
                level.setBlock(pos, done, Block.UPDATE_ALL);
                JoinMadePart.join(level, pos);
            }
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.2f);
        }
        return InteractionResult.SUCCESS;
    }
}
