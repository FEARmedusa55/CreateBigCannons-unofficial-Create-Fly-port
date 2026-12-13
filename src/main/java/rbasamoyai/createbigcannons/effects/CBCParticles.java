package rbasamoyai.createbigcannons.effects;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import rbasamoyai.createbigcannons.CreateBigCannons;

public class CBCParticles {
    public static final ParticleType<CBCEffectOptions> BIG_CANNON_PLUME = register("big_cannon_plume");
    public static final ParticleType<CBCEffectOptions> AUTOCANNON_PLUME = register("autocannon_plume");
    public static final ParticleType<CBCEffectOptions> DROP_MORTAR_PLUME = register("drop_mortar_plume");
    public static final ParticleType<CBCEffectOptions> CANNON_BLAST_WAVE = register("cannon_blast_wave");
    public static final ParticleType<CBCEffectOptions> SHELL_BLAST_WAVE = register("shell_blast_wave");
    public static final ParticleType<CBCEffectOptions> SHELL_EXPLOSION_CLOUD = register("shell_explosion_cloud");
    public static final ParticleType<CBCEffectOptions> SHRAPNEL_CLOUD = register("shrapnel_cloud");
    public static final ParticleType<CBCEffectOptions> FLAK_CLOUD = register("flak_cloud");
    public static final ParticleType<CBCEffectOptions> CANNON_SMOKE = register("cannon_smoke");
    public static final ParticleType<CBCEffectOptions> SHELL_EXPLOSION_SMOKE = register("shell_explosion_smoke");
    public static final ParticleType<CBCEffectOptions> SHRAPNEL_SMOKE = register("shrapnel_smoke");
    public static final ParticleType<CBCEffectOptions> FLAK_SMOKE = register("flak_smoke");
    public static final ParticleType<CBCEffectOptions> SMOKE_SHELL_SMOKE = register("smoke_shell_smoke");
    public static final ParticleType<CBCEffectOptions> TRAIL_SMOKE = register("trail_smoke");
    public static final ParticleType<CBCEffectOptions> DEBRIS_SMOKE = register("debris_smoke");
    public static final ParticleType<CBCEffectOptions> SPLINTER = register("splinter");
    public static final ParticleType<CBCEffectOptions> GLASS_SHARD = register("glass_shard");
    public static final ParticleType<CBCEffectOptions> LEAF = register("leaf");
    public static final ParticleType<CBCEffectOptions> SPARK = register("spark");
    public static final ParticleType<CBCEffectOptions> SPLASH_SPRAY = register("splash_spray");

    private static ParticleType<CBCEffectOptions> register(String name) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, CreateBigCannons.resource(name),
                FabricParticleTypes.complex(true, CBCEffectOptions::codec, CBCEffectOptions::streamCodec));
    }

    public static void load() {
    }
}
