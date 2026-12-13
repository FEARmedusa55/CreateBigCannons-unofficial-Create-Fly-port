package rbasamoyai.createbigcannons.munitions.autocannon;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/** Nine slots of rounds to clip onto a breech. */
public class AutocannonAmmoContainerItem extends Item {
    public AutocannonAmmoContainerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack held = player.getItemInHand(hand);
            NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
            held.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
            SimpleContainer container = new SimpleContainer(items.toArray(ItemStack[]::new)) {
                @Override
                public void setChanged() {
                    super.setChanged();
                    for (int slot = 0; slot < this.getContainerSize(); ++slot) {
                        if (!(this.getItem(slot).getItem() instanceof AutocannonAmmoContainerItem)) continue;
                        ItemStack nested = this.removeItemNoUpdate(slot);
                        if (!player.getInventory().add(nested)) player.drop(nested, false, net.minecraft.util.Prediction.SERVER_ONLY);
                    }
                    held.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
                }

                /** Closes if the container itself leaves the hand. */
                @Override
                public boolean stillValid(Player viewer) {
                    return viewer.getMainHandItem() == held;
                }
            };
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, viewer) -> new ChestMenu(MenuType.GENERIC_9x1, id, inventory, container, 1),
                    held.getHoverName()));
        }
        return InteractionResult.SUCCESS;
    }
}
