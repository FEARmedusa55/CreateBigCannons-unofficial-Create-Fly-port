package rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** What a fluid shell item holds. */
public record FluidFill(FluidVariant fluid, long amount) {
    public static final Codec<FluidFill> CODEC = RecordCodecBuilder.create(i -> i.group(
            FluidVariant.CODEC.fieldOf("fluid").forGetter(FluidFill::fluid),
            Codec.LONG.fieldOf("amount").forGetter(FluidFill::amount)).apply(i, FluidFill::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidFill> STREAM_CODEC = StreamCodec.composite(
            FluidVariant.PACKET_CODEC, FluidFill::fluid, ByteBufCodecs.VAR_LONG, FluidFill::amount, FluidFill::new);
}
