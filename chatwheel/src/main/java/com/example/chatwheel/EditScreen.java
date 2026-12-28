package com.example.chatwheel;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class EditScreen extends Screen {
	private final int slot;
	private EditBox box;

	public EditScreen(int slot) {
		super(Component.literal("Фраза " + (slot + 1)));
		this.slot = slot;
	}

	@Override
	protected void init() {
		String value = box == null ? Phrases.LIST[slot] : box.getValue();
		int boxWidth = Math.min(300, width - 20);
		box = new EditBox(font, (width - boxWidth) / 2, height / 2 - 10, boxWidth, 20, title);
		box.setMaxLength(256);
		box.setValue(value);
		addRenderableWidget(box);
		addRenderableWidget(Button.builder(Component.literal("Сохранить"), button -> save())
				.bounds(width / 2 - 60, height / 2 + 20, 120, 20).build());
		setInitialFocus(box);
	}

	private void save() {
		Phrases.LIST[slot] = box.getValue();
		Phrases.save();
		onClose();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
			save();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(font, title, width / 2, height / 2 - 30, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(new WheelScreen());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
