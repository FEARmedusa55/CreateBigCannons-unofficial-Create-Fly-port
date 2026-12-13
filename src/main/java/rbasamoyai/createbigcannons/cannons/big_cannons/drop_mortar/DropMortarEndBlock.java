package rbasamoyai.createbigcannons.cannons.big_cannons.drop_mortar;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEndBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;

/** A cannon end with a firing pin: a shell dropped down the barrel fires itself, with no powder. */
public class DropMortarEndBlock extends BigCannonEndBlock {
    private static final VoxelShaper SHAPES = new AllShapes.Builder(Shapes.or(Block.box(0, 0, 0, 16, 8, 16),
            Block.box(6, 8, 6, 10, 10, 10), Block.box(5, 10, 5, 11, 16, 11), Block.box(7, -8, 7, 9, 0, 9))).forDirectional();

    public DropMortarEndBlock(Properties properties, BigCannonMaterial material) {
        super(properties, material);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return super.getShape(state, level, pos, context);
    }

    @Override
    public CannonCastShape getCannonShape() {
        return CannonCastShape.DROP_MORTAR_END;
    }
}
