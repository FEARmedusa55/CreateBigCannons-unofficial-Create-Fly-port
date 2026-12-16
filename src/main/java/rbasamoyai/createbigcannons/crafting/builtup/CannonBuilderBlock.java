package rbasamoyai.createbigcannons.crafting.builtup;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillBlock;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/**
 * Pushes built-up cannon layers together with a head on extension poles. A redstone pulse switches whether the
 * head takes hold of the layers in front of it.
 */
public class CannonBuilderBlock extends DirectionalAxisKineticBlock implements IBE<CannonBuilderBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final EnumProperty<BuilderState> STATE = EnumProperty.create("state", BuilderState.class);

    public CannonBuilderBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(POWERED, false)
                .setValue(STATE, BuilderState.UNACTIVATED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, STATE);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        CannonDrillBlock.destroyExtensionPoles(level, pos, state, !player.isCreative(), CBCBlocks.CANNON_BUILDER_HEAD);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BuilderState builder = state.getValue(STATE);
        return builder == BuilderState.UNACTIVATED || builder == BuilderState.ACTIVATED ? Shapes.block()
                : AllShapes.MECHANICAL_PISTON_EXTENDED.get(state.getValue(FACING));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbour, orientation, movedByPiston);
        if (!level.isClientSide() && !level.getBlockTicks().willTickThisTick(pos, this)) level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        state = level.getBlockState(pos);
        if (!state.is(this) || state.getValue(POWERED) == level.hasNeighborSignal(pos)) return;
        state = state.cycle(POWERED);
        if (state.getValue(POWERED)) {
            level.playSound(null, pos, AllSoundEvents.CONTRAPTION_ASSEMBLE.getMainEvent(), SoundSource.BLOCKS, 1, 0);
            CannonBuilderBlockEntity builder = this.getBlockEntity(level, pos);
            if (builder != null) state = builder.toggle(state);
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    @Override
    public Class<CannonBuilderBlockEntity> getBlockEntityClass() {
        return CannonBuilderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CannonBuilderBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.CANNON_BUILDER;
    }

    public enum BuilderState implements StringRepresentable {
        UNACTIVATED, ACTIVATED, MOVING, EXTENDED;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
