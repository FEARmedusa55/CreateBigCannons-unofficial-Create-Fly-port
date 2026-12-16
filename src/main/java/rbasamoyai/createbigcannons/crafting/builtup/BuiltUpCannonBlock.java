package rbasamoyai.createbigcannons.crafting.builtup;

import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.crafting.UnboredCannonBlock;

/** Two or more layers of different sizes, one inside another. With every size from the narrowest up, it can be heated. */
public class BuiltUpCannonBlock extends UnboredCannonBlock {
    public static final BooleanProperty VERY_SMALL = BooleanProperty.create("very_small");
    public static final BooleanProperty SMALL = BooleanProperty.create("small");
    public static final BooleanProperty MEDIUM = BooleanProperty.create("medium");
    public static final BooleanProperty LARGE = BooleanProperty.create("large");
    public static final BooleanProperty VERY_LARGE = BooleanProperty.create("very_large");
    /** In the order of {@link CannonLayers#SIZES}. */
    public static final List<BooleanProperty> SIZE = List.of(VERY_SMALL, SMALL, MEDIUM, LARGE, VERY_LARGE);
    public static final BooleanProperty NETHER = BooleanProperty.create("nether");

    public BuiltUpCannonBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(VERY_SMALL, true).setValue(SMALL, true)
                .setValue(MEDIUM, false).setValue(LARGE, false).setValue(VERY_LARGE, false).setValue(NETHER, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(VERY_SMALL, SMALL, MEDIUM, LARGE, VERY_LARGE, NETHER);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!(Block.byItem(stack.getItem()) instanceof BigCannonLayerBlock layer)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        BlockState made = CannonLayers.merge(state, layer.defaultBlockState().setValue(FACING, state.getValue(FACING)),
                state.getValue(FACING).getAxis());
        if (made == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            level.setBlock(pos, made, Block.UPDATE_ALL);
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.5f, 1.2f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, CannonLayers.HEATING_TICKS);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) level.scheduleTick(pos, this, CannonLayers.HEATING_TICKS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int layers = CannonLayers.finished(CannonLayers.mask(state));
        if (layers > 0 && CannonLayers.heated(level, pos)) {
            CannonLayers.fuse(level, pos, state, CannonLayers.metalOf(state), layers);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        for (int size = 0; size < CannonLayers.SIZES.length; ++size) {
            if (state.getValue(SIZE.get(size))) {
                drops.add(new ItemStack(CannonLayers.block(
                        CannonLayers.SIZES[size] + "_" + CannonLayers.metalOf(state) + "_cannon_layer")));
            }
        }
        return drops;
    }
}
