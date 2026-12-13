package rbasamoyai.createbigcannons.munitions.big_cannon.grapeshot;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.munitions.CannonDamageSource;
import rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelBurst;

/** Fewer but heavier balls than shrapnel. */
public class GrapeshotBurst extends ShrapnelBurst {
    public GrapeshotBurst(EntityType<? extends GrapeshotBurst> type, Level level) {
        super(type, level);
    }

    @Override
    protected float damage() {
        return 15;
    }

    @Override
    protected double mass() {
        return 1.5;
    }

    @Override
    protected ResourceKey<DamageType> damageType() {
        return CannonDamageSource.GRAPESHOT;
    }
}
