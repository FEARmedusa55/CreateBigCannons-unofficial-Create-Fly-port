package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.sounds.SoundSource;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlock;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;

/** Turns a sliding breech into a quick-firing one. A wrench turns it back. */
public class QuickfiringMechanismItem extends Item {
    public QuickfiringMechanismItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof SlidingBreechBlock sliding)) return super.useOn(context);
        BlockState newState = CBCBlocks.quickfiringFor(sliding, state);
        if (newState == null || !(level.getBlockEntity(pos) instanceof IBigCannonBlockEntity old)) return InteractionResult.PASS;
        Player player = context.getPlayer();
        if (!level.isClientSide()) {
            StructureBlockInfo loaded = old.cannonBehavior().block();
            boolean[] connected = new boolean[6];
            for (Direction dir : Direction.values()) connected[dir.ordinal()] = old.cannonBehavior().isConnectedTo(dir);
            level.setBlock(pos, newState, 11);
            if (player != null) giveBack(player, loaded, level);
            if (level.getBlockEntity(pos) instanceof IBigCannonBlockEntity converted) {
                for (Direction dir : Direction.values()) {
                    boolean flag = connected[dir.ordinal()];
                    converted.cannonBehavior().setConnectedFace(dir, flag);
                    if (level.getBlockEntity(pos.relative(dir)) instanceof IBigCannonBlockEntity neighbour) {
                        neighbour.cannonBehavior().setConnectedFace(dir.getOpposite(), flag);
                    }
                }
                ((net.minecraft.world.level.block.entity.BlockEntity) converted).setChanged();
            }
            if (player == null || !player.isCreative()) context.getItemInHand().shrink(1);
        }
        SoundType type = newState.getSoundType();
        level.playSound(player, pos, type.getPlaceSound(), SoundSource.BLOCKS, type.getVolume(), type.getPitch());
        return InteractionResult.SUCCESS;
    }

    /** What the old breech held goes to the player. */
    static void giveBack(Player player, StructureBlockInfo loaded, Level level) {
        if (loaded == null || loaded.state().isAir()) return;
        ItemStack stack = loaded.state().getBlock() instanceof BigCannonMunitionBlock munition
                ? munition.getExtractedItem(loaded, level.registryAccess()) : new ItemStack(loaded.state().getBlock());
        giveOrDrop(player, stack);
    }

    static void giveOrDrop(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.addItem(stack) && !player.isCreative()) {
            ItemEntity item = player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
            if (item != null) {
                item.setNoPickUpDelay();
                item.setTarget(player.getUUID());
            }
        }
    }
}
