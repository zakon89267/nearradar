package com.example.nearradar;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class NearRadarClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		RadarConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("nearradar", "main"));
		KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.nearradar.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
		KeyMapping move = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.nearradar.move", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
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
			if (RadarConfig.enabled && !mc.options.hideGui && !(mc.screen instanceof MoveScreen)) {
				RadarPanel.draw(graphics);
			}
		});
	}
}
