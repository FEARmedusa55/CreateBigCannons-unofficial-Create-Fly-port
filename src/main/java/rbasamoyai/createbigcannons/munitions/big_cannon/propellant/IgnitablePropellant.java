package rbasamoyai.createbigcannons.munitions.big_cannon.propellant;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A placed propellant block that can be set off: by hand, a burning projectile, an explosion or fire. */
public interface IgnitablePropellant {
    /** The blast if it goes off as it is placed now. */
    float explosionPower(Level level, BlockPos pos, BlockState state);

    /** Damp propellant does not catch from a flame, a projectile or a blast. */
    default boolean doesntIgnite(BlockState state) {
        return state.getValue(PowderChargeBlock.DAMP);
    }

    /** Spawns the primed entity; the caller removes the block afterwards. */
    default PrimedPropellant prime(Level level, BlockPos pos, BlockState state) {
        Vec3 centre = Vec3.atCenterOf(pos);
        PrimedPropellant propellant = PrimedPropellant.create(level, centre.x, centre.y, centre.z, state);
        propellant.setExplosionPower(this.explosionPower(level, pos, state));
        level.addFreshEntity(propellant);
        return propellant;
    }

    static boolean isIgniter(ItemStack stack) {
        return stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE);
    }

    /** Lit by hand, as TNT is, with a half second fuse. */
    default void light(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (level.isClientSide()) return;
        this.prime(level, pos, state).setFuse(10);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        Item item = stack.getItem();
        if (!player.isCreative()) {
            if (stack.is(Items.FLINT_AND_STEEL)) stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            else stack.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(item));
    }

    default void hitByProjectile(Level level, BlockState state, BlockPos pos, Projectile projectile) {
        if (!(level instanceof ServerLevel server) || !projectile.isOnFire() || !projectile.mayInteract(server, pos)
                || this.doesntIgnite(state)) return;
        this.prime(level, pos, state);
        level.removeBlock(pos, false);
    }

    /** Called before the blast removes the block. */
    default void caughtInExplosion(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion) {
        if (explosion.getBlockInteraction() == Explosion.BlockInteraction.TRIGGER_BLOCK || this.doesntIgnite(state)) return;
        this.prime(level, pos, state);
    }
}
