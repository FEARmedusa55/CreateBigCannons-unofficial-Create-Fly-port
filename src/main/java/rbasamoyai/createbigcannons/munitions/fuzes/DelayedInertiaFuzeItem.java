package rbasamoyai.createbigcannons.munitions.fuzes;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCMenuTypes;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;

/** Starts its timer on hitting something, from the nose or the base. */
public class DelayedInertiaFuzeItem extends SettableFuzeItem {
    public DelayedInertiaFuzeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onProjectileImpact(ItemStack stack, AbstractCannonProjectile projectile,
                                      AbstractCannonProjectile.ImpactResult result, boolean baseFuze) {
        if (result.shouldRemove() || result.outcome() == AbstractCannonProjectile.ImpactResult.Outcome.BOUNCE
                || stack.has(CBCDataComponents.ARMED)) return false;
        int durability = stack.getOrDefault(CBCDataComponents.FUZE_DAMAGE, CBCDefaults.INERTIA_FUZE_DURABILITY);
        if (durability <= 0) return false;
        stack.set(CBCDataComponents.FUZE_DAMAGE, durability - 1);
        if (projectile.level().getRandom().nextFloat() < CBCDefaults.INERTIA_FUZE_DETONATION_CHANCE) {
            stack.set(CBCDataComponents.ARMED, true);
        }
        return false;
    }

    @Override
    public boolean onProjectileTick(ItemStack stack, AbstractCannonProjectile projectile) {
        if (!stack.has(CBCDataComponents.ARMED)) return false;
        int timer = stack.getOrDefault(CBCDataComponents.FUZE_TIMER, 20) - 1;
        stack.set(CBCDataComponents.FUZE_TIMER, timer);
        return timer <= 0;
    }

    @Override
    public boolean canLingerInGround(ItemStack stack) {
        return stack.has(CBCDataComponents.ARMED);
    }

    @Override
    public DataComponentType<Integer> setting() {
        return CBCDataComponents.FUZE_TIMER;
    }

    @Override
    protected MenuType<FuzeSettingMenu> menuType() {
        return CBCMenuTypes.SET_TIMED_FUZE;
    }

    @Override
    public int maxSetting() {
        return 500;
    }
}
