package rbasamoyai.createbigcannons.cannons.big_cannons;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class BigCannonBlockItem extends BlockItem {
    public BigCannonBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        InteractionResult result = super.place(context);
        Player player = context.getPlayer();
        if (result.consumesAction() && player != null && this.getBlock() instanceof BigCannonBlock cannon
                && (cannon.getCannonMaterial().properties().connectsInSurvival() || player.isCreative())) {
            BigCannonBlock.onPlace(context.getLevel(), context.getClickedPos());
        }
        return result;
    }
}
