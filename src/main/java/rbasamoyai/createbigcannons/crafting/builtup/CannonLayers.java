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
    public static boolean isLayers(BlockState state, Direction.Axis axis) {
        return (state.getBlock() instanceof BigCannonLayerBlock || state.getBlock() instanceof BuiltUpCannonBlock)
                && state.getValue(DirectionalBlock.FACING).getAxis() == axis;
    }

    static boolean sameLayers(BlockState first, BlockState second) {
        return first.getBlock() == second.getBlock() && mask(first) == mask(second) && metalOf(first).equals(metalOf(second));
    }

    /** Which sizes a layer or a stack holds, one bit each from the narrowest; 0 for anything else. */
    static int mask(BlockState state) {
        if (state.getBlock() instanceof BigCannonLayerBlock layer) return 1 << layer.size();
        if (!(state.getBlock() instanceof BuiltUpCannonBlock)) return 0;
        int mask = 0;
        for (int size = 0; size < SIZES.length; ++size) {
            if (state.getValue(BuiltUpCannonBlock.SIZE.get(size))) mask |= 1 << size;
        }
        return mask;
    }

    static String metalOf(BlockState state) {
        if (state.getBlock() instanceof BigCannonLayerBlock layer) return layer.metal();
        return state.getBlock() instanceof BuiltUpCannonBlock && state.getValue(BuiltUpCannonBlock.NETHER)
                ? "nethersteel" : "steel";
    }

    /** The block that holds exactly these sizes: the layer itself if there is one, a stack if there are more. */
    static BlockState stateFor(int mask, String metal, Direction facing) {
        if (Integer.bitCount(mask) == 1) {
            return block(SIZES[Integer.numberOfTrailingZeros(mask)] + "_" + metal + "_cannon_layer").defaultBlockState()
                    .setValue(DirectionalBlock.FACING, facing);
        }
        BlockState state = block("built_up_cannon").defaultBlockState()
                .setValue(DirectionalBlock.FACING, facing)
                .setValue(BuiltUpCannonBlock.NETHER, metal.equals("nethersteel"));
        for (int size = 0; size < SIZES.length; ++size) {
            state = state.setValue(BuiltUpCannonBlock.SIZE.get(size), (mask & 1 << size) != 0);
        }
        return state;
    }

    /**
     * The stack made by bringing two together, or null if they do not fit: the same metal, lying the same way,
     * and no size in both.
     */
    public static @Nullable BlockState merge(BlockState there, BlockState moving, Direction.Axis axis) {
        if (!isLayers(there, axis) || !isLayers(moving, axis) || !metalOf(there).equals(metalOf(moving))) return null;
        int here = mask(there);
        int coming = mask(moving);
        if ((here & coming) != 0) return null;
        return stateFor(here | coming, metalOf(there), there.getValue(DirectionalBlock.FACING));
    }

    /** How many layers a stack fuses as: only one with every size from the narrowest up does. Otherwise 0. */
    static int finished(int mask) {
        return (mask & mask + 1) == 0 ? Integer.bitCount(mask) : 0;
    }

    private CannonLayers() {
    }
}
