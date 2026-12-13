package rbasamoyai.createbigcannons.munitions.autocannon;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;

public class APProjectile extends AbstractAutocannonProjectile {
    public APProjectile(EntityType<? extends APProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.AP_AUTOCANNON;
    }
}
