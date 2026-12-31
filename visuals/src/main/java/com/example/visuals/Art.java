package com.example.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

public final class Art {
	public static final String[] SEASONS = {"winter", "spring", "summer", "autumn"};
	public static final String[] SEASON_NAMES = {"Зима", "Весна", "Лето", "Осень"};
	private static long murUntil;
	private static int gx;
	private static int gy;
	private static int gw;

	private static Identifier texture(String name) {
		return Identifier.fromNamespaceAndPath("visuals", "textures/gui/" + name + ".png");
	}

	/** Анимированная девушка: 8 кадров в одной картинке. */
	public static void girl(GuiGraphics g, int x, int y, int w) {
		int h = w * 3 / 2;
		gx = x;
		gy = y;
		gw = w;
		long now = System.currentTimeMillis();
		boolean happy = now < murUntil;
		int frame = (int) (now / (happy ? 70 : 170) % 8);
		int hop = happy ? (int) Math.round(Math.abs(Math.sin(now / 90.0)) * 4) : 0;
		g.blit(RenderPipelines.GUI_TEXTURED, texture("girl" + Settings.girl), x, y - hop, frame * 192f, 0f,
				w, h, 192, 288, 1536, 288);
		if (happy) {
			Draw.rounded(g, x + w / 2 - 24, y - 12, 48, 18, 0xF0FFFFFF);
			g.drawString(Minecraft.getInstance().font, "Мур~", x + w / 2 - 12, y - 7, 0xFF7C3AED, false);
		}
	}

	/** Клик по девушке: она говорит «мур». */
	public static boolean clickGirl(double mx, double my) {
		if (!Draw.inside(mx, my, gx + gw / 5, gy, gw * 3 / 5, gw * 3 / 2)) return false;
		murUntil = System.currentTimeMillis() + 1400;
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CAT_PURREOW, 1.3f));
		return true;
	}

	public static void forgetGirl() {
		gw = 0;
	}

	public static void image(GuiGraphics g, int season, int x, int y, int w, int h) {
		g.blit(RenderPipelines.GUI_TEXTURED, texture(SEASONS[season]), x, y, 0f, 0f, w, h, 960, 540, 960, 540);
	}

	/** Фон с лёгким объёмом (следит за мышкой) и погодой по сезону. */
	public static void background(GuiGraphics g, int season, int width, int height, int mouseX, int mouseY) {
		int dx = (int) ((mouseX / (float) Math.max(1, width) - 0.5f) * 16);
		int dy = (int) ((mouseY / (float) Math.max(1, height) - 0.5f) * 10);
		image(g, season, -12 - dx, -8 - dy, width + 24, height + 16);

		double time = System.currentTimeMillis() / 1000.0;
		for (int i = 0; i < 80; i++) {
			double speed = season == 2 ? 3 : 12 + i % 5 * 5;
			double drift = Math.sin(time * (0.5 + i % 3 * 0.2) + i) * (season == 2 ? 14 : 9);
			int x = (int) Math.floorMod((long) (i * 97 + drift + (season == 3 ? time * 14 : 0)), (long) width);
			int y = (int) Math.floorMod((long) (i * 53 + (season == 2 ? -time : time) * speed), (long) height);
			int size = 1 + i % 2;
			int color = switch (season) {
				case 0 -> 0xEEFFFFFF;
				case 1 -> i % 3 == 0 ? 0xEEFFD1E0 : 0xEEF49AC0;
				case 2 -> Math.sin(time * 2 + i) > 0 ? 0xFFFFF08A : 0x66FFF08A;
				default -> i % 3 == 0 ? 0xEEF2B134 : 0xEEE26A28;
			};
			g.fill(x, y, x + size + (season == 1 || season == 3 ? 1 : 0), y + size, color);
		}
	}
}
