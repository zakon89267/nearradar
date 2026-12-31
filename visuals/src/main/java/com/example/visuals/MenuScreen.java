package com.example.visuals;

import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
	private static final int W = 316;
	private static final int H = 166;
	private static final int SIDE_W = 96;
	private static final int CARD_W = 147;
	private static final int CARD_H = 20;
	private static boolean utilsTab;
	private final long openedAt = System.currentTimeMillis();
	private final float[] knobs = new float[Module.values().length];
	private Module dragged;
	private int slider = -1;
	private double grabX;
	private double grabY;

	public MenuScreen() {
		super(Component.literal("3AKON Visuals"));
		for (Module m : Module.values()) knobs[m.ordinal()] = m.enabled ? 1 : 0;
	}

	private List<Module> shown() {
		return Arrays.stream(Module.values()).filter(m -> m.utils == utilsTab).toList();
	}

	private int left() {
		return Math.max(0, (width - W - 6 - SIDE_W) / 2);
	}

	private int top() {
		float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 200f);
		return (height - H) / 2 + (int) ((1 - t) * (1 - t) * 28);
	}

	private int sideX() {
		return Math.min(left() + W + 6, width - SIDE_W);
	}

	private int cardX(int i) {
		return left() + 8 + (i % 2) * (CARD_W + 6);
	}

	private int cardY(int i) {
		return top() + 32 + (i / 2) * (CARD_H + 5);
	}

	private int sliderY(int i) {
		return top() + 46 + i * 26;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.fill(0, 0, width, height, 0x80000000);
		Hud.draw(g);

		int x = left();
		int y = top();
		Draw.rounded(g, x, y, W, H, 0xF61E1E1E);
		Draw.rounded(g, x, y - 26, 22, 22, Settings.color());
		g.drawCenteredString(font, "3A", x + 11, y - 19, 0xFFFFFFFF);
		g.drawString(font, "3AKON Visuals", x + 28, y - 19, 0xFFFFFFFF);

		tab(g, width, x + W / 2 - 52, y + 8, "Render", !utilsTab);
		tab(g, width, x + W / 2 + 4, y + 8, "Utils", utilsTab);

		List<Module> modules = shown();
		for (int i = 0; i < modules.size(); i++) {
			Module m = modules.get(i);
			int cx = cardX(i);
			int cy = cardY(i);
			boolean hover = Draw.inside(mouseX, mouseY, cx, cy, CARD_W, CARD_H);
			Draw.rounded(g, cx, cy, CARD_W, CARD_H, hover ? 0xFF323232 : 0xFF272727);
			g.drawString(font, m.title, cx + 7, cy + 6, 0xFFFFFFFF);

			// переключатель с плавным движением
			float target = m.enabled ? 1 : 0;
			knobs[m.ordinal()] += (target - knobs[m.ordinal()]) * 0.25f;
			Draw.rounded(g, cx + CARD_W - 27, cy + 5, 20, 10, m.enabled ? Settings.color() : 0xFF2F3640);
			int knob = cx + CARD_W - 26 + Math.round(knobs[m.ordinal()] * 10);
			Draw.rounded(g, knob, cy + 6, 8, 8, 0xFFFFFFFF);
		}

		Draw.rounded(g, x + 8, y + H - 28, W - 16, 20, 0xFF272727);
		g.drawCenteredString(font, "Цвет: " + Settings.COLOR_NAMES[Settings.colorIndex],
				x + W / 2, y + H - 22, Settings.color());

		int sx = sideX();
		Draw.rounded(g, sx, y + 28, SIDE_W, 16 + Settings.SLIDERS.length * 26, 0xF61E1E1E);
		g.drawString(font, "Настройки", sx + 6, y + 33, 0xFFAAAAAA);
		for (int i = 0; i < Settings.SLIDERS.length; i++) {
			int sy = sliderY(i);
			g.drawString(font, Settings.SLIDER_NAMES[i], sx + 6, sy, 0xFFFFFFFF);
			int bar = SIDE_W - 12;
			int filled = Math.round(Settings.SLIDERS[i] * bar);
			g.fill(sx + 6, sy + 13, sx + 6 + bar, sy + 16, 0xFF3A3A3A);
			g.fill(sx + 6, sy + 13, sx + 6 + filled, sy + 16, Settings.color());
			Draw.rounded(g, sx + 3 + filled, sy + 11, 7, 7, 0xFFFFFFFF);
		}
	}

	private void tab(GuiGraphics g, int screenWidth, int x, int y, String name, boolean active) {
		Draw.rounded(g, x, y, 48, 16, active ? 0xFF3A3A3A : 0xFF252525);
		g.drawCenteredString(font, name, x + 24, y + 4, active ? 0xFFFFFFFF : 0xFF999999);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		// без размытия, чтобы было видно панели
	}

	private void setSlider(double mouseX) {
		float value = (float) ((mouseX - sideX() - 6) / (SIDE_W - 12));
		Settings.SLIDERS[slider] = Math.max(0f, Math.min(1f, value));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		if (event.button() != 0) return super.mouseClicked(event, doubled);
		double mx = event.x();
		double my = event.y();
		int x = left();
		int y = top();

		if (Draw.inside(mx, my, x + W / 2 - 52, y + 8, 48, 16)) {
			utilsTab = false;
			return true;
		}
		if (Draw.inside(mx, my, x + W / 2 + 4, y + 8, 48, 16)) {
			utilsTab = true;
			return true;
		}
		List<Module> modules = shown();
		for (int i = 0; i < modules.size(); i++) {
			if (Draw.inside(mx, my, cardX(i), cardY(i), CARD_W, CARD_H)) {
				modules.get(i).enabled = !modules.get(i).enabled;
				Settings.save();
				return true;
			}
		}
		if (Draw.inside(mx, my, x + 8, y + H - 28, W - 16, 20)) {
			Settings.nextColor();
			Settings.save();
			return true;
		}
		for (int i = 0; i < Settings.SLIDERS.length; i++) {
			if (Draw.inside(mx, my, sideX(), sliderY(i) + 8, SIDE_W, 13)) {
				slider = i;
				setSlider(mx);
				return true;
			}
		}
		if (Draw.inside(mx, my, x, y, W, H)) return true;

		for (Module m : Module.values()) {
			// у этих модулей нет панели, которую можно тащить
			if (!m.enabled || m.x == 0 && m.y == 0) continue;
			int px = Math.max(0, Math.min(m.x, width - m.width));
			int py = Math.max(0, Math.min(m.y, height - m.height));
			if (Draw.inside(mx, my, px, py, m.width, m.height)) {
				dragged = m;
				grabX = mx - px;
				grabY = my - py;
				return true;
			}
		}
		return super.mouseClicked(event, doubled);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (slider >= 0) {
			setSlider(event.x());
			return true;
		}
		if (dragged == null) return super.mouseDragged(event, dragX, dragY);
		dragged.x = (int) Math.max(0, Math.min(event.x() - grabX, width - dragged.width));
		dragged.y = (int) Math.max(0, Math.min(event.y() - grabY, height - dragged.height));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragged = null;
		slider = -1;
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
