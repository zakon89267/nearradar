package com.example.visuals;

import net.minecraft.client.gui.GuiGraphics;

public final class Draw {
	/** Прямоугольник со скруглёнными углами. */
	public static void rounded(GuiGraphics g, int x, int y, int w, int h, int color) {
		g.fill(x + 3, y, x + w - 3, y + 1, color);
		g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
		g.fill(x, y + 3, x + w, y + h - 3, color);
		g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
		g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
	}

	public static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}
}
