package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.catnip.lang.FontHelper;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.KineticStats;
import com.zurrtum.create.client.foundation.item.TooltipHelper;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonMaterial;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterialProperties;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/** The "hold Shift" descriptions on items. Wearing goggles turns a cannon's bars into numbers. */
final class ItemInfo {
    private static final FontHelper.Palette PALETTE = FontHelper.Palette.STANDARD_CREATE;
    private static final String ROOT = CreateBigCannons.MOD_ID + ".";

    static void register() {
        for (Item item : BuiltInRegistries.ITEM) {
            if (!BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(CreateBigCannons.MOD_ID)) continue;
            TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, PALETTE)
                    .andThen(TooltipModifier.mapNull(KineticStats.create(item))));
        }
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            Minecraft client = Minecraft.getInstance();
            boolean goggles = client.player != null
                    && com.zurrtum.create.content.equipment.goggles.GogglesItem.isWearingGoggles(client.player);
            add(stack, lines, client.hasShiftDown(), goggles);
        });
    }

    static void add(ItemStack stack, List<Component> lines, boolean shift, boolean goggles) {
        Block block = stack.getItem() instanceof BlockItem blockItem ? blockItem.getBlock() : null;
        List<Component> more = new ArrayList<>();
        if (block instanceof BigCannonBlock cannon) {
            lines.add(TooltipHelper.holdShift(PALETTE, shift));
            if (shift) bigCannon(more, cannon, block, goggles);
        } else if (block instanceof AutocannonBaseBlock autocannon) {
            lines.add(TooltipHelper.holdShift(PALETTE, shift));
            if (shift) autocannon(more, autocannon.material(), goggles);
        } else if (shift) {
            other(more, stack, block);
        }
        lines.addAll(more);
    }

    private static void heading(List<Component> lines, String key) {
        lines.add(Component.literal(" " + I18n.get(key)).withStyle(ChatFormatting.GRAY));
    }

    private static void text(List<Component> lines, String key, Object... args) {
        lines.addAll(TooltipHelper.cutStringTextComponent(I18n.get(key, args), PALETTE.primary(), PALETTE.highlight(), 2));
    }

    private static void labelled(List<Component> lines, String key, String valueKey, Object... args) {
        lines.add(Component.literal(I18n.get(key)).withStyle(ChatFormatting.GRAY));
        text(lines, valueKey, args);
    }

    /** Without goggles: a rough bar out of five. */
    private static Component bar(int outOfFive, boolean invertColor) {
        int value = invertColor ? 5 - outOfFive : outOfFive;
        ChatFormatting color = switch (value) {
            case 0, 1 -> ChatFormatting.RED;
            case 2, 3 -> ChatFormatting.GOLD;
            case 4, 5 -> ChatFormatting.YELLOW;
            default -> ChatFormatting.DARK_GRAY;
        };
        return Component.literal(" " + TooltipHelper.makeProgressBar(5, outOfFive)).withStyle(color);
    }

    private static int outOfFive(float strength) {
        float most = rbasamoyai.createbigcannons.index.CBCBigCannonMaterials.NETHERSTEEL.properties().maxSafePropellantStress();
        return Mth.ceil(Math.min(strength / most * 5, 5));
    }

    private static void bigCannon(List<Component> lines, BigCannonBlock cannon, Block block, boolean goggles) {
        String key = "block." + ROOT + "cannon.tooltip";
        BigCannonMaterialProperties material = cannon.getCannonMaterial().properties();
        lines.add(Component.literal(I18n.get(key + ".materialProperties")).withStyle(ChatFormatting.GRAY));

        heading(lines, key + ".strength");
        int strength = material.maxSafePropellantStress();
        if (goggles) {
            text(lines, key + ".strength.goggles",
                    strength > 1000 ? I18n.get(key + ".strength.unlimited") : String.format("%.2f", (float) strength));
        } else {
            lines.add(bar(outOfFive(strength), false));
        }

        double minimum = material.minimumVelocityPerBarrel();
        heading(lines, key + ".cannonJamming");
        if (goggles) text(lines, key + ".cannonJamming.goggles", String.format("%.2f", minimum * 20));
        else lines.add(bar(minimum < 1 ? 0 : Mth.ceil(minimum * 5 / 6), false));

        float weight = material.weight();
        heading(lines, key + ".weightImpact");
        if (goggles) text(lines, key + ".weightImpact.goggles", String.format("%.2f", weight));
        else lines.add(bar(weight < 1 ? 0 : (int) (weight * 0.5f), true));

        if (cannon.getDefaultOpeningType() == BigCannonEnd.CLOSED) {
            heading(lines, key + ".breechStrength");
            int breech = CBCBlocks.breechStrength(block, strength);
            if (goggles) text(lines, key + ".breechStrength.desc", breech);
            else lines.add(bar(outOfFive(breech), false));
        }

        heading(lines, key + ".onFailure");
        text(lines, key + (material.failureMode() == BigCannonMaterialProperties.FailureMode.RUPTURE
                ? ".onFailure.rupture" : ".onFailure.fragment"));
    }

    private static void autocannon(List<Component> lines, AutocannonMaterial material, boolean goggles) {
        String key = "block." + ROOT + "autocannon.tooltip";
        lines.add(Component.literal(I18n.get(key + ".materialProperties")).withStyle(ChatFormatting.GRAY));
        int length = material.maxBarrelLength();
        heading(lines, key + ".maxBarrelLength");
        if (goggles) text(lines, key + ".maxBarrelLength.goggles", length + 1);
        else lines.add(bar(length == 0 ? 0 : (length - 1) / 2 + 1, false));
        float weight = material.weight();
        heading(lines, key + ".weightImpact");
        if (goggles) text(lines, key + ".weightImpact.goggles", String.format("%.2f", weight));
        else lines.add(bar(weight < 1 ? 0 : Mth.ceil(weight), true));
    }

    /** Numbers for propellant, loading tools, impact fuzes, mortar stones and the carriage. */
    private static void other(List<Component> lines, ItemStack stack, Block block) {
        Item item = stack.getItem();
        String name = item.getDescriptionId() + ".tooltip.";
        if (block == CBCBlocks.POWDER_CHARGE) {
            String key = "block." + ROOT + "propellant.tooltip.added_";
            labelled(lines, key + "muzzle_velocity", key + "muzzle_velocity.value",
                    String.format("%+.2f", CBCDefaults.CHARGE_STRENGTH * 20));
            labelled(lines, key + "stress", key + "stress.value", String.format("%+.2f", CBCDefaults.CHARGE_STRESS));
        } else if (block == CBCBlocks.MORTAR_STONE) {
            labelled(lines, name + "maximumCharges", name + "maximumCharges.value", String.format("%.2f", 6 * 20f));
        } else if (named(item, "ram_rod")) {
            labelled(lines, name + "pushStrength", name + "pushStrength.value", CBCDefaults.RAM_ROD_STRENGTH);
            labelled(lines, name + "reach", name + "reach.value", CBCDefaults.RAM_ROD_REACH);
            labelled(lines, name + "deployerCanUse", name + "deployerCanUse.yes");
        } else if (named(item, "worm")) {
            labelled(lines, name + "reach", name + "reach.value", CBCDefaults.RAM_ROD_REACH);
            labelled(lines, name + "deployerCanUse", name + "deployerCanUse.yes");
        } else if (block == CBCBlocks.CANNON_CARRIAGE) {
            Minecraft client = Minecraft.getInstance();
            String key = "block." + ROOT + "cannon_carriage.tooltip.";
            text(lines, key + "keyPressed", client.options.keyAttack.getTranslatedKeyMessage().getString());
            text(lines, key + "fireCannon");
            text(lines, key + "keyPressed", CannonControls.PITCH.getTranslatedKeyMessage().getString());
            text(lines, key + "pitchMode");
        } else {
            fuze(lines, item, name);
        }
    }

    private static boolean named(Item item, String name) {
        return BuiltInRegistries.ITEM.getKey(item).getPath().equals(name);
    }

    private static void fuze(List<Component> lines, Item item, String name) {
        String id = BuiltInRegistries.ITEM.getKey(item).getPath();
        boolean inertia = id.endsWith("inertia_fuze");
        if (!inertia && !id.endsWith("impact_fuze")) return;
        float chance = inertia ? CBCDefaults.INERTIA_FUZE_DETONATION_CHANCE : CBCDefaults.IMPACT_FUZE_DETONATION_CHANCE;
        int durability = inertia ? CBCDefaults.INERTIA_FUZE_DURABILITY : CBCDefaults.IMPACT_FUZE_DURABILITY;
        labelled(lines, name + "chance", name + "chance.value", (int) (chance * 100));
        labelled(lines, name + "durability", name + "durability.value", durability);
    }
}
