package rbasamoyai.createbigcannons.mixin.client;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rbasamoyai.createbigcannons.client.CannonControls;

/** Scrolling on a cannon sets the rate of fire instead of the hotbar slot. */
@Mixin(MouseHandler.class)
public class MouseScrollMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void createbigcannons$fireRate(long window, double x, double y, CallbackInfo ci) {
        if (CannonControls.scroll(y)) ci.cancel();
    }
}
