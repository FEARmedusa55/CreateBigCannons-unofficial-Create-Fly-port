package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech;

import net.minecraft.world.level.block.entity.BlockEntity;
import com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class SlidingBreechBlock extends DirectionalAxisKineticBlock implements IBE<SlidingBreechBlockEntity>, BigCannonBlock {
    private final BigCannonMaterial material;

    public SlidingBreechBlock(Properties properties, BigCannonMaterial material) {
        super(properties.pushReaction(PushReaction.IMMOVEABLE));
        this.material = material;
    }

    @Override
    public BigCannonMaterial getCannonMaterial() {
        return this.material;
    }

    @Override
    public CannonCastShape getCannonShape() {
        return CannonCastShape.SLIDING_BREECH;
    }

    @Override
    public Direction getFacing(BlockState state) {
        return state.getValue(FACING);
    }

    @Override
    public BigCannonEnd getDefaultOpeningType() {
        return BigCannonEnd.CLOSED;
    }

    @Override
    public BigCannonEnd getOpeningType(Level level, BlockState state, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SlidingBreechBlockEntity breech ? breech.getOpeningType() : BigCannonEnd.OPEN;
    }

    @Override
    public BigCannonEnd getOpeningType(BlockState state, BlockEntity be) {
        return be instanceof SlidingBreechBlockEntity breech ? breech.getOpeningType() : BigCannonEnd.OPEN;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getNearestLookingDirection().getOpposite())
                .setValue(AXIS_ALONG_FIRST_COORDINATE, context.getHorizontalDirection().getAxis() == Direction.Axis.Z);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public Class<SlidingBreechBlockEntity> getBlockEntityClass() {
        return SlidingBreechBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SlidingBreechBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.SLIDING_BREECH;
    }
}
