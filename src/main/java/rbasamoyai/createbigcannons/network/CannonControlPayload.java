package rbasamoyai.createbigcannons.network;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageEntity;
import rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;

/** What a player riding a cannon is pressing, and any turn of the scroll wheel. */
public record CannonControlPayload(int keys, int scroll) implements CustomPacketPayload {
    public static final int FORWARD = 1, BACKWARD = 2, LEFT = 4, RIGHT = 8, PITCH = 16, FIRE = 32;
    public static final Type<CannonControlPayload> TYPE = new Type<>(CreateBigCannons.resource("cannon_control"));
    public static final StreamCodec<ByteBuf, CannonControlPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CannonControlPayload::keys, ByteBufCodecs.VAR_INT, CannonControlPayload::scroll,
            CannonControlPayload::new);

    @Override
    public Type<CannonControlPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) -> payload.apply(context.player()));
    }

    private boolean has(int key) {
        return (this.keys & key) != 0;
    }

    private void apply(Player player) {
        Entity vehicle = player.getVehicle();
        int scrolled = Integer.signum(this.scroll);
        if (vehicle instanceof CannonCarriageEntity carriage) {
            carriage.setInput(this.has(FORWARD), this.has(BACKWARD), this.has(LEFT), this.has(RIGHT), this.has(PITCH));
            if (this.has(FIRE)) carriage.fire();
            if (scrolled != 0) carriage.scrollFireRate(scrolled);
        } else if (vehicle instanceof PitchOrientedContraptionEntity cannon
                && cannon.getContraption() instanceof AbstractMountedCannonContraption mounted
                && player.level() instanceof net.minecraft.server.level.ServerLevel level) {
            if (this.has(FIRE)) mounted.pullTrigger(level, cannon);
            if (scrolled != 0) mounted.scrollFireRate(level, player, scrolled);
        }
    }
}
