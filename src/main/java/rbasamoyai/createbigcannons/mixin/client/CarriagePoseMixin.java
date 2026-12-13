package rbasamoyai.createbigcannons.mixin.client;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageEntity;

/** Whoever drives a carriage with no saddle walks beside it instead of sitting. */
@Mixin(AvatarRenderer.class)
public class CarriagePoseMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void createbigcannons$standBesideCarriage(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        if (avatar.getVehicle() instanceof CannonCarriageEntity carriage && !carriage.isSaddled()) state.isPassenger = false;
    }
}
