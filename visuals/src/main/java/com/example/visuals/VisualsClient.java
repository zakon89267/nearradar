package com.example.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisualsClient implements ClientModInitializer {
	public static KeyMapping menuKey;
	public static KeyMapping wheelKey;

	@Override
	public void onInitializeClient() {
		Settings.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("visuals", "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.visuals.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

		wheelKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.visuals.wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_CAPS_LOCK, category));
		Phrases.load();
		Combat.init();
		AutoEzz.init();
		TotemSounds.load();
		Extras.init();

		ClientLifecycleEvents.CLIENT_STARTED.register(client -> Art.loadCustom());

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (wheelKey.consumeClick()) {
				if (Module.CHAT_WHEEL.enabled && client.player != null && client.screen == null) {
					client.setScreen(new WheelScreen());
				}
			}
			while (menuKey.consumeClick()) {
				if (client.screen == null) client.setScreen(new MenuScreen());
			}
			if (Module.MAIN_MENU.enabled && client.screen != null && client.screen.getClass() == TitleScreen.class) {
				client.setScreen(new MainMenuScreen());
			}
			Effects.tick(client);
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("visuals", "hud"), (graphics, delta) -> {
			Minecraft mc = Minecraft.getInstance();
			if (!mc.options.hideGui && !(mc.screen instanceof MenuScreen)) Hud.draw(graphics);
		});

		// свой прицел вместо обычного
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, delta) -> {
			Minecraft mc = Minecraft.getInstance();
			if (!Module.CROSSHAIR.enabled) {
				original.render(graphics, delta);
			} else if (!mc.options.hideGui && mc.options.getCameraType().isFirstPerson()) {
				int x = graphics.guiWidth() / 2;
				int y = graphics.guiHeight() / 2;
				int color = Settings.color();
				int end = 3 + (int) (Settings.SLIDERS[2] * 8);
				graphics.fill(x - end + 1, y, x - 1, y + 1, color);
				graphics.fill(x + 2, y, x + end, y + 1, color);
				graphics.fill(x, y - end + 1, x + 1, y - 1, color);
				graphics.fill(x, y + 2, x + 1, y + end, color);
				graphics.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
			}
		});
	}
}
