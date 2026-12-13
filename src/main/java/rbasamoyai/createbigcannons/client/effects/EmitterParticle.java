package rbasamoyai.createbigcannons.client.effects;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.effects.CBCEffectOptions;
import rbasamoyai.createbigcannons.effects.CBCParticles;

/** The invisible heart of a muzzle blast or explosion: it throws out the smoke over a few ticks. */
abstract class EmitterParticle extends NoRenderParticle {
    final float size;
    final float power;
    final Vec3 direction;

    EmitterParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
                    CBCEffectOptions options, int lifetime) {
        super(level, x, y, z);
        this.size = options.size();
        this.power = options.power();
        this.direction = new Vec3(dx, dy, dz);
        this.lifetime = lifetime;
        this.gravity = 0;
        this.setParticleSpeed(0, 0, 0);
        this.hasPhysics = false;
    }

    @Override
    public void tick() {
        this.emit();
        if (this.age++ >= this.lifetime) this.remove();
    }

    abstract void emit();

    void spawn(ParticleOptions particle, Vec3 at, Vec3 velocity) {
        this.level.addAlwaysVisibleParticle(particle, true, at.x, at.y, at.z, velocity.x, velocity.y, velocity.z);
    }

    void puff(ParticleType<CBCEffectOptions> type, Vec3 at, Vec3 velocity, float scale, int ticks) {
        this.spawn(new CBCEffectOptions(type, scale, this.power, ticks), at, velocity);
    }

    Vec3 jitter(double scale) {
        return new Vec3((this.random.nextDouble() - this.random.nextDouble()) * scale,
                (this.random.nextDouble() - this.random.nextDouble()) * scale,
                (this.random.nextDouble() - this.random.nextDouble()) * scale);
    }

    Vec3 position() {
        return new Vec3(this.x, this.y, this.z);
    }

    /** Smoke, cloud and flame shooting out of a big cannon's mouth. */
    static class BigPlume extends EmitterParticle {
        BigPlume(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, CBCEffectOptions options) {
            super(level, x, y, z, dx, dy, dz, options, 10);
        }

        @Override
        void emit() {
            float progress = (float) this.age / this.lifetime;
            float scale = this.size * 0.25f;
            int count = Math.min(3, Mth.ceil(scale * 5));
            for (int i = 0; i < count; ++i) {
                double speed = (0.3 * progress + 0.8 + this.random.nextDouble() * 0.25) * Math.min(1.2, 0.4 + this.power / 10);
                Vec3 velocity = this.direction.scale(speed).add(this.jitter(scale * 0.12));
                int ticks = 30 + this.random.nextInt(10) + Mth.ceil(10 * progress) + (int) Math.ceil(this.power * this.power) / 2;
                this.puff(CBCParticles.CANNON_SMOKE, this.position(), velocity, Math.max(0.7f, scale), Math.min(ticks, 160));
            }
            if (this.age == 0) {
                for (int i = 0; i < Math.floor(scale * 10); ++i) {
                    this.spawn(ParticleTypes.CLOUD, this.position(), this.direction.scale(0.5).add(this.jitter(scale * 0.06)));
                }
            }
            if (this.age < 5) {
                for (int i = 0; i < scale * 5; ++i) {
                    this.spawn(ParticleTypes.FLAME, this.position(),
                            this.direction.scale(0.05 + 0.2 * this.random.nextDouble()).add(this.jitter(0.05)));
                }
            }
        }
    }

    static class SmallPlume extends EmitterParticle {
        private final boolean mortar;

        SmallPlume(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, CBCEffectOptions options,
                   boolean mortar) {
            super(level, x, y, z, dx, dy, dz, options, mortar ? 0 : 5);
            this.mortar = mortar;
        }

        @Override
        void emit() {
            float scale = this.size;
            for (int i = 0; i < Mth.ceil(scale * (this.mortar ? 20 : 2)); ++i) {
                double speed = scale * (this.mortar ? 0.0125 + 0.05 * this.random.nextDouble() : 0.05 + 0.01 * this.random.nextDouble());
                this.spawn(ParticleTypes.CLOUD, this.position(), this.direction.scale(speed * (this.mortar ? 1 : 4))
                        .add(this.jitter(scale * (this.mortar ? 0.125 : 0.05))).add(0, 0.02, 0));
            }
            if (!this.mortar && this.age == 0) {
                for (int i = 0; i < 8; ++i) {
                    this.spawn(ParticleTypes.FLAME, this.position(),
                            this.direction.scale(0.05 + 0.05 * this.random.nextDouble()));
                }
            }
        }
    }

    /** The fireball cloud of an exploding shell, with a few smoking pieces thrown clear. */
    static class ExplosionCloud extends EmitterParticle {
        private final List<Vec3[]> trails = new ArrayList<>();

        ExplosionCloud(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, CBCEffectOptions options) {
            super(level, x, y, z, dx, dy, dz, options, 6);
            for (int i = 0; i < 12; ++i) {
                this.trails.add(new Vec3[]{this.jitter(0.5), this.jitter(this.power * 0.35)});
            }
        }

        @Override
        void emit() {
            if (this.age < 5) {
                double speed = this.power * 0.25 * (1 - this.age / 5.0);
                for (int i = 0; i < 14; ++i) {
                    Vec3 at = this.position().add(this.jitter(this.power * 0.35)).add(0, 0.5, 0);
                    this.puff(CBCParticles.SHELL_EXPLOSION_SMOKE, at, this.jitter(speed), this.power * 1.6f,
                            160 + this.random.nextInt(80));
                }
            }
            for (Vec3[] trail : this.trails) {
                Vec3 at = this.position().add(trail[0]).add(trail[1].scale((1 - Math.pow(0.85, this.age)) / 0.15))
                        .add(0, -0.1 * this.age, 0);
                this.puff(CBCParticles.SHELL_EXPLOSION_SMOKE, at, this.jitter(0.05), this.power * 0.6f, 30 + this.random.nextInt(15));
            }
        }
    }

    /** A burst of fragment smoke, for shrapnel and flak. */
    static class Burst extends EmitterParticle {
        private final ParticleType<CBCEffectOptions> smoke;

        Burst(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, CBCEffectOptions options,
              ParticleType<CBCEffectOptions> smoke) {
            super(level, x, y, z, dx, dy, dz, options, 0);
            this.smoke = smoke;
        }

        @Override
        void emit() {
            for (int i = 0; i < 40; ++i) {
                this.puff(this.smoke, this.position().add(this.jitter(0.5)), this.jitter(this.power * 0.15),
                        this.size, 60 + this.random.nextInt(40));
            }
        }
    }
}
