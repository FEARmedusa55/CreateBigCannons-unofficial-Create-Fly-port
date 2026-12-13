package rbasamoyai.createbigcannons.index;

import com.zurrtum.create.infrastructure.fluids.FluidEntry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import rbasamoyai.createbigcannons.CreateBigCannons;

/** The molten metals. They live in pipes and tanks; there are no buckets or placeable blocks of them yet. */
public class CBCFluids {
    public static final FluidEntry MOLTEN_CAST_IRON = register("molten_cast_iron");
    public static final FluidEntry MOLTEN_BRONZE = register("molten_bronze");
    public static final FluidEntry MOLTEN_STEEL = register("molten_steel");
    public static final FluidEntry MOLTEN_NETHERSTEEL = register("molten_nethersteel");

    private static FluidEntry register(String name) {
        FluidEntry entry = new FluidEntry();
        entry.still = Registry.register(BuiltInRegistries.FLUID, CreateBigCannons.resource(name), entry.still);
        entry.flowing = Registry.register(BuiltInRegistries.FLUID, CreateBigCannons.resource("flowing_" + name), entry.flowing);
        return entry;
    }

    /** cast_iron, bronze, steel or nethersteel, or null for anything else. */
    public static String metalOf(Fluid fluid) {
        if (fluid == MOLTEN_CAST_IRON.still) return "cast_iron";
        if (fluid == MOLTEN_BRONZE.still) return "bronze";
        if (fluid == MOLTEN_STEEL.still) return "steel";
        if (fluid == MOLTEN_NETHERSTEEL.still) return "nethersteel";
        return null;
    }

    public static void load() {
    }
}
