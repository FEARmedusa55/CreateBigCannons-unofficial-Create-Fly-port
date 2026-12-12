package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech;

import net.minecraft.world.level.block.entity.BlockEntity;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.content.kinetics.base.DirectionalKineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCShapes;

public class ScrewBreechBlock extends DirectionalKineticBlock implements IBE<ScrewBreechBlockEntity>, BigCannonBlock {
    public static final EnumProperty<BigCannonEnd> OPEN = EnumProperty.create("open", BigCannonEnd.class);
    private final BigCannonMaterial material;

    public ScrewBreechBlock(Properties properties, BigCannonMaterial material) {
        super(properties.pushReaction(PushReaction.IMMOVEABLE));
        this.material = material;
        this.registerDefaultState(this.getStateDefinition().any().setValue(OPEN, BigCannonEnd.CLOSED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CBCShapes.SCREW_BREECH.get(state.getValue(FACING));
    }

    @Override
    public BigCannonMaterial getCannonMaterial() {
        return this.material;
    }

    @Override
    public CannonCastShape getCannonShape() {
        return CannonCastShape.SCREW_BREECH;
    }

    @Override
    public Direction getFacing(BlockState state) {
        return state.getValue(FACING).getOpposite();
    }

    @Override
    public boolean canConnectToSide(BlockState state, Direction side) {
        return this.getFacing(state) == side;
    }

    @Override
    public BigCannonEnd getDefaultOpeningType() {
        return BigCannonEnd.CLOSED;
    }

    @Override
    public BigCannonEnd getOpeningType(Level level, BlockState state, BlockPos pos) {
        return state.getValue(OPEN);
    }

    @Override
    public BigCannonEnd getOpeningType(BlockState state, BlockEntity be) {
        return state.getValue(OPEN);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return state.getValue(OPEN) == BigCannonEnd.OPEN ? super.onWrenched(state, context) : InteractionResult.PASS;
    }

    /** Faces away from a barrel of the same material next to it, so it closes that barrel off. */
    @Override
    public Direction getPreferredFacing(BlockPlaceContext context) {
        Direction preferred = null;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction side : Iterate.directions) {
            BlockState other = level.getBlockState(pos.relative(side));
            if (!(other.getBlock() instanceof BigCannonBlock cannon)
                    || cannon.getCannonMaterial() != this.material
                    || !cannon.canConnectToSide(other, side.getOpposite())) continue;
            if (side.getOpposite() == context.getClickedFace()) return side;
            if (preferred != null && preferred.getAxis() != side.getAxis()) {
                preferred = null;
                break;
            }
            preferred = side;
        }
        return preferred != null ? preferred : super.getPreferredFacing(context);
    }

    @Override
    public Class<ScrewBreechBlockEntity> getBlockEntityClass() {
        return ScrewBreechBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ScrewBreechBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.SCREW_BREECH;
    }
}
