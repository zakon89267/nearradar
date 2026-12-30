package com.example.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
	private static final int W = 280;
	private static final int H = 158;
	private static final int CARD_W = 128;
	private static final int CARD_H = 22;
	private final long openedAt = System.currentTimeMillis();
	private Module dragged;
	private double grabX;
	private double grabY;

	public MenuScreen() {
		super(Component.literal("3AKON Visuals"));
	}

	private int left() {
		return (width - W) / 2;
	}

	private int top() {
		// окно плавно выезжает снизу при открытии
		float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 180f);
		return (height - H) / 2 + (int) ((1 - t) * (1 - t) * 24);
	}

	private int cardX(int i) {
		return left() + 8 + (i % 2) * (CARD_W + 8);
	}

	private int cardY(int i) {
		return top() + 34 + (i / 2) * (CARD_H + 5);
	}

	private static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private static void rounded(GuiGraphics g, int x, int y, int w, int h, int color) {
		g.fill(x + 2, y, x + w - 2, y + 1, color);
		g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
		g.fill(x, y + 2, x + w, y + h - 2, color);
		g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
		g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.fill(0, 0, width, height, 0x60000000);
		Hud.draw(g);

		int x = left();
		int y = top();
		rounded(g, x, y, W, H, 0xF0121220);
		g.fill(x + 8, y + 26, x + W - 8, y + 27, Settings.color());
		g.drawCenteredString(font, "3AKON Visuals", width / 2, y + 10, Settings.color());

		Module[] modules = Module.values();
		for (int i = 0; i < modules.length; i++) {
			int cx = cardX(i);
			int cy = cardY(i);
			boolean hover = inside(mouseX, mouseY, cx, cy, CARD_W, CARD_H);
			rounded(g, cx, cy, CARD_W, CARD_H, hover ? 0xFF2A2A40 : 0xFF1C1C2C);
			g.drawString(font, modules[i].title, cx + 7, cy + 7, 0xFFFFFFFF);
			boolean on = modules[i].enabled;
			rounded(g, cx + CARD_W - 25, cy + 6, 19, 10, on ? Settings.color() : 0xFF44445A);
			rounded(g, cx + CARD_W - (on ? 15 : 24), cy + 7, 8, 8, 0xFFFFFFFF);
		}

		int i = modules.length;
		rounded(g, cardX(i), cardY(i), CARD_W, CARD_H, 0xFF1C1C2C);
		g.drawCenteredString(font, "Цвет: " + Settings.COLOR_NAMES[Settings.colorIndex],
				cardX(i) + CARD_W / 2, cardY(i) + 7, Settings.color());
		g.drawCenteredString(font, "Панели можно перетаскивать мышкой", width / 2, y + H - 13, 0xFF9999AA);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		// без размытия, чтобы было видно панели
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		if (event.button() != 0) return super.mouseClicked(event, doubled);
		Module[] modules = Module.values();
		for (int i = 0; i <= modules.length; i++) {
			if (inside(event.x(), event.y(), cardX(i), cardY(i), CARD_W, CARD_H)) {
				if (i == modules.length) Settings.nextColor();
				else modules[i].enabled = !modules[i].enabled;
				Settings.save();
				return true;
			}
		}
		if (inside(event.x(), event.y(), left(), top(), W, H)) return true;

		for (Module m : modules) {
			if (!m.enabled || m == Module.CROSSHAIR) continue;
			int x = Math.max(0, Math.min(m.x, width - m.width));
			int y = Math.max(0, Math.min(m.y, height - m.height));
			if (inside(event.x(), event.y(), x, y, m.width, m.height)) {
				dragged = m;
				grabX = event.x() - x;
				grabY = event.y() - y;
				return true;
			}
		}
		return super.mouseClicked(event, doubled);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragged == null) return super.mouseDragged(event, dragX, dragY);
		dragged.x = (int) Math.max(0, Math.min(event.x() - grabX, width - dragged.width));
		dragged.y = (int) Math.max(0, Math.min(event.y() - grabY, height - dragged.height));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragged = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (VisualsClient.menuKey.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		Settings.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
