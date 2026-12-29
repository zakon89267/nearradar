package com.example.nearradar;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public class NearRadarClient implements ClientModInitializer {
	// время, до которого длится КД после боя
	private long combatUntil;

	private void startCombat() {
		combatUntil = System.currentTimeMillis() + RadarConfig.combatSeconds * 1000L;
	}

	@Override
	public void onInitializeClient() {
		RadarConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("nearradar", "main"));
		KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.nearradar.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
		KeyMapping move = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.nearradar.move", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));

		// КД начинается, когда ты бьёшь игрока
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof Player) {
				startCombat();
			}
			return InteractionResult.PASS;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			// или когда получаешь урон, а рядом есть другой игрок
			if (client.player != null && client.level != null && client.player.hurtTime > 0
					&& client.level.players().stream()
							.anyMatch(p -> p != client.player && client.player.distanceTo(p) <= 8)) {
				startCombat();
			}
			while (toggle.consumeClick()) {
				RadarConfig.enabled = !RadarConfig.enabled;
				RadarConfig.save();
			}
			while (move.consumeClick()) {
				client.setScreen(new MoveScreen());
			}
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nearradar", "list"), (graphics, delta) -> {
			Minecraft mc = Minecraft.getInstance();
			if (RadarConfig.enabled && System.currentTimeMillis() >= combatUntil
					&& !mc.options.hideGui && !(mc.screen instanceof MoveScreen)) {
				RadarPanel.draw(graphics);
			}
		});
	}
}
