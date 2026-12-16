package rbasamoyai.createbigcannons.crafting.builtup;

import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;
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
public final class CannonLayers {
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

    /** A single layer or a stack of them, lying along this axis. */
    static boolean isLayers(BlockState state, Direction.Axis axis) {
        return (state.getBlock() instanceof BigCannonLayerBlock || state.getBlock() instanceof BuiltUpCannonBlock)
                && state.getValue(DirectionalBlock.FACING).getAxis() == axis;
    }

    static boolean sameLayers(BlockState first, BlockState second) {
        if (first.getBlock() != second.getBlock()) return false;
        return !(first.getBlock() instanceof BuiltUpCannonBlock)
                || first.getValue(BuiltUpCannonBlock.LAYERS).equals(second.getValue(BuiltUpCannonBlock.LAYERS))
                && first.getValue(BuiltUpCannonBlock.NETHER).equals(second.getValue(BuiltUpCannonBlock.NETHER));
    }

    /**
     * The stack made by bringing two together, or null if they do not fit. One has to be the inside (the very
     * small layer, or a stack) and the other the next layer around it, of the same metal.
     */
    public static @Nullable BlockState merge(BlockState there, BlockState moving, Direction.Axis axis) {
        if (!isLayers(there, axis) || !isLayers(moving, axis)) return null;
        BlockState made = stack(there, moving);
        if (made == null) made = stack(moving, there);
        return made == null ? null
                : made.setValue(DirectionalBlock.FACING, there.getValue(DirectionalBlock.FACING));
    }

    private static @Nullable BlockState stack(BlockState inside, BlockState around) {
        if (!(around.getBlock() instanceof BigCannonLayerBlock layer)) return null;
        String metal;
        int count;
        if (inside.getBlock() instanceof BuiltUpCannonBlock) {
            metal = inside.getValue(BuiltUpCannonBlock.NETHER) ? "nethersteel" : "steel";
            count = inside.getValue(BuiltUpCannonBlock.LAYERS);
        } else if (inside.getBlock() instanceof BigCannonLayerBlock core && core.size() == 0) {
            metal = core.metal();
            count = 1;
        } else {
            return null;
        }
        if (count >= SIZES.length || layer.size() != count || !layer.metal().equals(metal)) return null;
        return block("built_up_cannon").defaultBlockState()
                .setValue(BuiltUpCannonBlock.LAYERS, count + 1)
                .setValue(BuiltUpCannonBlock.NETHER, metal.equals("nethersteel"));
    }

    private CannonLayers() {
    }
}
