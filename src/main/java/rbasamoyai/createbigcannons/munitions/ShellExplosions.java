package rbasamoyai.createbigcannons.munitions;

import rbasamoyai.createbigcannons.index.CBCSounds;
import rbasamoyai.createbigcannons.effects.CBCParticles;
import rbasamoyai.createbigcannons.effects.CBCEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A shell's blast, which breaks blocks with one power and hurts creatures with another.
 * The original's own cloud and blast wave effects are not ported yet.
 */
public final class ShellExplosions {
    private static final ExplosionDamageCalculator BLOCKS_ONLY = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            return false;
        }

        @Override
        public float getKnockbackMultiplier(Entity entity) {
            return 0;
        }
    };

    public static void explode(ServerLevel level, Entity source, Vec3 at, float blockPower, float entityPower,
                               SoundEvent sound, float volume) {
        DamageSource damage = CannonDamageSource.of(level, CannonDamageSource.CANNON_PROJECTILE, true);
        hurt(level, source, damage, at, entityPower);
        level.explode(source, damage, BLOCKS_ONLY, at.x, at.y, at.z, blockPower, false, Level.ExplosionInteraction.BLOCK,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, WeightedList.of(),
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound));
        boolean fragments = sound == CBCSounds.SHRAPNEL_SHELL_EXPLOSION;
        CBCEffects.send(level, CBCParticles.SHELL_BLAST_WAVE, at, Vec3.ZERO, 16 * volume, blockPower * 4,
                80 + level.getRandom().nextInt(40));
        if (fragments) {
            CBCEffects.send(level, CBCParticles.SHRAPNEL_CLOUD, at, Vec3.ZERO, 1.2f, 1.5f, 0);
        } else {
            CBCEffects.send(level, CBCParticles.SHELL_EXPLOSION_CLOUD, at, Vec3.ZERO, 1,
                    (float) Math.clamp(blockPower / 4.0, 0.7, 2.5), 0);
        }
    }

    private static void hurt(ServerLevel level, Entity source, DamageSource damage, Vec3 at, float power) {
        double reach = power * 2;
        for (Entity target : level.getEntities(source, new AABB(at, at).inflate(reach + 1))) {
            if (target.isSpectator()) continue;
            double closeness = 1 - Math.sqrt(target.distanceToSqr(at)) / reach;
            if (closeness <= 0) continue;
            double force = closeness * ServerExplosion.getSeenPercent(at, target);
            if (force <= 0) continue;
            target.hurtServer(level, damage, (float) ((force * force + force) / 2 * 7 * reach + 1));
            if (target instanceof Player player && player.isCreative() && player.getAbilities().flying) continue;
            Vec3 away = target.getEyePosition().subtract(at).normalize().scale(force);
            target.setDeltaMovement(target.getDeltaMovement().add(away));
            target.syncVelocity = true;
        }
    }

    private ShellExplosions() {
    }
}
