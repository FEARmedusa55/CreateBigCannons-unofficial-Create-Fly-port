package rbasamoyai.createbigcannons.cannons.big_cannons;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import rbasamoyai.createbigcannons.cannons.ICannonBlockEntity;

public interface IBigCannonBlockEntity extends ICannonBlockEntity<BigCannonBehavior> {
    /** Nothing can be loaded until the munitions and loaders are ported. */
    default boolean canLoadBlock(StructureBlockInfo blockInfo) {
        return false;
    }
}
