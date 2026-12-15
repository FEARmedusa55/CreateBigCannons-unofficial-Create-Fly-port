package rbasamoyai.createbigcannons.munitions.big_cannon.propellant;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import rbasamoyai.createbigcannons.index.CBCDataComponents;

/** A big cartridge: a bag that holds up to {@link #MAX_POWER} levels of nitropowder. */
public class BigCartridgeBlockItem extends BlockItem {
    public static final int MAX_POWER = 4;

    public BigCartridgeBlockItem(BigCartridgeBlock block, Properties properties) {
        super(block, properties);
    }

    public static int getPower(ItemStack stack) {
        return stack.getOrDefault(CBCDataComponents.POWER, 0);
    }

    public static ItemStack withPower(Item item, int power) {
        ItemStack stack = new ItemStack(item);
        if (power > 0) stack.set(CBCDataComponents.POWER, power);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        lines.accept(Component.translatable("block.createbigcannons.propellant.tooltip.power")
                .append(Component.literal(": " + getPower(stack) + " / " + MAX_POWER)).withStyle(ChatFormatting.GRAY));
        if (stack.getOrDefault(CBCDataComponents.DAMP, false)) {
            lines.accept(Component.translatable("block.createbigcannons.propellant.tooltip.damp").withStyle(ChatFormatting.BLUE));
        }
    }
}
