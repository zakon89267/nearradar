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
	private static final int CARD_W = 147;
	private static final int CARD_H = 20;
	private static final String[] TABS = {"Render", "HUD", "Utils", "Setup"};
	private static Module.Tab tab = Module.Tab.RENDER;
	private final long openedAt = System.currentTimeMillis();
	private final float[] knobs = new float[Module.values().length];
	private Module dragged;
	private int slider = -1;
	private double grabX;
	private double grabY;

	public MenuScreen() {
		super(Component.literal("3AKOH Visuals"));
		for (Module m : Module.values()) knobs[m.ordinal()] = m.enabled ? 1 : 0;
	}

	private List<Module> shown() {
		return Arrays.stream(Module.values()).filter(m -> m.tab == tab).toList();
	}

	private int girlWidth() {
		return Math.max(0, Math.min(140, width - W - 12));
	}

	private int left() {
		return Math.max(0, (width - W - girlWidth()) / 2);
	}

	private int top() {
		float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 200f);
		return (height - H) / 2 + (int) ((1 - t) * (1 - t) * 28);
	}

	private int tabX(int i) {
		return left() + W / 2 - 114 + i * 58;
	}

	private int cardX(int i) {
		return left() + 8 + (i % 2) * (CARD_W + 6);
	}

	private int cardY(int i) {
		return top() + 32 + (i / 2) * (CARD_H + 5);
	}

	// на вкладке Setup: 4 ползунка в две колонки и три кнопки
	private int sliderX(int i) {
		return cardX(i);
	}

	private int sliderY(int i) {
		return top() + 34 + (i / 2) * 28;
	}

	private int buttonY(int i) {
		return top() + 92 + i * 23;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.fill(0, 0, width, height, 0x80000000);
		Hud.draw(g);

		int x = left();
		int y = top();
		int girlW = girlWidth();
		Art.forgetGirl();
		if (girlW > 50) Art.girl(g, x + W, y + H - girlW * 3 / 2, girlW);
		Draw.rounded(g, x, y, W, H, 0xF61E1E1E);

		for (int i = 0; i < TABS.length; i++) {
			boolean active = tab.ordinal() == i;
			Draw.rounded(g, tabX(i), y + 8, 54, 16, active ? 0xFF3A3A3A : 0xFF252525);
			g.drawCenteredString(font, TABS[i], tabX(i) + 27, y + 12, active ? 0xFFFFFFFF : 0xFF999999);
		}

		String hint = null;
		if (tab == Module.Tab.SETUP) {
			drawSetup(g);
		} else {
			List<Module> modules = shown();
			for (int i = 0; i < modules.size(); i++) {
				Module m = modules.get(i);
				int cx = cardX(i);
				int cy = cardY(i);
				boolean hover = Draw.inside(mouseX, mouseY, cx, cy, CARD_W, CARD_H);
				if (hover) hint = m == Module.TOTEM ? m.about + " (" + TotemSounds.status + ")" : m.about;
				Draw.rounded(g, cx, cy, CARD_W, CARD_H, hover ? 0xFF323232 : 0xFF272727);
				g.drawString(font, m.title, cx + 7, cy + 6, 0xFFFFFFFF);
				knobs[m.ordinal()] += ((m.enabled ? 1 : 0) - knobs[m.ordinal()]) * 0.25f;
				Draw.rounded(g, cx + CARD_W - 27, cy + 5, 20, 10, m.enabled ? Settings.color() : 0xFF2F3640);
				Draw.rounded(g, cx + CARD_W - 26 + Math.round(knobs[m.ordinal()] * 10), cy + 6, 8, 8, 0xFFFFFFFF);
			}
		}

		// сверху: название или подсказка о функции под курсором
		String top = hint == null ? "3AKOH Visuals" : hint;
		int w = font.width(top) + 16;
		int hx = Math.max(2, Math.min(x + (W - w) / 2, width - w - 2));
		Draw.rounded(g, hx, y - 22, w, 18, 0xF01E1E1E);
		g.fill(hx + 6, y - 5, hx + w - 6, y - 4, Settings.color());
		g.drawString(font, top, hx + 8, y - 17, 0xFFFFFFFF);
	}

	private void drawSetup(GuiGraphics g) {
		for (int i = 0; i < Settings.SLIDERS.length; i++) {
			int sx = sliderX(i);
			int sy = sliderY(i);
			g.drawString(font, Settings.SLIDER_NAMES[i], sx + 2, sy, 0xFFFFFFFF);
			int bar = CARD_W - 8;
			int filled = Math.round(Settings.SLIDERS[i] * bar);
			g.fill(sx + 2, sy + 14, sx + 2 + bar, sy + 17, 0xFF3A3A3A);
			g.fill(sx + 2, sy + 14, sx + 2 + filled, sy + 17, Settings.color());
			Draw.rounded(g, sx - 1 + filled, sy + 12, 7, 7, 0xFFFFFFFF);
		}
		String[] labels = {
				"Тотем: " + Settings.TOTEM_MODES[Settings.totemMode],
				"Тянка: " + (Settings.girl + 1) + " из 3",
				"Цвет: " + Settings.COLOR_NAMES[Settings.colorIndex]};
		for (int i = 0; i < labels.length; i++) {
			Draw.rounded(g, left() + 8, buttonY(i), W - 16, 19, 0xFF272727);
			g.drawCenteredString(font, labels[i], left() + W / 2, buttonY(i) + 6, Settings.color());
		}
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		// без размытия, чтобы было видно панели
	}

	private void setSlider(double mouseX) {
		float value = (float) ((mouseX - sliderX(slider) - 2) / (CARD_W - 8));
		Settings.SLIDERS[slider] = Math.max(0f, Math.min(1f, value));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		double mx = event.x();
		double my = event.y();
		int x = left();
		int y = top();

		if (event.button() == 0 && Art.clickGirl(mx, my)) return true;
		for (int i = 0; i < TABS.length; i++) {
			if (Draw.inside(mx, my, tabX(i), y + 8, 54, 16)) {
				tab = Module.Tab.values()[i];
				return true;
			}
		}
		if (tab == Module.Tab.SETUP) {
			for (int i = 0; i < Settings.SLIDERS.length; i++) {
				if (Draw.inside(mx, my, sliderX(i), sliderY(i) + 8, CARD_W, 13)) {
					slider = i;
					setSlider(mx);
					return true;
				}
			}
			for (int i = 0; i < 3; i++) {
				if (Draw.inside(mx, my, x + 8, buttonY(i), W - 16, 19)) {
					if (i == 0) Settings.totemMode = (Settings.totemMode + 1) % 3;
					else if (i == 1) Settings.girl = (Settings.girl + 1) % 3;
					else Settings.nextColor();
					Settings.save();
					return true;
				}
			}
		} else {
			List<Module> modules = shown();
			for (int i = 0; i < modules.size(); i++) {
				if (Draw.inside(mx, my, cardX(i), cardY(i), CARD_W, CARD_H)) {
					Module m = modules.get(i);
					if (event.button() == 1 && m == Module.TOTEM) {
						TotemSounds.choose();
					} else if (event.button() == 0) {
						m.enabled = !m.enabled;
						Settings.save();
					}
					return true;
				}
			}
		}
		if (Draw.inside(mx, my, x, y, W, H)) return true;

		for (Module m : Module.values()) {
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
