package rbasamoyai.createbigcannons.index;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonAmmoContainerItem;
import rbasamoyai.createbigcannons.munitions.autocannon.FlakRoundItem;

/** The autocannon's ammunition. The other items are still registered with the blocks. */
public class CBCItems {
    public static final Item AUTOCANNON_CARTRIDGE = register("autocannon_cartridge", Item::new);
    public static final Item EMPTY_AUTOCANNON_CARTRIDGE = register("empty_autocannon_cartridge", Item::new);
    public static final Item FILLED_AUTOCANNON_CARTRIDGE = register("filled_autocannon_cartridge", Item::new);
    public static final Item AP_AUTOCANNON_ROUND = register("ap_autocannon_round", Item::new);
    public static final Item FLAK_AUTOCANNON_ROUND = register("flak_autocannon_round", FlakRoundItem::new);
    public static final Item MACHINE_GUN_ROUND = register("machine_gun_round", Item::new);
    public static final Item EMPTY_MACHINE_GUN_ROUND = register("empty_machine_gun_round", Item::new);
    public static final Item AUTOCANNON_AMMO_CONTAINER = register("autocannon_ammo_container",
            p -> new AutocannonAmmoContainerItem(p.stacksTo(1)));

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
    }

    /** In creative tab order. */
    public static Item[] all() {
        return new Item[]{EMPTY_AUTOCANNON_CARTRIDGE, FILLED_AUTOCANNON_CARTRIDGE, AP_AUTOCANNON_ROUND,
                FLAK_AUTOCANNON_ROUND, AUTOCANNON_CARTRIDGE, EMPTY_MACHINE_GUN_ROUND, MACHINE_GUN_ROUND,
                AUTOCANNON_AMMO_CONTAINER};
    }
}
