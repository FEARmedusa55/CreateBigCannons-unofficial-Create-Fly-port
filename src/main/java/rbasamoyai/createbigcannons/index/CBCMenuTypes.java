package rbasamoyai.createbigcannons.index;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeSettingMenu;

public class CBCMenuTypes {
    public static final MenuType<FuzeSettingMenu> SET_TIMED_FUZE = register("set_timed_fuze",
            new MenuType<>((id, inventory) -> new FuzeSettingMenu(CBCMenuTypes.SET_TIMED_FUZE, id, 0),
                    FeatureFlags.DEFAULT_FLAGS));
    public static final MenuType<FuzeSettingMenu> SET_PROXIMITY_FUZE = register("set_proximity_fuze",
            new MenuType<>((id, inventory) -> new FuzeSettingMenu(CBCMenuTypes.SET_PROXIMITY_FUZE, id, 0),
                    FeatureFlags.DEFAULT_FLAGS));

    private static MenuType<FuzeSettingMenu> register(String name, MenuType<FuzeSettingMenu> type) {
        return Registry.register(BuiltInRegistries.MENU, CreateBigCannons.resource(name), type);
    }

    public static void load() {
    }
}
