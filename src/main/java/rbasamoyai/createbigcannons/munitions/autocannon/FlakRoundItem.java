package rbasamoyai.createbigcannons.munitions.autocannon;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;

/** A flak round is fuzed by using it with a fuze in the other hand, before it goes into a cartridge. */
public class FlakRoundItem extends Item {
    public FlakRoundItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack round = player.getItemInHand(hand);
        ItemStack fuze = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!(fuze.getItem() instanceof FuzeItem) || round.has(CBCDataComponents.FUZE)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack fuzed = round.split(1);
            fuzed.set(CBCDataComponents.FUZE, ItemContainerContents.fromItems(java.util.List.of(fuze.copyWithCount(1))));
            if (!player.isCreative()) fuze.shrink(1);
            if (!player.addItem(fuzed)) player.drop(fuzed, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        return InteractionResult.SUCCESS;
    }
}
