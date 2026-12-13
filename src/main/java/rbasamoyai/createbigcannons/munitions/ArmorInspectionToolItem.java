package rbasamoyai.createbigcannons.munitions;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/** Says how much armour the block it is used on has. */
public class ArmorInspectionToolItem extends Item {
    public ArmorInspectionToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && !context.getLevel().isClientSide()) {
            BlockState state = context.getLevel().getBlockState(context.getClickedPos());
            BlockArmor armor = BlockArmor.of(context.getLevel(), context.getClickedPos(), state);
            player.sendOverlayMessage(state.getBlock().getName().copy().append(Component.literal(
                    String.format(": toughness %.1f, hardness %.2f", armor.toughness(), armor.hardness()))));
        }
        return InteractionResult.SUCCESS;
    }
}
