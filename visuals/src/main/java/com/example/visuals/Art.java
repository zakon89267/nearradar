package com.example.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class Art {
	private static Identifier texture(String name) {
		return Identifier.fromNamespaceAndPath("visuals", "textures/gui/" + name + ".png");
	}

	public static void girl(GuiGraphics g, int x, int y, int w) {
		int h = w * 3 / 2;
		g.blit(RenderPipelines.GUI_TEXTURED, texture("girl" + Settings.girl), x, y, 0f, 0f, w, h, 256, 384, 256, 384);
	}

	public static void background(GuiGraphics g, String season, int width, int height) {
		g.blit(RenderPipelines.GUI_TEXTURED, texture(season), 0, 0, 0f, 0f, width, height, 960, 540, 960, 540);
	}
}
