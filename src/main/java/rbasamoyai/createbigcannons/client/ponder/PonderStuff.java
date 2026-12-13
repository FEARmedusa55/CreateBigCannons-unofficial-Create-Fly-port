package rbasamoyai.createbigcannons.client.ponder;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCItems;

/** Things the scenes name that the port only registers by id. */
class PonderStuff {
    static Item item(String name) {
        return BuiltInRegistries.ITEM.getValue(CreateBigCannons.resource(name));
    }

    static Block block(String name) {
        return BuiltInRegistries.BLOCK.getValue(CreateBigCannons.resource(name));
    }

    static ItemStack cartridge(Item round) {
        ItemStack cartridge = new ItemStack(CBCItems.AUTOCANNON_CARTRIDGE);
        cartridge.set(CBCDataComponents.PROJECTILE, ItemContainerContents.fromItems(List.of(new ItemStack(round))));
        return cartridge;
    }
}
