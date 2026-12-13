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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.crafting.UnboredCannonBlock;

/** Two to five layers around each other, waiting to be heated. */
public class BuiltUpCannonBlock extends UnboredCannonBlock {
    public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 2, 5);
    public static final BooleanProperty NETHER = BooleanProperty.create("nether");

    public BuiltUpCannonBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(LAYERS, 2).setValue(NETHER, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LAYERS, NETHER);
    }

    private static String metal(BlockState state) {
        return state.getValue(NETHER) ? "nethersteel" : "steel";
    }

    private static Block layer(BlockState state, int size) {
        return CannonLayers.block(CannonLayers.SIZES[size] + "_" + metal(state) + "_cannon_layer");
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        int layers = state.getValue(LAYERS);
        if (layers >= 5 || !stack.is(layer(state, layers).asItem())) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(LAYERS, layers + 1), Block.UPDATE_ALL);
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
        if (CannonLayers.heated(level, pos)) CannonLayers.fuse(level, pos, state, metal(state), state.getValue(LAYERS));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        for (int size = 0; size < state.getValue(LAYERS); ++size) drops.add(new ItemStack(layer(state, size)));
        return drops;
    }
}
