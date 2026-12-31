package com.example.visuals.mixin;

import com.example.visuals.Module;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class FireMixin {
	@Inject(method = "renderFire", at = @At("HEAD"), cancellable = true, require = 0)
	private static void visuals$noFire(CallbackInfo info) {
		if (Module.REMOVALS.enabled) info.cancel();
	}
}
