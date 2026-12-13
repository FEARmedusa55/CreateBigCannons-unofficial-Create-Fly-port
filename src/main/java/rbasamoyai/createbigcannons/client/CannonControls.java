package rbasamoyai.createbigcannons.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageEntity;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.network.CannonControlPayload;

/** While riding a cannon: move keys drive, C pitches, attack fires, the wheel sets the rate of fire. */
public final class CannonControls {
    private static final KeyMapping PITCH = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + CreateBigCannons.MOD_ID + ".pitch_mode", InputConstants.Type.KEYBOARD, InputConstants.KEY_C,
            KeyMapping.Category.MISC));

    public static boolean riding(Minecraft client) {
        if (client.player == null) return false;
        Entity vehicle = client.player.getVehicle();
        return vehicle instanceof CannonCarriageEntity || vehicle instanceof PitchOrientedContraptionEntity;
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!riding(client) || client.gui.screen() != null) return;
            int keys = (client.options.keyUp.isDown() ? CannonControlPayload.FORWARD : 0)
                    | (client.options.keyDown.isDown() ? CannonControlPayload.BACKWARD : 0)
                    | (client.options.keyLeft.isDown() ? CannonControlPayload.LEFT : 0)
                    | (client.options.keyRight.isDown() ? CannonControlPayload.RIGHT : 0)
                    | (PITCH.isDown() ? CannonControlPayload.PITCH : 0)
                    | (client.options.keyAttack.isDown() ? CannonControlPayload.FIRE : 0);
            if (keys != 0) ClientPlayNetworking.send(new CannonControlPayload(keys, 0));
        });
        // the attack key is the trigger up here, not a punch
        ClientPreAttackCallback.EVENT.register((client, player, clicks) -> riding(client));
    }

    public static boolean scroll(double amount) {
        Minecraft client = Minecraft.getInstance();
        if (amount == 0 || !riding(client) || client.gui.screen() != null) return false;
        ClientPlayNetworking.send(new CannonControlPayload(0, amount > 0 ? 1 : -1));
        return true;
    }

    private CannonControls() {
    }
}
