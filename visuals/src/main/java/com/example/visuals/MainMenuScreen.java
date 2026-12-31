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

	private static final String[] SEASONS = {"winter", "spring", "summer", "autumn"};
	private static final String[] SEASON_NAMES = {"Зима", "Весна", "Лето", "Осень"};

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		Art.background(g, SEASONS[Settings.season], width, height);
		// атмосфера: снег, лепестки, светлячки или листья
		double time = System.currentTimeMillis() / 1000.0;
		int season = Settings.season;
		for (int i = 0; i < 80; i++) {
			double speed = season == 2 ? 3 : 12 + i % 5 * 5;
			double drift = Math.sin(time * (0.5 + i % 3 * 0.2) + i) * (season == 2 ? 14 : 9);
			int x = (int) Math.floorMod((long) (i * 97 + drift + (season == 3 ? time * 14 : 0)), (long) width);
			int y = (int) Math.floorMod((long) (i * 53 + (season == 2 ? -time : time) * speed), (long) height);
			int size = 1 + i % 2;
			int color = switch (season) {
				case 0 -> 0xDDFFFFFF;
				case 1 -> i % 3 == 0 ? 0xEEFFD1E0 : 0xEEF49AC0;
				case 2 -> Math.sin(time * 2 + i) > 0 ? 0xFFFFF08A : 0x66FFF08A;
				default -> i % 3 == 0 ? 0xEEF2B134 : 0xEEE26A28;
			};
			g.fill(x, y, x + size + (season == 3 || season == 1 ? 1 : 0), y + size, color);
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		int top = buttonY(0);
		Draw.rounded(g, width / 2 - 104, top - 50, 208, 186, 0xB0141418);
		g.drawCenteredString(font, "3AKOH VISUALS", width / 2, top - 34, 0xFFFFFFFF);
		g.fill(width / 2 - 40, top - 20, width / 2 + 40, top - 19, Settings.color());

		// девушка справа от кнопок
		int space = width / 2 - 108;
		int girlW = Math.min(space, (int) (height * 0.85f * 2 / 3));
		if (girlW > 40) {
			int bob = (int) Math.round(Math.sin(System.currentTimeMillis() / 700.0) * 2);
			Art.girl(g, width - girlW - (space - girlW) / 2, height - girlW * 3 / 2 + 3 + bob, girlW);
		}

		String season = "Фон: " + SEASON_NAMES[Settings.season];
		int seasonW = font.width(season) + 16;
		Draw.rounded(g, width - seasonW - 6, 6, seasonW, 18, 0xC01E1E1E);
		g.drawString(font, season, width - seasonW + 2, 11, 0xFFFFFFFF);

		String account = "Аккаунт: " + minecraft.getUser().getName();
		Draw.rounded(g, 6, height - 24, font.width(account) + 16, 18, 0xC01E1E1E);
		g.drawString(font, account, 14, height - 19, 0xFFFFFFFF);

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
			int seasonW = font.width("Фон: " + SEASON_NAMES[Settings.season]) + 16;
			if (Draw.inside(event.x(), event.y(), width - seasonW - 6, 6, seasonW, 18)) {
				Settings.season = (Settings.season + 1) % 4;
				Settings.save();
				return true;
			}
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
