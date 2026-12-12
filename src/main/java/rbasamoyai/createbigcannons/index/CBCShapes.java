package rbasamoyai.createbigcannons.index;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.catnip.math.VoxelShaper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;

public class CBCShapes {
    public static final VoxelShaper CANNON_END = new AllShapes.Builder(Shapes.or(
            Block.box(0, 0, 0, 16, 8, 16), Block.box(6, 8, 6, 10, 10, 10), Block.box(5, 10, 5, 11, 16, 11)))
            .forDirectional();
    public static final VoxelShaper SCREW_BREECH = new AllShapes.Builder(Shapes.or(
            Block.box(0, 0, 0, 16, 8, 16), Block.box(6, 8, 6, 10, 16, 10)))
            .forDirectional();
}
