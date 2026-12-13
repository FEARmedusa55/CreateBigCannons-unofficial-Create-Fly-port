package rbasamoyai.createbigcannons.munitions.fuzes;

import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;

/** May go off on hitting or glancing off something, from the nose or the base. */
public class InertiaFuzeItem extends FuzeItem {
    public InertiaFuzeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onProjectileImpact(ItemStack stack, AbstractCannonProjectile projectile,
                                      AbstractCannonProjectile.ImpactResult result, boolean baseFuze) {
        if (result.shouldRemove()) return false;
        int durability = stack.getOrDefault(CBCDataComponents.FUZE_DAMAGE, CBCDefaults.INERTIA_FUZE_DURABILITY);
        if (durability > 0) stack.set(CBCDataComponents.FUZE_DAMAGE, --durability);
        if (durability == 0) return false;
        return projectile.level().getRandom().nextFloat() < CBCDefaults.INERTIA_FUZE_DETONATION_CHANCE;
    }
}
