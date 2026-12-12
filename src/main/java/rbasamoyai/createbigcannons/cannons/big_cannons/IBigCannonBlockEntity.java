package rbasamoyai.createbigcannons.cannons.big_cannons;

import rbasamoyai.createbigcannons.cannon_loading.CannonLoaderBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.Direction;
import com.zurrtum.create.AllBlocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import rbasamoyai.createbigcannons.cannons.ICannonBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;

public interface IBigCannonBlockEntity extends ICannonBlockEntity<BigCannonBehavior> {
    default boolean canLoadBlock(StructureBlockInfo info) {
        BlockState state = ((BlockEntity) this).getBlockState();
        if (!this.cannonBehavior().block().state().isAir() || !(state.getBlock() instanceof BigCannonBlock cannon)) {
            return false;
        }
        Direction.Axis axis = cannon.getFacing(state).getAxis();
        if (isLoaderPart(info.state())) return info.state().getValue(BlockStateProperties.FACING).getAxis() == axis;
        return info.state().getBlock() instanceof BigCannonMunitionBlock munition && munition.canBeLoaded(info.state(), axis);
    }

    /** A cannon loader's poles and heads go into cannons too, but a cannon cannot be mounted with one inside. */
    static boolean isLoaderPart(BlockState state) {
        return state.is(AllBlocks.PISTON_EXTENSION_POLE) || CannonLoaderBlock.isLoaderHead(state);
    }

    /** Whether this block could take another once what it holds has moved on. */
    default boolean canPushBlock(StructureBlockInfo info) {
        StructureBlockInfo held = this.cannonBehavior().block();
        this.cannonBehavior().removeBlock();
        boolean fits = this.canLoadBlock(info);
        this.cannonBehavior().loadBlock(held);
        return fits;
    }
}
