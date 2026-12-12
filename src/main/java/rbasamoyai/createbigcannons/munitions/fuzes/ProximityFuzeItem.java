package rbasamoyai.createbigcannons.munitions.fuzes;

import java.util.List;
import java.util.Optional;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCMenuTypes;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;

/** A nose fuze that looks ahead and goes off a set distance short of a block or creature. */
public class ProximityFuzeItem extends SettableFuzeItem {
    public ProximityFuzeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onProjectileImpact(ItemStack stack, AbstractCannonProjectile projectile,
                                      AbstractCannonProjectile.ImpactResult result, boolean baseFuze) {
        return !baseFuze;
    }

    @Override
    public boolean onProjectileTick(ItemStack stack, AbstractCannonProjectile projectile) {
        int airTime = stack.getOrDefault(CBCDataComponents.AIR_TIME, 0);
        if (airTime > CBCDefaults.PROXIMITY_FUZE_ARMING_TIME) stack.set(CBCDataComponents.ARMED, true);
        stack.set(CBCDataComponents.AIR_TIME, airTime + 1);
        return false;
    }

    @Override
    public @Nullable Vec3 onProjectileClip(ItemStack stack, AbstractCannonProjectile projectile, Vec3 start, Vec3 end,
                                           boolean baseFuze) {
        if (baseFuze || !stack.has(CBCDataComponents.ARMED)) return null;

        double distance = Math.max(stack.getOrDefault(CBCDataComponents.DETONATION_DISTANCE, 1), 1);
        Vec3 ahead = projectile.getOrientation().normalize();
        Vec3 right = ahead.cross(new Vec3(Direction.UP.step()));
        right = right.lengthSqr() < 1e-6d ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 up = ahead.cross(right).normalize();
        ahead = ahead.scale(distance);
        Vec3 moved = end.subtract(start);

        int radius = CBCDefaults.PROXIMITY_FUZE_SCALE;
        double spacing = CBCDefaults.PROXIMITY_FUZE_SPACING;
        AABB region = projectile.getBoundingBox().expandTowards(ahead.scale(1.75)).inflate(radius * spacing + 2)
                .move(start.subtract(projectile.position()));
        Level level = projectile.level();
        List<Entity> targets = level.getEntities(projectile, region, projectile::canDetect);

        double nearest = -1;
        for (int i = -radius; i <= radius; ++i) {
            for (int j = -radius; j <= radius; ++j) {
                Vec3 rayEnd = start.add(ahead.add(right.scale(i * spacing)).add(up.scale(j * spacing)));
                Vec3 rayOn = rayEnd.add(moved);
                HitResult block = level.clip(new ClipContext(start, rayEnd, ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, projectile));
                if (block.getType() == HitResult.Type.MISS) {
                    block = level.clip(new ClipContext(rayEnd, rayOn, ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.NONE, projectile));
                }
                if (block.getType() != HitResult.Type.MISS) nearest = nearer(nearest, start.distanceTo(block.getLocation()));
                for (Entity target : targets) {
                    AABB box = target.getBoundingBox().inflate(spacing * 0.5);
                    Optional<Vec3> found = box.clip(start, rayEnd);
                    if (found.isEmpty()) found = box.clip(rayEnd, rayOn);
                    if (found.isPresent()) nearest = nearer(nearest, start.distanceTo(found.get()));
                }
            }
        }
        return nearest < 0 ? null : start.add(moved.normalize().scale(Math.max(nearest - distance, 0)));
    }

    private static double nearer(double nearest, double distance) {
        return nearest < 0 || distance < nearest ? distance : nearest;
    }

    @Override
    public DataComponentType<Integer> setting() {
        return CBCDataComponents.DETONATION_DISTANCE;
    }

    @Override
    protected MenuType<FuzeSettingMenu> menuType() {
        return CBCMenuTypes.SET_PROXIMITY_FUZE;
    }

    @Override
    public int maxSetting() {
        return 33;
    }
}
