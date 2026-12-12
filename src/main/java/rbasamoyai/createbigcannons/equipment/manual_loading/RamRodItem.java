package rbasamoyai.createbigcannons.equipment.manual_loading;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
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

/** Pushes munition blocks one further into (or out of) a cannon. */
public class RamRodItem extends Item implements HandloadingTool {
    public RamRodItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        Direction push = face.getOpposite();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        int first = 0;
        if (level.getBlockEntity(pos) instanceof IBigCannonBlockEntity) {
            if (!level.getBlockState(pos.relative(face)).getCollisionShape(level, pos.relative(face)).isEmpty()) return InteractionResult.PASS;
            first = -1;
            for (int i = 0; i < CBCDefaults.RAM_ROD_REACH; ++i) {
                BlockPos at = pos.relative(push, i);
                BlockState state = level.getBlockState(at);
                if (state.isAir()) continue;
                if (!isValidLoadBlock(state, level, at, push)) return InteractionResult.FAIL;
                if (level.getBlockEntity(at) instanceof IBigCannonBlockEntity cannon
                        && cannon.cannonBehavior().block().state().isAir()) continue;
                first = i;
                break;
            }
            if (first == -1) return InteractionResult.PASS;
        }

        List<StructureBlockInfo> toPush = new ArrayList<>();
        boolean encounteredCannon = false;
        for (int i = 0; i < CBCDefaults.RAM_ROD_STRENGTH + 1; ++i) {
            BlockPos at = pos.relative(push, i + first);
            BlockState state = level.getBlockState(at);
            if (state.isAir()) break;
            if (!isValidLoadBlock(state, level, at, push)) return InteractionResult.FAIL;
            if (level.getBlockEntity(at) instanceof IBigCannonBlockEntity cannon) {
                encounteredCannon = true;
                StructureBlockInfo info = cannon.cannonBehavior().block();
                if (info.state().isAir()) break;
                toPush.add(info);
            } else {
                toPush.add(new StructureBlockInfo(BlockPos.ZERO, state, BigCannonMunitionBlock.blockData(level, at)));
            }
            if (toPush.size() > CBCDefaults.RAM_ROD_STRENGTH) return InteractionResult.FAIL;
        }
        if (!encounteredCannon || toPush.isEmpty()) return InteractionResult.FAIL;

        // Nothing may be pushed into a section that cannot hold it, or it would vanish.
        for (int i = 0; i < toPush.size(); ++i) {
            if (level.getBlockEntity(pos.relative(push, i + first + 1)) instanceof IBigCannonBlockEntity target
                    && !target.canPushBlock(toPush.get(i))) return InteractionResult.FAIL;
        }

        for (int i = toPush.size() - 1; i >= 0; --i) {
            BlockPos from = pos.relative(push, i + first);
            if (level.getBlockEntity(from) instanceof IBigCannonBlockEntity cannon) {
                cannon.cannonBehavior().removeBlock();
                cannon.cannonBehavior().blockEntity.notifyUpdate();
            } else {
                level.removeBlock(from, false);
            }
            StructureBlockInfo info = toPush.get(i);
            BlockPos to = from.relative(push);
            if (level.getBlockEntity(to) instanceof IBigCannonBlockEntity cannon) {
                cannon.cannonBehavior().loadBlock(info);
                cannon.cannonBehavior().blockEntity.notifyUpdate();
            } else {
                BigCannonMunitionBlock.place(level, to, info, Block.UPDATE_MOVE_BY_PISTON | Block.UPDATE_ALL);
            }
        }
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1, 1);
        this.tire(player, context, toPush.size());
        return InteractionResult.SUCCESS;
    }

    private void tire(Player player, UseOnContext context, int moved) {
        player.causeFoodExhaustion(moved * CBCDefaults.LOADING_TOOL_EXHAUSTION);
        player.getCooldowns().addCooldown(context.getItemInHand(), CBCDefaults.LOADING_TOOL_COOLDOWN);
    }

    @Override
    public void onUseOnCannon(Player player, Level level, BlockPos startPos, Direction face,
                              MountedBigCannonContraption contraption, PitchOrientedContraptionEntity entity) {
        Direction push = face.getOpposite();

        int first = -1;
        for (int i = 0; i < CBCDefaults.RAM_ROD_REACH; ++i) {
            BlockPos at = startPos.relative(push, i);
            IBigCannonBlockEntity cannon = contraption.cannonAt(level, at);
            if (cannon == null || !contraption.isOpenAlong(level, at, push)) return;
            if (cannon.cannonBehavior().block().state().isAir()) continue;
            first = i;
            break;
        }
        if (first == -1) return;

        List<StructureBlockInfo> toPush = new ArrayList<>();
        for (int i = 0; i < CBCDefaults.RAM_ROD_STRENGTH + 1; ++i) {
            BlockPos at = startPos.relative(push, i + first);
            IBigCannonBlockEntity cannon = contraption.cannonAt(level, at);
            if (cannon == null || !contraption.isOpenAlong(level, at, push)) return;
            StructureBlockInfo info = cannon.cannonBehavior().block();
            if (info.state().isAir()) break;
            toPush.add(info);
            if (toPush.size() > CBCDefaults.RAM_ROD_STRENGTH) return;
        }
        if (toPush.isEmpty()) return;
        for (int i = 0; i < toPush.size(); ++i) {
            IBigCannonBlockEntity target = contraption.cannonAt(level, startPos.relative(push, i + first + 1));
            if (target == null || !target.canPushBlock(toPush.get(i))) return;
        }

        for (int i = toPush.size() - 1; i >= 0; --i) {
            BlockPos from = startPos.relative(push, i + first);
            BlockPos to = from.relative(push);
            contraption.cannonAt(level, from).cannonBehavior().removeBlock();
            contraption.cannonAt(level, to).cannonBehavior().loadBlock(toPush.get(i));
            contraption.saveCannonAt(level, entity, from);
            contraption.saveCannonAt(level, entity, to);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1, 1);
        player.causeFoodExhaustion(toPush.size() * CBCDefaults.LOADING_TOOL_EXHAUSTION);
        player.getCooldowns().addCooldown(player.getMainHandItem(), CBCDefaults.LOADING_TOOL_COOLDOWN);
    }

    private static boolean isValidLoadBlock(BlockState state, Level level, BlockPos pos, Direction dir) {
        if (state.getBlock() instanceof BigCannonMunitionBlock munition) return munition.canBeLoaded(state, dir.getAxis());
        if (state.getBlock() instanceof BigCannonBlock cannon) {
            return cannon.getOpeningType(level, state, pos) == BigCannonEnd.OPEN
                    && cannon.getFacing(state).getAxis() == dir.getAxis();
        }
        return false;
    }
}
