package rbasamoyai.createbigcannons.crafting.casting;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import rbasamoyai.createbigcannons.CreateBigCannons;

/** The original's casting recipes: what each mould makes from each metal, and how much metal it takes. */
public final class CastingTable {
    /** In millibuckets, 90 to the ingot. */
    public static int millibuckets(String shape) {
        return 90 * switch (shape) {
            case "very_small" -> 7;
            case "medium" -> 12;
            case "small" -> 9;
            case "large" -> 14;
            case "very_large" -> 20;
            case "autocannon_barrel" -> 3;
            case "autocannon_breech", "autocannon_recoil_spring" -> 4;
            default -> 9;
        };
    }

    /** Autocannon moulds are one block; the others take a 3x3 of sand. */
    public static boolean large(String shape) {
        return !shape.startsWith("autocannon");
    }

    private static String resultName(String shape, String metal) {
        boolean soft = metal.equals("cast_iron") || metal.equals("bronze");
        boolean any = !metal.equals("nethersteel");
        return switch (shape) {
            case "very_small" -> soft ? "unbored_" + metal + "_cannon_barrel" : "unbored_very_small_" + metal + "_cannon_layer";
            case "medium" -> soft ? "unbored_" + metal + "_cannon_chamber" : "unbored_medium_" + metal + "_cannon_layer";
            case "small", "large", "very_large" -> soft ? null : "unbored_" + shape + "_" + metal + "_cannon_layer";
            case "cannon_end" -> soft ? metal + "_cannon_end" : null;
            case "sliding_breech" -> any ? "unbored_" + metal + "_sliding_breech" : null;
            case "screw_breech" -> soft ? null : "unbored_" + metal + "_screw_breech";
            case "autocannon_barrel", "autocannon_breech", "autocannon_recoil_spring" ->
                    any ? "unbored_" + metal + "_" + shape : null;
            default -> null;
        };
    }

    /** What the mould makes from this metal, or null. */
    public static Block result(String shape, String metal) {
        String name = resultName(shape, metal);
        if (name == null) return null;
        Block block = BuiltInRegistries.BLOCK.getValue(CreateBigCannons.resource(name));
        return block == Blocks.AIR ? null : block;
    }

    private CastingTable() {
    }
}
