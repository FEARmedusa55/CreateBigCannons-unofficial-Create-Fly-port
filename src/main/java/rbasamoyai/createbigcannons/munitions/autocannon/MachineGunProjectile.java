package rbasamoyai.createbigcannons.munitions.autocannon;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;

public class MachineGunProjectile extends AbstractAutocannonProjectile {
    public MachineGunProjectile(EntityType<? extends MachineGunProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.MACHINE_GUN_AUTOCANNON;
    }
}
