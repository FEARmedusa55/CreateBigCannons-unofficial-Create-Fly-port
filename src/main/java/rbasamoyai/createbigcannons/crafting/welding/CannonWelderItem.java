package rbasamoyai.createbigcannons.crafting.welding;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.index.CBCDataComponents;

/**
 * Joins two touching cannon sections that were placed in survival: click one, then the other. Sneak to forget the
 * first. A welded cannon stands less propellant.
 */
public class CannonWelderItem extends Item {
    public CannonWelderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player == null || !isWeldable(level.getBlockState(pos))) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        BlockPos first = stack.get(CBCDataComponents.WELD_POS);
        if (player.isShiftKeyDown()) {
            stack.remove(CBCDataComponents.WELD_POS);
            tell(player, "abort", ChatFormatting.WHITE);
        } else if (first == null || first.equals(pos) || !isWeldable(level.getBlockState(first))) {
            stack.set(CBCDataComponents.WELD_POS, pos.immutable());
            tell(player, "first_pos", ChatFormatting.GREEN);
            level.playSound(null, pos, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.5f, 1);
        } else if (first.distManhattan(pos) != 1) {
            tell(player, "too_far", ChatFormatting.RED);
        } else if (!weld(level, first, pos)) {
            tell(player, "invalid_weld", ChatFormatting.RED);
        } else {
            stack.remove(CBCDataComponents.WELD_POS);
            tell(player, "success", ChatFormatting.GREEN);
            int wear = ((BigCannonBlock) level.getBlockState(pos).getBlock()).getCannonMaterial().properties().weldDamage();
            stack.hurtAndBreak(wear, player, context.getHand().asEquipmentSlot());
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean isWeldable(BlockState state) {
        return state.getBlock() instanceof BigCannonBlock cannon && cannon.getCannonMaterial().properties().isWeldable();
    }

    private static boolean weld(Level level, BlockPos from, BlockPos to) {
        BlockState first = level.getBlockState(from);
        BlockState second = level.getBlockState(to);
        BigCannonBlock a = (BigCannonBlock) first.getBlock();
        BigCannonBlock b = (BigCannonBlock) second.getBlock();
        Direction side = Direction.getNearest(to.subtract(from), Direction.UP);
        if (a.getCannonMaterial() != b.getCannonMaterial() || !a.canConnectToSide(first, side)
                || !b.canConnectToSide(second, side.getOpposite())
                || !(level.getBlockEntity(from) instanceof IBigCannonBlockEntity one)
                || !(level.getBlockEntity(to) instanceof IBigCannonBlockEntity two)
                || one.cannonBehavior().isConnectedTo(side) && two.cannonBehavior().isConnectedTo(side.getOpposite())) {
            return false;
        }
        one.cannonBehavior().setConnectedFace(side, true);
        one.cannonBehavior().setWelded(side, true);
        one.cannonBehavior().blockEntity.notifyUpdate();
        two.cannonBehavior().setConnectedFace(side.getOpposite(), true);
        two.cannonBehavior().setWelded(side.getOpposite(), true);
        two.cannonBehavior().blockEntity.notifyUpdate();
        if (level instanceof ServerLevel server) {
            Vec3 seam = Vec3.atCenterOf(from).add(side.getUnitVec3().scale(0.5));
            server.sendParticles(ParticleTypes.LAVA, seam.x, seam.y, seam.z, 12, 0.3, 0.3, 0.3, 0);
        }
        level.playSound(null, to, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.75f, 1.2f);
        return true;
    }

    private static void tell(Player player, String key, ChatFormatting colour) {
        if (player instanceof ServerPlayer server) {
            server.sendOverlayMessage(Component.translatable("createbigcannons.cannon_welder." + key).withStyle(colour));
        }
    }
}
