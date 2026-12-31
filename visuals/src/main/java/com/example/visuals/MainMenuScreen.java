package com.example.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MainMenuScreen extends Screen {
	private static final String[] BUTTONS = {"Одиночная игра", "Сетевая игра", "Настройки", "Выход"};
	private static final int BUTTON_W = 180;
	private static final int BUTTON_H = 24;
	private final float[] hover = new float[BUTTONS.length];

	public MainMenuScreen() {
		super(Component.literal("3AKON Visuals"));
	}

	private int buttonY(int i) {
		return height / 2 - 40 + i * (BUTTON_H + 6);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fillGradient(0, 0, width, height, 0xFF0D0B18, 0xFF231442);
		// медленно летящие звёзды
		long time = System.currentTimeMillis() / 40;
		for (int i = 0; i < 90; i++) {
			int x = (int) ((i * 97L + time * (1 + i % 3) / 4) % Math.max(1, width));
			int y = (int) ((i * 53L) % Math.max(1, height));
			g.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, i % 4 == 0 ? Settings.color() : 0x66FFFFFF);
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		int top = buttonY(0);
		Draw.rounded(g, width / 2 - 104, top - 50, 208, 186, 0xC01E1E1E);
		g.drawCenteredString(font, "3AKON VISUALS", width / 2, top - 34, 0xFFFFFFFF);
		g.fill(width / 2 - 40, top - 20, width / 2 + 40, top - 19, Settings.color());

		int x = width / 2 - BUTTON_W / 2;
		for (int i = 0; i < BUTTONS.length; i++) {
			int y = buttonY(i);
			boolean over = Draw.inside(mouseX, mouseY, x, y, BUTTON_W, BUTTON_H);
			hover[i] += ((over ? 1 : 0) - hover[i]) * 0.2f;
			Draw.rounded(g, x, y, BUTTON_W, BUTTON_H, over ? 0xFF353535 : 0xFF272727);
			int line = Math.round(hover[i] * (BUTTON_W - 12));
			g.fill(width / 2 - line / 2, y + BUTTON_H - 2, width / 2 + line / 2, y + BUTTON_H - 1, Settings.color());
			g.drawCenteredString(font, BUTTONS[i], width / 2, y + 8, 0xFFFFFFFF);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		if (event.button() == 0) {
			for (int i = 0; i < BUTTONS.length; i++) {
				if (Draw.inside(event.x(), event.y(), width / 2 - BUTTON_W / 2, buttonY(i), BUTTON_W, BUTTON_H)) {
					switch (i) {
						case 0 -> minecraft.setScreen(new SelectWorldScreen(this));
						case 1 -> minecraft.setScreen(new JoinMultiplayerScreen(this));
						case 2 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
						default -> minecraft.stop();
					}
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubled);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
