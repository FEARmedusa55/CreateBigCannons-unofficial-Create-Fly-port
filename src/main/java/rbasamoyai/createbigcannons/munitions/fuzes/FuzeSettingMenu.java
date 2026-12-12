package rbasamoyai.createbigcannons.munitions.fuzes;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** No slots: the number is sent to the client as menu data and back as a menu button. */
public class FuzeSettingMenu extends AbstractContainerMenu {
    private final DataSlot value = DataSlot.standalone();

    public FuzeSettingMenu(MenuType<FuzeSettingMenu> type, int containerId, int value) {
        super(type, containerId);
        this.value.set(value);
        this.addDataSlot(this.value);
    }

    public int value() {
        return this.value.get();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof SettableFuzeItem fuze)) return false;
        int set = Mth.clamp(id, 1, fuze.maxSetting());
        this.value.set(set);
        stack.set(fuze.setting(), set);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getMainHandItem().getItem() instanceof SettableFuzeItem;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
