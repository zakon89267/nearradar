package com.example.nearradar;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MoveScreen extends Screen {
	private boolean dragging;
	private double grabX;
	private double grabY;

	public MoveScreen() {
		super(Component.literal("Near Radar"));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		RadarPanel.draw(graphics);
		graphics.drawCenteredString(font, "Тяни список мышкой. Esc - сохранить", width / 2, 10, 0xFFFFFFFF);
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		// без затемнения и размытия, чтобы было видно игру
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		int x = RadarPanel.x(width);
		int y = RadarPanel.y(height);
		if (event.button() == 0 && event.x() >= x && event.x() <= x + RadarPanel.width
				&& event.y() >= y && event.y() <= y + RadarPanel.height) {
			dragging = true;
			grabX = event.x() - x;
			grabY = event.y() - y;
			return true;
		}
		return super.mouseClicked(event, doubled);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragging) {
			RadarConfig.x = (int) (event.x() - grabX);
			RadarConfig.y = (int) (event.y() - grabY);
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = false;
		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		RadarConfig.x = RadarPanel.x(width);
		RadarConfig.y = RadarPanel.y(height);
		RadarConfig.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
