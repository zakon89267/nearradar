package com.example.chatwheel;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ChatWheelClient implements ClientModInitializer {
	public static KeyMapping openKey;

	@Override
	public void onInitializeClient() {
		Phrases.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("chatwheel", "main"));
		openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.chatwheel.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_CAPS_LOCK, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openKey.consumeClick()) {
				if (client.player != null && client.screen == null) {
					client.setScreen(new WheelScreen());
				}
			}
		});
	}
}
