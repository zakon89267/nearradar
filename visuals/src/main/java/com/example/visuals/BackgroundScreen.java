package com.example.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Выбор фона: наводишь на картинку и сразу видишь её на весь экран. */
public class BackgroundScreen extends Screen {
	private final Screen parent;

	public BackgroundScreen(Screen parent) {
		super(Component.literal("Фон"));
		this.parent = parent;
	}

	private int cardW() {
		return Math.min(112, (width - 50) / 4);
	}

	private int cardX(int i) {
		return (width - cardW() * 4 - 24) / 2 + i * (cardW() + 8);
	}

	private int cardY() {
		return height - cardW() * 9 / 16 - 34;
	}

	private int hovered(double mx, double my) {
		for (int i = 0; i < 4; i++) {
			if (Draw.inside(mx, my, cardX(i), cardY(), cardW(), cardW() * 9 / 16 + 16)) return i;
		}
		return -1;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		int over = hovered(mouseX, mouseY);
		Art.background(g, over >= 0 ? over : Settings.season, width, height, mouseX, mouseY);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.drawCenteredString(font, "Выбери фон  (Esc - назад)", width / 2, 10, 0xFFFFFFFF);
		int h = cardW() * 9 / 16;
		for (int i = 0; i < 4; i++) {
			int x = cardX(i);
			int y = cardY();
			boolean selected = Settings.season == i;
			Draw.rounded(g, x - 3, y - 3, cardW() + 6, h + 22,
					selected ? Settings.color() : hovered(mouseX, mouseY) == i ? 0xFFFFFFFF : 0xD0141418);
			Art.image(g, i, x, y, cardW(), h);
			g.drawCenteredString(font, Art.SEASON_NAMES[i], x + cardW() / 2, y + h + 5,
					hovered(mouseX, mouseY) == i && !selected ? 0xFF222222 : 0xFFFFFFFF);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		int i = hovered(event.x(), event.y());
		if (event.button() == 0 && i >= 0) {
			Settings.season = i;
			Settings.save();
			onClose();
			return true;
		}
		return super.mouseClicked(event, doubled);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}
}
