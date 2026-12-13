package rbasamoyai.createbigcannons.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import rbasamoyai.createbigcannons.CreateBigCannons;

/** Explains casting, boring and the other steps that have no recipe view. */
@JeiPlugin
public class CBCJeiPlugin implements IModPlugin {
    private static final String[] METALS = {"cast_iron", "bronze", "steel", "nethersteel"};
    private static final String[] SIZES = {"very_small", "small", "medium", "large", "very_large"};

    @Override
    public Identifier getPluginUid() {
        return CreateBigCannons.resource("jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        CreateBigCannons.LOGGER.info("Adding Big Cannons pages to JEI");
        for (String metal : METALS) {
            cast(registration, "unbored_" + metal + "_cannon_barrel", metal, "very_small");
            cast(registration, "unbored_" + metal + "_cannon_chamber", metal, "medium");
            cast(registration, metal + "_cannon_end", metal, "cannon_end");
            cast(registration, "unbored_" + metal + "_sliding_breech", metal, "sliding_breech");
            cast(registration, "unbored_" + metal + "_screw_breech", metal, "screw_breech");
            for (String part : new String[]{"barrel", "breech", "recoil_spring"}) {
                cast(registration, "unbored_" + metal + "_autocannon_" + part, metal, "autocannon_" + part);
            }
            for (String size : SIZES) {
                cast(registration, "unbored_" + size + "_" + metal + "_cannon_layer", metal, size);
                info(registration, size + "_" + metal + "_cannon_layer", "bore", "layers");
            }
            info(registration, metal + "_cannon_barrel", "bore");
            info(registration, metal + "_cannon_chamber", "bore");
            info(registration, metal + "_autocannon_barrel", "bore", "autocannon");
            info(registration, metal + "_sliding_breech", "sliding");
            info(registration, metal + "_screw_breech", "screw");
            info(registration, metal + "_autocannon_breech", "auto_breech", "autocannon");
            info(registration, metal + "_autocannon_recoil_spring", "spring");
            info(registration, metal + "_cannon_end", "cannon");
        }
        for (String metal : new String[]{"steel", "nethersteel"}) {
            for (String part : new String[]{"cannon_barrel", "cannon_chamber"}) {
                info(registration, metal + "_" + part, "layers");
                info(registration, "built_up_" + metal + "_" + part, "layers");
            }
            info(registration, "thick_" + metal + "_cannon_chamber", "layers");
        }
        info(registration, "cannon_mount", "cannon");
        info(registration, "autocannon_cartridge", "combine");
        info(registration, "flak_autocannon_round", "combine");
        info(registration, "he_shell", "combine");
        info(registration, "shrapnel_shell", "combine");
        info(registration, "ap_shell", "combine");
    }

    private static Item item(String name) {
        return BuiltInRegistries.ITEM.getValue(CreateBigCannons.resource(name));
    }

    private static boolean exists(String name) {
        return BuiltInRegistries.ITEM.containsKey(CreateBigCannons.resource(name));
    }

    private static void cast(IRecipeRegistration registration, String name, String metal, String mould) {
        // the original has no soft-metal layers or screw breeches, and only steel and better gets layers
        boolean soft = metal.equals("cast_iron") || metal.equals("bronze");
        if (!exists(name) || soft && name.endsWith("_cannon_layer")) return;
        registration.addIngredientInfo(item(name), Component.translatable("jei.createbigcannons.cast",
                Component.translatable("block.createbigcannons.molten_" + metal),
                Component.translatable("block.createbigcannons." + mould + "_cast_mould")));
    }

    private static void info(IRecipeRegistration registration, String name, String... keys) {
        if (!exists(name)) return;
        for (String key : keys) {
            registration.addIngredientInfo(item(name), Component.translatable("jei.createbigcannons." + key));
        }
    }
}
