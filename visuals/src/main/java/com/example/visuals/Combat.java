package com.example.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/** КД после боя: пока оно идёт, near скрыт. */
public final class Combat {
	public static long until;

	public static void init() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof Player) {
				until = System.currentTimeMillis() + 30_000;
			}
			return InteractionResult.PASS;
		});
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null && client.level != null && client.player.hurtTime > 0
					&& client.level.players().stream()
							.anyMatch(p -> p != client.player && client.player.distanceTo(p) <= 8)) {
				until = System.currentTimeMillis() + 30_000;
			}
		});
	}
}
