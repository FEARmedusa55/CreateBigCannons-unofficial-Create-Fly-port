package rbasamoyai.createbigcannons.munitions.fuzes;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A fuze with one number, set from a menu by using it. */
public abstract class SettableFuzeItem extends FuzeItem {
    protected SettableFuzeItem(Properties properties) {
        super(properties);
    }

    public abstract DataComponentType<Integer> setting();

    protected abstract MenuType<FuzeSettingMenu> menuType();

    public abstract int maxSetting();

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !player.mayBuild()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            int value = stack.getOrDefault(this.setting(), 1);
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, opener) -> new FuzeSettingMenu(this.menuType(), id, value), stack.getHoverName()));
        }
        return InteractionResult.SUCCESS;
    }
}
