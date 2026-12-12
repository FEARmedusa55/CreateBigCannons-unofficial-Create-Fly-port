package rbasamoyai.createbigcannons.munitions.fuzes;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCMenuTypes;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;

/** Goes off a set time after firing. */
public class TimedFuzeItem extends SettableFuzeItem {
    public TimedFuzeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onProjectileTick(ItemStack stack, AbstractCannonProjectile projectile) {
        if (!stack.has(CBCDataComponents.FUZE_TIMER)) return true;
        int timer = stack.getOrDefault(CBCDataComponents.FUZE_TIMER, 0) - 1;
        stack.set(CBCDataComponents.FUZE_TIMER, timer);
        return timer <= 0;
    }

    @Override
    public boolean canLingerInGround(ItemStack stack) {
        return stack.has(CBCDataComponents.FUZE_TIMER);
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
