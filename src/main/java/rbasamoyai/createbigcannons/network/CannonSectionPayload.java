package rbasamoyai.createbigcannons.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import rbasamoyai.createbigcannons.CreateBigCannons;

/** The data of one section of an assembled cannon, after it changed on the server. */
public record CannonSectionPayload(int entityId, BlockPos localPos, CompoundTag data) implements CustomPacketPayload {
    public static final Type<CannonSectionPayload> TYPE = new Type<>(CreateBigCannons.resource("cannon_section"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CannonSectionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CannonSectionPayload::entityId,
            BlockPos.STREAM_CODEC, CannonSectionPayload::localPos,
            ByteBufCodecs.COMPOUND_TAG, CannonSectionPayload::data,
            CannonSectionPayload::new);

    @Override
    public Type<CannonSectionPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
    }
}
