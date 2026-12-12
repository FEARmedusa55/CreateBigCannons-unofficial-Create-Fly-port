package rbasamoyai.createbigcannons.index;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import rbasamoyai.createbigcannons.CreateBigCannons;

public class CBCSounds {
    public static final SoundEvent FIRE_BIG_CANNON = register("fire_big_cannon");

    private static SoundEvent register(String name) {
        Identifier id = CreateBigCannons.resource(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void load() {
    }
}
