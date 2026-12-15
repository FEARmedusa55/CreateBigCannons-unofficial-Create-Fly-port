package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.content.contraptions.render.ClientContraption;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity;
import rbasamoyai.createbigcannons.network.CannonSectionPayload;

/** Takes a changed section of an assembled cannon from the server, including the copy Create draws it from. */
final class CannonSectionClient {
    private CannonSectionClient() {
    }

    static BlockEntity renderedBlockEntity(MountedBigCannonContraption cannon, net.minecraft.core.BlockPos localPos) {
        return cannon.clientContraption.get() instanceof ClientContraption client ? client.getBlockEntity(localPos) : null;
    }

    static void register() {
        MountedBigCannonContraption.clientBlockEntity = CannonSectionClient::renderedBlockEntity;
        ClientPlayNetworking.registerGlobalReceiver(CannonSectionPayload.TYPE, (payload, context) -> {
            Entity entity = context.client().level == null ? null : context.client().level.getEntity(payload.entityId());
            if (!(entity instanceof PitchOrientedContraptionEntity cannon)
                    || !(cannon.getContraption() instanceof MountedBigCannonContraption mounted)) return;
            mounted.applySectionData(payload.localPos(), payload.data());
            if (renderedBlockEntity(mounted, payload.localPos()) instanceof QuickfiringBreechBlockEntity breech) {
                breech.applyAnimation(payload.data().getIntOr("OpenProgress", 0), payload.data().getIntOr("OpenDirection", 0));
            }
        });
    }
}
