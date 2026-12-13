package rbasamoyai.createbigcannons.cannons.autocannon;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class AutocannonBarrelBlock extends AutocannonBaseBlock implements IBE<AutocannonBlockEntity>, IWrenchable {
    public static final BooleanProperty ASSEMBLED = BooleanProperty.create("assembled");
    public static final EnumProperty<End> END = EnumProperty.create("end", End.class);

    public AutocannonBarrelBlock(Properties properties, AutocannonMaterial material) {
        super(properties, material);
        this.registerDefaultState(this.getStateDefinition().any().setValue(END, End.NOTHING).setValue(ASSEMBLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ASSEMBLED, END);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.FOUR_VOXEL_POLE.get(state.getValue(FACING).getAxis());
    }

    /** A wrench adds or takes off the muzzle flange of the last barrel. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof AutocannonBlockEntity be)
                || be.cannonBehavior().isConnectedTo(state.getValue(FACING))) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            boolean connected = be.cannonBehavior().isConnectedTo(state.getValue(FACING).getOpposite());
            level.setBlock(pos, state.cycle(END), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof AutocannonBlockEntity now) {
                now.cannonBehavior().setConnectedFace(state.getValue(FACING).getOpposite(), connected);
                now.notifyUpdate();
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public Class<AutocannonBlockEntity> getBlockEntityClass() {
        return AutocannonBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AutocannonBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.AUTOCANNON;
    }

    public enum End implements StringRepresentable {
        NOTHING("nothing"),
        FLANGED("flanged");

        private final String id;

        End(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return this.id;
        }
    }
}
