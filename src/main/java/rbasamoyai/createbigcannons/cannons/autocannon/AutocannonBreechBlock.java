package rbasamoyai.createbigcannons.cannons.autocannon;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class AutocannonBreechBlock extends AutocannonBaseBlock implements IBE<AutocannonBreechBlockEntity> {
    /** The seated, hand-aimed breech is not ported; the property stays for the block models. */
    public static final BooleanProperty HANDLE = BooleanProperty.create("handle");

    public AutocannonBreechBlock(Properties properties, AutocannonMaterial material) {
        super(properties, material);
        this.registerDefaultState(this.getStateDefinition().any().setValue(HANDLE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HANDLE);
    }

    @Override
    public boolean isBreech() {
        return true;
    }

    /** The breech points the way the player looks: where the cannon will shoot. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.EIGHT_VOXEL_POLE.get(state.getValue(FACING).getAxis());
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(level.getBlockEntity(pos) instanceof AutocannonBreechBlockEntity breech) || !breech.accepts(stack)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && breech.insert(player, hand)) breech.notifyUpdate();
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AutocannonBreechBlockEntity breech)) return InteractionResult.PASS;
        if (!level.isClientSide() && breech.takeOut(player)) breech.notifyUpdate();
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<AutocannonBreechBlockEntity> getBlockEntityClass() {
        return AutocannonBreechBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AutocannonBreechBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.AUTOCANNON_BREECH;
    }
}
