package rbasamoyai.createbigcannons.index;

import com.mojang.serialization.Codec;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import rbasamoyai.createbigcannons.CreateBigCannons;

public class CBCDataComponents {
    /** A propellant bag that got wet. It is weaker until placed and dried. */
    public static final DataComponentType<Boolean> DAMP = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            CreateBigCannons.resource("damp"),
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    public static void load() {
    }
}
