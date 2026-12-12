package rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end;

import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCShapes;

public class BigCannonEndBlock extends BigCannonBaseBlock implements IBE<BigCannonEndBlockEntity> {
    public BigCannonEndBlock(Properties properties, BigCannonMaterial material) {
        super(properties, material);
    }

    @Override
    public boolean canConnectToSide(BlockState state, Direction side) {
        return this.getFacing(state) == side;
    }

    @Override
    public Direction getFacing(BlockState state) {
        return super.getFacing(state).getOpposite();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CBCShapes.CANNON_END.get(state.getValue(FACING));
    }

    @Override
    public BigCannonEnd getDefaultOpeningType() {
        return BigCannonEnd.CLOSED;
    }

    @Override
    public CannonCastShape getCannonShape() {
        return CannonCastShape.CANNON_END;
    }

    @Override
    public Class<BigCannonEndBlockEntity> getBlockEntityClass() {
        return BigCannonEndBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BigCannonEndBlockEntity> getBlockEntityType() {
        return CBCBlockEntities.CANNON_END;
    }
}
