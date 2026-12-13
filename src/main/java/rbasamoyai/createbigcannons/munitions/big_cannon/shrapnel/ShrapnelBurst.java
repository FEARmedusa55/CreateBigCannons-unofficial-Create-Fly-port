package rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel;

import net.minecraft.world.damagesource.DamageType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;
import rbasamoyai.createbigcannons.munitions.BlockArmor;
import rbasamoyai.createbigcannons.munitions.CannonDamageSource;
import rbasamoyai.ritchiesprojectilelib.projectile_burst.ProjectileBurst;

/**
 * The bullets out of a shrapnel shell. They break only what one bullet can break on its own;
 * the original also adds up damage to harder blocks.
 */
public class ShrapnelBurst extends ProjectileBurst {
    private static final float DAMAGE = 8;
    private static final double MASS = 0.75;
    private static final double GRAVITY = -0.025;
    private static final int LIFETIME = 20;

    public ShrapnelBurst(EntityType<? extends ShrapnelBurst> type, Level level) {
        super(type, level);
    }

    protected float damage() {
        return DAMAGE;
    }

    protected double mass() {
        return MASS;
    }

    protected ResourceKey<DamageType> damageType() {
        return CannonDamageSource.SHRAPNEL;
    }

    public static void spawnCone(ServerLevel level, Vec3 position, Vec3 velocity, int count, double spread) {
        spawnCone(CBCEntityTypes.SHRAPNEL_BURST, level, position, velocity, count, spread);
    }

    public static void spawnCone(EntityType<? extends ShrapnelBurst> type, ServerLevel level, Vec3 position, Vec3 velocity,
                                 int count, double spread) {
        ShrapnelBurst burst = type.create(level, EntitySpawnReason.TRIGGERED);
        if (burst == null) return;
        burst.setPos(position);

        Vec3 forward = velocity.normalize();
        Vec3 right = forward.cross(new Vec3(Direction.UP.step()));
        if (right.lengthSqr() < 1e-6d) right = new Vec3(1, 0, 0);
        Vec3 up = forward.cross(right);
        double speed = velocity.length();
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; ++i) {
            double scale = speed * (1.4d + 0.2d * random.nextDouble());
            Vec3 out = forward.scale(scale)
                    .add(right.scale((random.nextDouble() - random.nextDouble()) * scale * spread))
                    .add(up.scale((random.nextDouble() - random.nextDouble()) * scale * spread));
            burst.addSubProjectile((random.nextDouble() - random.nextDouble()) * 0.0625,
                    (random.nextDouble() - random.nextDouble()) * 0.0625,
                    (random.nextDouble() - random.nextDouble()) * 0.0625, out.x, out.y, out.z);
        }
        level.addFreshEntity(burst);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    /** Each bullet leaves a smoke trail. */
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) return;
        for (SubProjectile sub : this.getSubProjectiles()) {
            double[] at = sub.displacement();
            this.level().addParticle(ParticleTypes.SMOKE, this.getX() + at[0], this.getY() + at[1], this.getZ() + at[2],
                    0, 0, 0);
        }
    }

    @Override
    protected int getLifetime() {
        return LIFETIME;
    }

    @Override
    protected void applyForces(double[] velocity, double[] displacement) {
        velocity[1] += GRAVITY;
    }

    @Override
    public double getSubProjectileWidth() {
        return 0.8;
    }

    @Override
    public double getSubProjectileHeight() {
        return 0.8;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return !(target instanceof AbstractCannonProjectile) && super.canHitEntity(target);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void onSubProjectileHitEntity(EntityHitResult result, SubProjectile sub) {
        if (!(this.level() instanceof ServerLevel server)) return;
        Entity target = result.getEntity();
        target.setInvulnerableTime(0);
        target.hurtServer(server, CannonDamageSource.of(server, this.damageType(), false), this.damage());
        target.setInvulnerableTime(0);
    }

    @Override
    protected void onSubProjectileHitBlock(BlockHitResult result, SubProjectile sub) {
        super.onSubProjectileHitBlock(result, sub);
        if (!(this.level() instanceof ServerLevel server)) return;
        BlockPos pos = result.getBlockPos();
        BlockState state = server.getBlockState(pos);
        if (state.isAir()) return;
        double[] velocity = sub.velocity();
        BlockArmor armor = BlockArmor.of(server, pos, state);
        double momentum = this.mass() * new Vec3(velocity[0], velocity[1], velocity[2]).length()
                * (armor.hardness() > 0.5 ? 0.25 : 1);
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.4, 0.4, 0.4, 0.5);
        SoundType sound = state.getSoundType();
        server.playSound(null, pos, sound.getBreakSound(), SoundSource.NEUTRAL, sound.getVolume(), sound.getPitch());
        if (state.getDestroySpeed(server, pos) != -1 && momentum >= armor.toughness()) server.destroyBlock(pos, false);
    }
}
