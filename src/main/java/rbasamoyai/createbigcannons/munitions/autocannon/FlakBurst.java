package rbasamoyai.createbigcannons.munitions.autocannon;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.munitions.CannonDamageSource;
import rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelBurst;

public class FlakBurst extends ShrapnelBurst {
    public FlakBurst(EntityType<? extends FlakBurst> type, Level level) {
        super(type, level);
    }

    @Override
    protected float damage() {
        return 6;
    }

    @Override
    protected double mass() {
        return 0.75;
    }

    @Override
    protected int getLifetime() {
        return 5;
    }

    @Override
    protected ResourceKey<DamageType> damageType() {
        return CannonDamageSource.FLAK;
    }
}
