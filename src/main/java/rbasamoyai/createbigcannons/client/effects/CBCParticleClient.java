package rbasamoyai.createbigcannons.client.effects;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleType;
import rbasamoyai.createbigcannons.effects.CBCEffectOptions;
import rbasamoyai.createbigcannons.effects.CBCParticles;
import rbasamoyai.createbigcannons.index.CBCSounds;

public final class CBCParticleClient {
    public static void register() {
        ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
        registry.register(CBCParticles.BIG_CANNON_PLUME, emitter(EmitterParticle.BigPlume::new));
        registry.register(CBCParticles.AUTOCANNON_PLUME,
                emitter((l, x, y, z, dx, dy, dz, o) -> new EmitterParticle.SmallPlume(l, x, y, z, dx, dy, dz, o, false)));
        registry.register(CBCParticles.DROP_MORTAR_PLUME,
                emitter((l, x, y, z, dx, dy, dz, o) -> new EmitterParticle.SmallPlume(l, x, y, z, dx, dy, dz, o, true)));
        registry.register(CBCParticles.SHELL_EXPLOSION_CLOUD, emitter(EmitterParticle.ExplosionCloud::new));
        registry.register(CBCParticles.SHRAPNEL_CLOUD, emitter((l, x, y, z, dx, dy, dz, o) ->
                new EmitterParticle.Burst(l, x, y, z, dx, dy, dz, o, CBCParticles.SHRAPNEL_SMOKE)));
        registry.register(CBCParticles.FLAK_CLOUD, emitter((l, x, y, z, dx, dy, dz, o) ->
                new EmitterParticle.Burst(l, x, y, z, dx, dy, dz, o, CBCParticles.FLAK_SMOKE)));
        registry.register(CBCParticles.CANNON_BLAST_WAVE,
                emitter((l, x, y, z, dx, dy, dz, o) -> new BlastWaveParticle(l, x, y, z, o, CBCSounds.FIRE_BIG_CANNON)));
        registry.register(CBCParticles.SHELL_BLAST_WAVE,
                emitter((l, x, y, z, dx, dy, dz, o) -> new BlastWaveParticle(l, x, y, z, o, CBCSounds.SHELL_EXPLOSION)));

        // start size, growth, friction, gravity, alpha, animation speed, colours, glows, spins
        puff(CBCParticles.CANNON_SMOKE, new PuffParticle.Style(0.45f, 1.6f, 0.9f, -0.01f, 1, 1.5f, 0xFFC060, 0xC8C8C8, true, false), true);
        puff(CBCParticles.SHELL_EXPLOSION_SMOKE, new PuffParticle.Style(0.22f, 0.8f, 0.8f, -0.005f, 1, 4, 0xFFA040, 0x909090, true, false), true);
        puff(CBCParticles.SHRAPNEL_SMOKE, new PuffParticle.Style(0.4f, 0.8f, 0.85f, -0.005f, 0.9f, 3, 0xFFFFFF, 0xD0D0D0, false, false), true);
        puff(CBCParticles.FLAK_SMOKE, new PuffParticle.Style(0.45f, 0.8f, 0.85f, 0, 0.9f, 3, 0xFFFFFF, 0x808080, true, false), true);
        puff(CBCParticles.SMOKE_SHELL_SMOKE, new PuffParticle.Style(1.2f, 0.5f, 0.96f, 0, 0.95f, 1, 0xF0F0F0, 0xF0F0F0, false, false), true);
        puff(CBCParticles.TRAIL_SMOKE, new PuffParticle.Style(0.22f, 1.2f, 0.98f, -0.001f, 0.45f, 1, 0xB0B0B0, 0xB0B0B0, false, false), false);
        puff(CBCParticles.DEBRIS_SMOKE, new PuffParticle.Style(0.3f, 1.5f, 0.9f, -0.003f, 0.7f, 1, 0x9A8F80, 0x9A8F80, false, false), true);
        puff(CBCParticles.SPLINTER, new PuffParticle.Style(0.16f, 0, 0.95f, 0.9f, 1, 1, 0xFFFFFF, 0xFFFFFF, false, true), false);
        puff(CBCParticles.GLASS_SHARD, new PuffParticle.Style(0.14f, 0, 0.95f, 0.9f, 1, 1, 0xFFFFFF, 0xFFFFFF, false, true), false);
        puff(CBCParticles.LEAF, new PuffParticle.Style(0.14f, 0, 0.9f, 0.3f, 1, 1, 0xFFFFFF, 0xFFFFFF, false, true), false);
        puff(CBCParticles.SPARK, new PuffParticle.Style(0.07f, 0, 0.92f, 0.6f, 1, 1, 0xFFF0A0, 0xFF8020, true, true), false);
        puff(CBCParticles.SPLASH_SPRAY, new PuffParticle.Style(0.25f, 0.3f, 0.95f, 0.8f, 0.9f, 1, 0xFFFFFF, 0xFFFFFF, false, false), false);
    }

    @FunctionalInterface
    private interface Factory {
        Particle create(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, CBCEffectOptions options);
    }

    private static ParticleProvider<CBCEffectOptions> emitter(Factory factory) {
        return (options, level, x, y, z, dx, dy, dz, random) -> factory.create(level, x, y, z, dx, dy, dz, options);
    }

    private static void puff(ParticleType<CBCEffectOptions> type, PuffParticle.Style style, boolean animated) {
        ParticleProviderRegistry.getInstance().register(type, sprites -> (options, level, x, y, z, dx, dy, dz, random) ->
                new PuffParticle(level, x, y, z, dx, dy, dz, sprites, style, options.size(), options.ticks(), animated));
    }

    private CBCParticleClient() {
    }
}
