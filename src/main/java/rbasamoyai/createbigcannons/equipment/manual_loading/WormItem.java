package rbasamoyai.createbigcannons.equipment.manual_loading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;

/** Pulls the outermost munition block one step back out of a cannon. */
public class WormItem extends Item implements HandloadingTool {
    public WormItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        Direction reach = face.getOpposite();

        for (int i = 0; i < CBCDefaults.RAM_ROD_REACH; ++i) {
            BlockPos at = pos.relative(reach, i);
            BlockState state = level.getBlockState(at);
            if (!(state.getBlock() instanceof BigCannonBlock block)
                    || block.getOpeningType(level, state, at) != BigCannonEnd.OPEN
                    || block.getFacing(state).getAxis() != reach.getAxis()
                    || !(level.getBlockEntity(at) instanceof IBigCannonBlockEntity cannon)) return InteractionResult.FAIL;
            StructureBlockInfo info = cannon.cannonBehavior().block();
            if (info.state().isAir()) continue;

            BlockPos to = at.relative(face);
            if (level.getBlockEntity(to) instanceof IBigCannonBlockEntity target && target.canLoadBlock(info)) {
                if (!level.isClientSide()) {
                    target.cannonBehavior().loadBlock(info);
                    target.cannonBehavior().blockEntity.notifyUpdate();
                }
            } else if (level.getBlockState(to).isAir()) {
                if (!level.isClientSide()) BigCannonMunitionBlock.place(level, to, info, Block.UPDATE_MOVE_BY_PISTON | Block.UPDATE_ALL);
            } else {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide()) {
                cannon.cannonBehavior().removeBlock();
                cannon.cannonBehavior().blockEntity.notifyUpdate();
            }
            level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1, 1);
            player.causeFoodExhaustion(CBCDefaults.LOADING_TOOL_EXHAUSTION);
            player.getCooldowns().addCooldown(context.getItemInHand(), CBCDefaults.LOADING_TOOL_COOLDOWN);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onUseOnCannon(Player player, Level level, BlockPos startPos, Direction face,
                              MountedBigCannonContraption contraption, PitchOrientedContraptionEntity entity) {
        Direction reach = face.getOpposite();
        for (int i = 0; i < CBCDefaults.RAM_ROD_REACH; ++i) {
            BlockPos at = startPos.relative(reach, i);
            IBigCannonBlockEntity cannon = contraption.cannonAt(level, at);
            if (cannon == null || !contraption.isOpenAlong(level, at, reach)) return;
            StructureBlockInfo info = cannon.cannonBehavior().block();
            if (info.state().isAir()) continue;

            BlockPos to = at.relative(face);
            IBigCannonBlockEntity target = contraption.cannonAt(level, to);
            if (target != null && target.canLoadBlock(info)) {
                target.cannonBehavior().loadBlock(info);
                contraption.saveCannonAt(level, entity, to);
            } else if (i == 0) {
                // at the mouth: it comes out into the player's hands
                ItemStack stack = info.state().getBlock() instanceof BigCannonMunitionBlock munition
                        ? munition.getExtractedItem(info, level.registryAccess()) : ItemStack.EMPTY;
                if (!player.addItem(stack) && !player.isCreative()) {
                    ItemEntity item = player.drop(stack, false, Prediction.SERVER_ONLY);
                    if (item != null) {
                        item.setNoPickUpDelay();
                        item.setTarget(player.getUUID());
                    }
                }
            } else {
                return;
            }
            cannon.cannonBehavior().removeBlock();
            contraption.saveCannonAt(level, entity, at);
            level.playSound(null, player.blockPosition(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1, 1);
            player.causeFoodExhaustion(CBCDefaults.LOADING_TOOL_EXHAUSTION);
            player.getCooldowns().addCooldown(player.getMainHandItem(), CBCDefaults.LOADING_TOOL_COOLDOWN);
            return;
        }
    }
}
