package com.example.chatwheel;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class WheelScreen extends Screen {
	private static final int BOX_HEIGHT = 16;
	private static final int BLUE = 0xFF33AAFF;

	public WheelScreen() {
		super(Component.literal("Chat Wheel"));
	}

	private double radiusX() {
		return Math.min(width * 0.34, 180);
	}

	private double radiusY() {
		return Math.min(height * 0.38, 130);
	}

	private int boxWidth() {
		return (int) Math.min(120, radiusX() * 0.58 - 2);
	}

	private int boxX(int i) {
		return (int) (width / 2 + Math.cos(Math.toRadians(i * 36 - 90)) * radiusX()) - boxWidth() / 2;
	}

	private int boxY(int i) {
		return (int) (height / 2 + Math.sin(Math.toRadians(i * 36 - 90)) * radiusY()) - BOX_HEIGHT / 2;
	}

	private int slotAt(double mouseX, double mouseY) {
		for (int i = 0; i < Phrases.LIST.length; i++) {
			if (mouseX >= boxX(i) && mouseX < boxX(i) + boxWidth()
					&& mouseY >= boxY(i) && mouseY < boxY(i) + BOX_HEIGHT) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);

		// синий круг
		int cx = width / 2;
		int cy = height / 2;
		int outer = (int) (Math.min(radiusX(), radiusY()) * 0.6);
		int inner = outer - 3;
		for (int dy = -outer; dy <= outer; dy++) {
			int out = (int) Math.sqrt(outer * outer - dy * dy);
			if (Math.abs(dy) >= inner) {
				graphics.fill(cx - out, cy + dy, cx + out + 1, cy + dy + 1, BLUE);
			} else {
				int in = (int) Math.sqrt(inner * inner - dy * dy);
				graphics.fill(cx - out, cy + dy, cx - in, cy + dy + 1, BLUE);
				graphics.fill(cx + in + 1, cy + dy, cx + out + 1, cy + dy + 1, BLUE);
			}
		}

		int hovered = slotAt(mouseX, mouseY);
		for (int i = 0; i < Phrases.LIST.length; i++) {
			int x = boxX(i);
			int y = boxY(i);
			graphics.fill(x, y, x + boxWidth(), y + BOX_HEIGHT, i == hovered ? 0xE01E6FBF : 0xB0000000);
			String text = Phrases.LIST[i].isEmpty() ? "(пусто)" : Phrases.LIST[i];
			graphics.drawCenteredString(font, font.plainSubstrByWidth(text, boxWidth() - 4),
					x + boxWidth() / 2, y + 4, 0xFFFFFFFF);
		}

		graphics.drawCenteredString(font, "ЛКМ - отправить", cx, cy - 10, 0xFFFFFFFF);
		graphics.drawCenteredString(font, "ПКМ - изменить", cx, cy + 2, 0xFFFFFFFF);
		if (hovered >= 0) {
			graphics.drawCenteredString(font, Phrases.LIST[hovered], cx, height - 14, 0xFFFFD54F);
		}
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		// без размытия, чтобы было видно игру
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		int slot = slotAt(event.x(), event.y());
		if (slot < 0) return super.mouseClicked(event, doubled);

		if (event.button() == 1 || Phrases.LIST[slot].isBlank()) {
			minecraft.setScreen(new EditScreen(slot));
		} else if (event.button() == 0) {
			String phrase = Phrases.LIST[slot].strip();
			onClose();
			if (minecraft.player != null) {
				if (phrase.startsWith("/")) {
					minecraft.player.connection.sendCommand(phrase.substring(1));
				} else {
					minecraft.player.connection.sendChat(phrase);
				}
			}
		}
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (ChatWheelClient.openKey.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
