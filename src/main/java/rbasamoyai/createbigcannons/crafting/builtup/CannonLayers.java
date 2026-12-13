package rbasamoyai.createbigcannons.crafting.builtup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.CreateBigCannons;

/**
 * Layers go on from the inside out. Heated from below for ten seconds, they shrink together into the
 * barrel or chamber that many layers make.
 */
final class CannonLayers {
    static final String[] SIZES = {"very_small", "small", "medium", "large", "very_large"};
    static final int HEATING_TICKS = 200;

    static Block block(String name) {
        return BuiltInRegistries.BLOCK.getValue(CreateBigCannons.resource(name));
    }

    static boolean heated(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (below.is(Blocks.LAVA) || below.is(Blocks.FIRE) || below.is(Blocks.SOUL_FIRE) || below.is(Blocks.MAGMA_BLOCK)) {
            return true;
        }
        if (below.getBlock() instanceof CampfireBlock) return below.getValue(CampfireBlock.LIT);
        // a fed or creative blaze burner
        return below.getProperties().stream().anyMatch(property -> property.getName().equals("blaze"))
                && !below.toString().contains("blaze=none") && !below.toString().contains("blaze=smouldering");
    }

    static void fuse(Level level, BlockPos pos, BlockState state, String metal, int layers) {
        String name = switch (layers) {
            case 1 -> metal + "_cannon_barrel";
            case 2 -> "built_up_" + metal + "_cannon_barrel";
            case 3 -> metal + "_cannon_chamber";
            case 4 -> "built_up_" + metal + "_cannon_chamber";
            default -> "thick_" + metal + "_cannon_chamber";
        };
        BlockState made = block(name).defaultBlockState()
                .setValue(DirectionalBlock.FACING, state.getValue(DirectionalBlock.FACING));
        level.setBlock(pos, made, Block.UPDATE_ALL);
        rbasamoyai.createbigcannons.crafting.JoinMadePart.join(level, pos);
        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1, 1);
    }

    private CannonLayers() {
    }
}
