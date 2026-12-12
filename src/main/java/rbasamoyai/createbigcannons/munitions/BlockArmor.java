package rbasamoyai.createbigcannons.munitions;

import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.CreateBigCannons;

/** How hard a block is to get through: the original's tag values, else its blast resistance. */
public record BlockArmor(double toughness, double hardness) {
    private static final TagKey<Block> CONCRETE = tag("concrete");
    private static final TagKey<Block> NETHERRACK = tag("netherrack");
    private static final TagKey<Block> OBSIDIAN = tag("obsidian");
    private static final TagKey<Block> SANDSTONE = tag("sandstone");

    public static BlockArmor of(BlockState state) {
        if (state.is(CONCRETE)) return new BlockArmor(4, 1.5);
        if (state.is(NETHERRACK)) return new BlockArmor(3, 1);
        if (state.is(OBSIDIAN)) return new BlockArmor(4, 2);
        if (state.is(SANDSTONE)) return new BlockArmor(4.5, 1.25);
        return new BlockArmor(state.getBlock().getExplosionResistance(), 1);
    }

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
    }
}
