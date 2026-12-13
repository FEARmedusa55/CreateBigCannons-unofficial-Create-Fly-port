package rbasamoyai.createbigcannons.cannons.autocannon;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class AutocannonBlockItem extends BlockItem {
    public AutocannonBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        InteractionResult result = super.place(context);
        if (result.consumesAction() && !context.getLevel().isClientSide()) {
            AutocannonBaseBlock.connect(context.getLevel(), context.getClickedPos());
        }
        return result;
    }
}
