package rbasamoyai.createbigcannons.munitions;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.CreateBigCannons;

public class CannonDamageSource extends DamageSource {
    public static final ResourceKey<DamageType> CANNON_PROJECTILE = key("cannon_projectile");
    public static final ResourceKey<DamageType> BIG_CANNON_PROJECTILE = key("big_cannon_projectile");
    public static final ResourceKey<DamageType> SHRAPNEL = key("shrapnel");

    public static final ResourceKey<DamageType> GRAPESHOT = key("grapeshot");

    public static final ResourceKey<DamageType> FLAK = key("flak");

    private final boolean bypassArmor;

    private CannonDamageSource(Level level, ResourceKey<DamageType> type, boolean bypassArmor) {
        super(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type));
        this.bypassArmor = bypassArmor;
    }

    public static CannonDamageSource of(Level level, ResourceKey<DamageType> type, boolean bypassArmor) {
        return new CannonDamageSource(level, type, bypassArmor);
    }

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, CreateBigCannons.resource(name));
    }

    @Override
    public boolean is(TagKey<DamageType> tag) {
        if (tag.equals(DamageTypeTags.BYPASSES_ARMOR)) return this.bypassArmor;
        return super.is(tag);
    }
}
