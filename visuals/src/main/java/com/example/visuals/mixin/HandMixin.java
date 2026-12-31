package com.example.visuals.mixin;

import com.example.visuals.Module;
import com.example.visuals.Settings;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Animations: сдвигает руки по ползункам. */
@Mixin(ItemInHandRenderer.class)
public class HandMixin {
	@Inject(method = "renderHandsWithItems", at = @At("HEAD"), require = 0)
	private void visuals$move(CallbackInfo info, @Local(argsOnly = true) PoseStack pose) {
		pose.pushPose();
		if (Module.ANIMATIONS.enabled) {
			pose.translate(Settings.SLIDERS[5] - 0.5f, Settings.SLIDERS[6] - 0.5f, 0.5f - Settings.SLIDERS[7]);
		}
	}

	@Inject(method = "renderHandsWithItems", at = @At("RETURN"), require = 0)
	private void visuals$restore(CallbackInfo info, @Local(argsOnly = true) PoseStack pose) {
		pose.popPose();
	}
}
