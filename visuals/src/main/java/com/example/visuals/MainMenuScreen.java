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
		super(Component.literal("3AKOH Visuals"));
	}

	private int buttonY(int i) {
		return height / 2 - 40 + i * (BUTTON_H + 6);
	}

	private int girlSpace() {
		return width / 2 - 108;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		Art.background(g, width, height, mouseX, mouseY);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		int top = buttonY(0);
		Draw.rounded(g, width / 2 - 104, top - 50, 208, 186, 0xA8101216);
		g.drawCenteredString(font, "3AKOH VISUALS", width / 2, top - 34, 0xFFFFFFFF);
		g.fill(width / 2 - 40, top - 20, width / 2 + 40, top - 19, Settings.color());

		Art.forgetGirl();
		int space = girlSpace();
		if (space > 40) {
			if (Art.hasGirl()) {
				Art.girl(g, width / 2 + 108, height / 8, space - 4, height - height / 8);
			} else {
				Draw.rounded(g, width - space, height - 30, space - 6, 22, 0xC01E1E1E);
				g.drawCenteredString(font, "+ тянка", width - space / 2 - 3, height - 23, 0xFFFFFFFF);
			}
		}

		String account = "Аккаунт: " + (Module.STREAMER.enabled ? "Игрок" : minecraft.getUser().getName());
		Draw.rounded(g, 6, height - 24, font.width(account) + 16, 18, 0xC01E1E1E);
		g.drawString(font, account, 14, height - 19, 0xFFFFFFFF);

		int x = width / 2 - BUTTON_W / 2;
		for (int i = 0; i < BUTTONS.length; i++) {
			int y = buttonY(i);
			boolean over = Draw.inside(mouseX, mouseY, x, y, BUTTON_W, BUTTON_H);
			hover[i] += ((over ? 1 : 0) - hover[i]) * 0.2f;
			Draw.rounded(g, x, y, BUTTON_W, BUTTON_H, over ? 0xE0353535 : 0xD0222226);
			int line = Math.round(hover[i] * (BUTTON_W - 12));
			g.fill(width / 2 - line / 2, y + BUTTON_H - 2, width / 2 + line / 2, y + BUTTON_H - 1, Settings.color());
			g.drawCenteredString(font, BUTTONS[i], width / 2, y + 8, 0xFFFFFFFF);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		double mx = event.x();
		double my = event.y();
		int space = girlSpace();
		// правая кнопка по тянке - выбрать другую картинку
		if (Art.clickGirl(mx, my)) {
			if (event.button() == 1) Art.chooseGirl();
			return true;
		}
		if (event.button() == 0) {
			if (!Art.hasGirl() && space > 40 && Draw.inside(mx, my, width - space, height - 30, space - 6, 22)) {
				Art.chooseGirl();
				return true;
			}
			for (int i = 0; i < BUTTONS.length; i++) {
				if (Draw.inside(mx, my, width / 2 - BUTTON_W / 2, buttonY(i), BUTTON_W, BUTTON_H)) {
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
