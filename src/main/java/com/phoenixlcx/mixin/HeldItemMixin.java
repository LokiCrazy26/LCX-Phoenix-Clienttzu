package com.phoenixlcx.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phoenixlcx.ViewModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class HeldItemMixin {
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void phoenix$scale(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack pose,
                               SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.pushPose();
        if (context.firstPerson()) {
            float s = ViewModel.scale(stack);
            pose.scale(s, s, s);
        }
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void phoenix$restore(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                 SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
