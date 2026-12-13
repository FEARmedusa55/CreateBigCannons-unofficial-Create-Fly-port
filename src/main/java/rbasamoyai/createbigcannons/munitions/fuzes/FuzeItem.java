package rbasamoyai.createbigcannons.munitions.fuzes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;

/** Decides when a shell goes off. The stack is the one screwed into that shell and keeps its own state. */
public class FuzeItem extends Item {
    public FuzeItem(Properties properties) {
        super(properties);
    }

    public boolean onProjectileTick(ItemStack stack, AbstractCannonProjectile projectile) {
        return false;
    }

    /** Where to go off on the way from start to end, or null to carry on. */
    public @Nullable Vec3 onProjectileClip(ItemStack stack, AbstractCannonProjectile projectile, Vec3 start, Vec3 end,
                                          boolean baseFuze) {
        return null;
    }

    public boolean onProjectileImpact(ItemStack stack, AbstractCannonProjectile projectile,
                                      AbstractCannonProjectile.ImpactResult result, boolean baseFuze) {
        return false;
    }

    /** Whether a redstone signal sets off a placed shell holding this. */
    public boolean detonatesOnRedstone() {
        return false;
    }

    public boolean canLingerInGround(ItemStack stack) {
        return false;
    }
}
