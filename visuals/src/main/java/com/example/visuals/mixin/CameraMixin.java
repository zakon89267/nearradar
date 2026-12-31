package com.example.visuals.mixin;

import com.example.visuals.Module;
import com.example.visuals.Settings;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class CameraMixin {
	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true, require = 0)
	private void visuals$noShake(CallbackInfo info) {
		if (Module.REMOVALS.enabled) info.cancel();
	}

	@Inject(method = "getProjectionMatrix", at = @At("RETURN"), require = 0)
	private void visuals$stretch(CallbackInfoReturnable<Matrix4f> info) {
		if (Module.ASPECT.enabled) info.getReturnValue().scaleLocal(0.6f + Settings.SLIDERS[4] * 0.8f, 1f, 1f);
	}
}
