package com.example.visuals.mixin;

import com.example.visuals.TotemSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class TotemMixin {
	// событие 35 = сработал тотем бессмертия
	@Inject(method = "handleEntityEvent", at = @At("TAIL"))
	private void visuals$onTotem(ClientboundEntityEventPacket packet, CallbackInfo info) {
		Minecraft mc = Minecraft.getInstance();
		if (packet.getEventId() == 35 && mc.level != null) {
			TotemSounds.onTotem(packet.getEntity(mc.level));
		}
	}
}
