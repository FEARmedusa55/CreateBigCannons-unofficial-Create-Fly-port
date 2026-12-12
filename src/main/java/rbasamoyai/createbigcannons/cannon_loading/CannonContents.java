package rbasamoyai.createbigcannons.cannon_loading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;

/** The block held inside a placed cannon section. */
final class CannonContents {

    /** What is inside the section here, if it is one lying along the direction; otherwise the state itself. */
    static BlockState innerState(Level level, BlockState state, BlockPos pos, @Nullable Direction direction) {
        if (state.getBlock() instanceof BigCannonBlock cannon
                && (direction == null || cannon.getFacing(state).getAxis() == direction.getAxis())
                && level.getBlockEntity(pos) instanceof IBigCannonBlockEntity be) {
            return be.cannonBehavior().block().state();
        }
        return state;
    }

    /** Empties a cannon section. False if there is no section here. */
    static boolean removeContents(Level level, BlockPos pos, boolean drops) {
        if (!(level.getBlockEntity(pos) instanceof IBigCannonBlockEntity cannon)) return false;
        StructureBlockInfo info = cannon.cannonBehavior().block();
        if (info.state().isAir()) return true;
        cannon.cannonBehavior().removeBlock();
        cannon.cannonBehavior().blockEntity.notifyUpdate();
        if (drops) Block.dropResources(info.state(), level, pos);
        return true;
    }

    private CannonContents() {
    }
}
