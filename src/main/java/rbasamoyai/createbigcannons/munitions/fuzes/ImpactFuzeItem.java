package rbasamoyai.createbigcannons.munitions.fuzes;

import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;

/** A nose fuze that may go off on hitting something, and wears out after a few hits. */
public class ImpactFuzeItem extends FuzeItem {
    public ImpactFuzeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onProjectileImpact(ItemStack stack, AbstractCannonProjectile projectile,
                                      AbstractCannonProjectile.ImpactResult result, boolean baseFuze) {
        if (baseFuze || result.shouldRemove()
                || result.outcome() == AbstractCannonProjectile.ImpactResult.Outcome.BOUNCE) return false;
        int durability = stack.getOrDefault(CBCDataComponents.FUZE_DAMAGE, CBCDefaults.IMPACT_FUZE_DURABILITY);
        if (durability > 0) stack.set(CBCDataComponents.FUZE_DAMAGE, --durability);
        if (durability == 0) return false;
        return projectile.level().getRandom().nextFloat() < CBCDefaults.IMPACT_FUZE_DETONATION_CHANCE;
    }
}
