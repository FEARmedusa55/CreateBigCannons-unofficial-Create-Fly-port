package rbasamoyai.createbigcannons.client;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.fuzes.ProximityFuzeItem;
import rbasamoyai.createbigcannons.munitions.fuzes.TimedFuzeItem;

/** Says what a shell is fuzed with and how a fuze is set. */
class ShellTooltips {
    static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (stack.getOrDefault(CBCDataComponents.TRACER, false)) {
                lines.add(Component.literal("Tracer").withStyle(ChatFormatting.GOLD));
            }
            var fill = stack.get(CBCDataComponents.FLUID_FILL);
            if (fill != null) {
                lines.add(net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering.getTooltip(fill.fluid()).get(0)
                        .copy().append(" " + fill.amount() / 81 + " mB").withStyle(ChatFormatting.AQUA));
            }
            Component setting = setting(stack);
            if (setting != null) lines.add(setting.copy().withStyle(ChatFormatting.GRAY));
            ItemStack fuze = stack.getOrDefault(CBCDataComponents.FUZE, ItemContainerContents.EMPTY).copyOne();
            if (fuze.isEmpty()) return;
            lines.add(Component.translatable("block.createbigcannons.shell.tooltip.fuze")
                    .append(" ").append(fuze.getHoverName()).withStyle(ChatFormatting.YELLOW));
            Component inside = setting(fuze);
            if (inside != null) lines.add(inside.copy().withStyle(ChatFormatting.GRAY));
        });
    }

    private static Component setting(ItemStack stack) {
        if (stack.getItem() instanceof TimedFuzeItem) {
            int time = stack.getOrDefault(CBCDataComponents.FUZE_TIMER, 20);
            return Component.translatable("createbigcannons.gui.set_timed_fuze.time", time / 20, time % 20);
        }
        if (stack.getItem() instanceof ProximityFuzeItem) {
            return Component.translatable("createbigcannons.gui.set_proximity_fuze.distance",
                    stack.getOrDefault(CBCDataComponents.DETONATION_DISTANCE, 1));
        }
        return null;
    }
}
