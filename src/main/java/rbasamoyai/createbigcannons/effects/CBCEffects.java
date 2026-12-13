package rbasamoyai.createbigcannons.effects;

import rbasamoyai.createbigcannons.CreateBigCannons;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Server side: asks nearby clients to draw an effect. */
public final class CBCEffects {
    private static final TagKey<Block> SPARKS = tag("spark_effect_on_impact");
    private static final TagKey<Block> SPLINTERS = tag("splinter_effect_on_impact");
    private static final TagKey<Block> SHARDS = tag("glass_effect_on_impact");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
    }

    /** One particle, moving as given, that carries to far away players too. */
    public static void send(ServerLevel level, ParticleType<CBCEffectOptions> type, Vec3 at, Vec3 velocity, float size,
                            float power, int ticks) {
        level.sendParticles(new CBCEffectOptions(type, size, power, ticks), true, true, at.x, at.y, at.z, 0,
                velocity.x, velocity.y, velocity.z, 1);
    }

    /** Several particles scattered around a point. */
    public static void scatter(ServerLevel level, ParticleType<CBCEffectOptions> type, Vec3 at, int count, double spread,
                               double speed, float size, int ticks) {
        level.sendParticles(new CBCEffectOptions(type, size, 0, ticks), true, true, at.x, at.y, at.z, count,
                spread, spread, spread, speed);
    }

    /** What flies off a block that was hit, going by what it sounds like. */
    public static void blockHit(ServerLevel level, BlockState state, Vec3 at, Vec3 away, boolean big) {
        SoundType sound = state.getSoundType();
        Vec3 out = at.add(away.scale(0.3));
        int count = big ? 16 : 4;
        float size = big ? 1 : 0.6f;
        if (state.is(SPARKS) || sound == SoundType.METAL || sound == SoundType.NETHERITE_BLOCK || sound == SoundType.ANVIL
                || sound == SoundType.COPPER || sound == SoundType.IRON) {
            scatter(level, CBCParticles.SPARK, out, count, 0.1, 0.35, size, 10);
        } else if (state.is(SPLINTERS) || sound == SoundType.WOOD || sound == SoundType.BAMBOO_WOOD || sound == SoundType.CHERRY_WOOD
                || sound == SoundType.NETHER_WOOD || sound == SoundType.LADDER) {
            scatter(level, CBCParticles.SPLINTER, out, count, 0.2, 0.25, size, 40);
        } else if (state.is(SHARDS) || sound == SoundType.GLASS) {
            scatter(level, CBCParticles.GLASS_SHARD, out, count, 0.2, 0.25, size, 40);
        } else if (sound == SoundType.GRASS || sound == SoundType.CHERRY_LEAVES || sound == SoundType.AZALEA_LEAVES) {
            scatter(level, CBCParticles.LEAF, out, count, 0.3, 0.15, size, 40);
        }
        scatter(level, CBCParticles.DEBRIS_SMOKE, out, big ? 10 : 2, big ? 0.4 : 0.1, 0.05, big ? 2 : 0.7f, big ? 60 : 25);
    }

    /** A splash where a projectile goes into water. */
    public static void splash(ServerLevel level, Vec3 from, Vec3 to, boolean big) {
        BlockPos before = BlockPos.containing(from);
        BlockPos after = BlockPos.containing(to);
        if (before.equals(after) || !level.getFluidState(after).is(FluidTags.WATER)
                || level.getFluidState(before).is(FluidTags.WATER)) return;
        Vec3 at = new Vec3(to.x, after.getY() + 1, to.z);
        scatter(level, CBCParticles.SPLASH_SPRAY, at, big ? 40 : 6, big ? 0.6 : 0.1, big ? 0.25 : 0.1, big ? 2 : 0.7f, 30);
    }

    private CBCEffects() {
    }
}
