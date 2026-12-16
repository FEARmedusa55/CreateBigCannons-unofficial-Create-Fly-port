package rbasamoyai.createbigcannons.index;

import rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell.FluidFill;
import com.mojang.serialization.Codec;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import rbasamoyai.createbigcannons.CreateBigCannons;

public class CBCDataComponents {
    /** A propellant bag that got wet. It is weaker until placed and dried. */
    public static final DataComponentType<Boolean> DAMP = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            CreateBigCannons.resource("damp"),
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    /** The fuze screwed into a shell. */
    public static final DataComponentType<ItemContainerContents> FUZE = register("fuze",
            DataComponentType.<ItemContainerContents>builder().persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC));
    /** The round in an autocannon cartridge. */
    public static final DataComponentType<ItemContainerContents> PROJECTILE = register("projectile",
            DataComponentType.<ItemContainerContents>builder().persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC));
    public static final DataComponentType<FluidFill> FLUID_FILL = register("fluid_fill",
            DataComponentType.<FluidFill>builder().persistent(FluidFill.CODEC).networkSynchronized(FluidFill.STREAM_CODEC));
    public static final DataComponentType<Boolean> TRACER = register("tracer",
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    /** How many levels of nitropowder a big cartridge holds. */
    public static final DataComponentType<Integer> POWER = integer("power");
    /** The first of the two sections a cannon welder is joining. */
    public static final DataComponentType<net.minecraft.core.BlockPos> WELD_POS = register("weld_pos",
            DataComponentType.<net.minecraft.core.BlockPos>builder().persistent(net.minecraft.core.BlockPos.CODEC)
                    .networkSynchronized(net.minecraft.core.BlockPos.STREAM_CODEC));
    public static final DataComponentType<Integer> FUZE_TIMER = integer("fuze_timer");
    public static final DataComponentType<Integer> DETONATION_DISTANCE = integer("detonation_distance");
    public static final DataComponentType<Integer> FUZE_DAMAGE = integer("fuze_damage");
    public static final DataComponentType<Integer> AIR_TIME = integer("air_time");
    public static final DataComponentType<Boolean> ARMED = register("armed",
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    private static DataComponentType<Integer> integer(String name) {
        return register(name, DataComponentType.<Integer>builder().persistent(Codec.INT)
                .networkSynchronized(ByteBufCodecs.VAR_INT));
    }

    private static <T> DataComponentType<T> register(String name, DataComponentType.Builder<T> builder) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, CreateBigCannons.resource(name), builder.build());
    }

    public static void load() {
    }
}
