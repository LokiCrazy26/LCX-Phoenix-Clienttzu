package com.phoenixlcx.mixin;

import com.phoenixlcx.Extras;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void phoenix$zoom(CallbackInfoReturnable<Float> cir) {
        if (Extras.zooming()) cir.setReturnValue(cir.getReturnValueF() * 0.25f);
    }
}
