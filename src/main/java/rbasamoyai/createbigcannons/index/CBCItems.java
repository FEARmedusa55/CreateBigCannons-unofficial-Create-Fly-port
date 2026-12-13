package rbasamoyai.createbigcannons.index;

import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonCartridgeItem;
import com.zurrtum.create.content.processing.sequenced.SequencedAssemblyItem;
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
    public static final Item AUTOCANNON_CARTRIDGE = register("autocannon_cartridge", AutocannonCartridgeItem::new);
    public static final Item EMPTY_AUTOCANNON_CARTRIDGE = register("empty_autocannon_cartridge", Item::new);
    public static final Item FILLED_AUTOCANNON_CARTRIDGE = register("filled_autocannon_cartridge", Item::new);
    public static final Item AP_AUTOCANNON_ROUND = register("ap_autocannon_round", Item::new);
    public static final Item FLAK_AUTOCANNON_ROUND = register("flak_autocannon_round", FlakRoundItem::new);
    public static final Item MACHINE_GUN_ROUND = register("machine_gun_round", Item::new);
    public static final Item EMPTY_MACHINE_GUN_ROUND = register("empty_machine_gun_round", Item::new);
    public static final Item AUTOCANNON_AMMO_CONTAINER = register("autocannon_ammo_container",
            p -> new AutocannonAmmoContainerItem(p.stacksTo(1)));

    public static final Item GUNPOWDER_PINCH = register("gunpowder_pinch", Item::new);
    public static final Item AUTOCANNON_CARTRIDGE_SHEET = register("autocannon_cartridge_sheet", Item::new);
    public static final Item SPRING_WIRE = register("spring_wire", Item::new);
    public static final Item CAST_IRON_EXTRACTOR = register("cast_iron_autocannon_breech_extractor", Item::new);
    public static final Item BRONZE_EXTRACTOR = register("bronze_autocannon_breech_extractor", Item::new);
    public static final Item STEEL_EXTRACTOR = register("steel_autocannon_breech_extractor", Item::new);

    static {
        for (String name : new String[]{"partially_formed_autocannon_cartridge", "partially_filled_autocannon_cartridge",
                "partially_assembled_machine_gun_round", "partial_recoil_spring",
                "partial_cast_iron_autocannon_breech_extractor"}) {
            register(name, SequencedAssemblyItem::new);
        }
    }

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
    }

    /** In creative tab order. */
    public static Item[] all() {
        return new Item[]{GUNPOWDER_PINCH, AUTOCANNON_CARTRIDGE_SHEET, SPRING_WIRE, CAST_IRON_EXTRACTOR,
                BRONZE_EXTRACTOR, STEEL_EXTRACTOR, EMPTY_AUTOCANNON_CARTRIDGE, FILLED_AUTOCANNON_CARTRIDGE, AP_AUTOCANNON_ROUND,
                FLAK_AUTOCANNON_ROUND, AUTOCANNON_CARTRIDGE, EMPTY_MACHINE_GUN_ROUND, MACHINE_GUN_ROUND,
                AUTOCANNON_AMMO_CONTAINER};
    }
}
