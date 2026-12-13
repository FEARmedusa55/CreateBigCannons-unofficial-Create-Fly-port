package rbasamoyai.createbigcannons.munitions.autocannon;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.index.CBCItems;

/** What an autocannon can do with a stack: cartridges with a round in them, and machine gun rounds. */
public final class AutocannonAmmo {
    public static ItemStack roundIn(ItemStack cartridge) {
        return cartridge.getOrDefault(CBCDataComponents.PROJECTILE, ItemContainerContents.EMPTY).copyOne();
    }

    public static boolean isMachineGun(ItemStack stack) {
        return stack.is(CBCItems.MACHINE_GUN_ROUND);
    }

    public static boolean canFire(ItemStack stack) {
        if (isMachineGun(stack)) return true;
        if (!stack.is(CBCItems.AUTOCANNON_CARTRIDGE)) return false;
        ItemStack round = roundIn(stack);
        return round.is(CBCItems.AP_AUTOCANNON_ROUND) || round.is(CBCItems.FLAK_AUTOCANNON_ROUND);
    }

    public static @Nullable AbstractAutocannonProjectile projectile(ItemStack stack, Level level) {
        if (isMachineGun(stack)) return CBCEntityTypes.MACHINE_GUN_BULLET.create(level, EntitySpawnReason.TRIGGERED);
        if (!canFire(stack)) return null;
        ItemStack round = roundIn(stack);
        if (round.is(CBCItems.AP_AUTOCANNON_ROUND)) return CBCEntityTypes.AP_AUTOCANNON.create(level, EntitySpawnReason.TRIGGERED);
        FlakProjectile flak = CBCEntityTypes.FLAK_AUTOCANNON.create(level, EntitySpawnReason.TRIGGERED);
        if (flak != null) flak.setFuze(round.getOrDefault(CBCDataComponents.FUZE, ItemContainerContents.EMPTY).copyOne());
        return flak;
    }

    public static boolean isTracer(ItemStack stack) {
        return (isMachineGun(stack) ? stack : roundIn(stack)).getOrDefault(CBCDataComponents.TRACER, false);
    }

    /** The empty casing a shot leaves behind. */
    public static ItemStack spent(ItemStack round) {
        return new ItemStack(isMachineGun(round) ? CBCItems.EMPTY_MACHINE_GUN_ROUND : CBCItems.EMPTY_AUTOCANNON_CARTRIDGE);
    }

    private AutocannonAmmo() {
    }
}
