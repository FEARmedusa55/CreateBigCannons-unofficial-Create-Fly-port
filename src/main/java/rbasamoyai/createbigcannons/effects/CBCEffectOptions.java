package rbasamoyai.createbigcannons.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** What every effect here needs: how big, how strong and how long. Each particle type reads them its own way. */
public record CBCEffectOptions(ParticleType<CBCEffectOptions> type, float size, float power, int ticks)
        implements ParticleOptions {
    public static MapCodec<CBCEffectOptions> codec(ParticleType<CBCEffectOptions> type) {
        return RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.FLOAT.fieldOf("size").forGetter(CBCEffectOptions::size),
                Codec.FLOAT.fieldOf("power").forGetter(CBCEffectOptions::power),
                Codec.INT.fieldOf("ticks").forGetter(CBCEffectOptions::ticks))
                .apply(i, (size, power, ticks) -> new CBCEffectOptions(type, size, power, ticks)));
    }

    public static StreamCodec<RegistryFriendlyByteBuf, CBCEffectOptions> streamCodec(ParticleType<CBCEffectOptions> type) {
        return StreamCodec.composite(ByteBufCodecs.FLOAT, CBCEffectOptions::size, ByteBufCodecs.FLOAT, CBCEffectOptions::power,
                ByteBufCodecs.VAR_INT, CBCEffectOptions::ticks,
                (size, power, ticks) -> new CBCEffectOptions(type, size, power, ticks));
    }

    @Override
    public ParticleType<CBCEffectOptions> getType() {
        return this.type;
    }
}
