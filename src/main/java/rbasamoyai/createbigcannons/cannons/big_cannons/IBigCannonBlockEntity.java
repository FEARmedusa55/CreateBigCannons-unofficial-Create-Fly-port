package rbasamoyai.createbigcannons.cannons.big_cannons;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import rbasamoyai.createbigcannons.cannons.ICannonBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;

public interface IBigCannonBlockEntity extends ICannonBlockEntity<BigCannonBehavior> {
    default boolean canLoadBlock(StructureBlockInfo info) {
        BlockState state = ((BlockEntity) this).getBlockState();
        return this.cannonBehavior().block().state().isAir()
                && state.getBlock() instanceof BigCannonBlock cannon
                && info.state().getBlock() instanceof BigCannonMunitionBlock munition
                && munition.canBeLoaded(info.state(), cannon.getFacing(state).getAxis());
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
