package rbasamoyai.createbigcannons.munitions.autocannon;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.index.CBCItems;

/** Named after the round in it, since every stage of a cartridge looks much the same. */
public class AutocannonCartridgeItem extends Item {
    public AutocannonCartridgeItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ItemStack round = AutocannonAmmo.roundIn(stack);
        String kind = round.is(CBCItems.AP_AUTOCANNON_ROUND) ? "ap" : round.is(CBCItems.FLAK_AUTOCANNON_ROUND) ? "flak" : "no_round";
        return Component.translatable("item.createbigcannons.autocannon_cartridge." + kind);
    }
}
