package com.phoenixlcx.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phoenixlcx.ViewModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class FireMixin {
    @Inject(method = "renderFire", at = @At("HEAD"))
    private static void phoenix$lower(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
        pose.pushPose();
        pose.translate(0f, -ViewModel.fireDrop(), 0f);
    }

    @Inject(method = "renderFire", at = @At("RETURN"))
    private static void phoenix$restore(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
        pose.popPose();
    }
}
