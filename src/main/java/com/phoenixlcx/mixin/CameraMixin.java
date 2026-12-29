package com.phoenixlcx.mixin;

import com.phoenixlcx.View;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setRotation(float yRot, float xRot);
    @Shadow protected abstract void setPosition(double x, double y, double z);

    @Inject(method = "setup", at = @At("TAIL"))
    private void phoenix$view(CallbackInfo ci) {
        var pos = View.position();
        if (pos == null) return;
        setRotation(View.yaw, View.pitch);
        setPosition(pos.x, pos.y, pos.z);
        detached = true;
    }
}
