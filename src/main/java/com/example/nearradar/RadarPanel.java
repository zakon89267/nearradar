package com.example.nearradar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

public final class RadarPanel {
	private static final double RADIUS = 300.0;
	private static final int MAX_LINES = 15;
	private static final int LINE = 11;
	private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

	public static int width = 100;
	public static int height = 20;

	public static void draw(GuiGraphics graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.getConnection() == null) return;

		List<AbstractClientPlayer> near = new ArrayList<>();
		for (AbstractClientPlayer other : mc.level.players()) {
			if (other == mc.player || other.isSpectator()) continue;
			// пропускаем NPC, которых нет в списке игроков
			if (mc.getConnection().getPlayerInfo(other.getUUID()) == null) continue;
			if (mc.player.distanceTo(other) <= RADIUS) near.add(other);
		}
		near.sort(Comparator.comparingDouble(p -> mc.player.distanceTo(p)));

		List<String> lines = new ArrayList<>();
		lines.add("Рядом: " + near.size());
		for (AbstractClientPlayer other : near.subList(0, Math.min(near.size(), MAX_LINES))) {
			double dx = other.getX() - mc.player.getX();
			double dz = other.getZ() - mc.player.getZ();
			float angle = (float) Math.toDegrees(Math.atan2(-dx, dz));
			float relative = Mth.wrapDegrees(angle - mc.player.getYRot());
			String arrow = ARROWS[Math.floorMod(Math.round(relative / 45f), 8)];
			lines.add(arrow + " " + other.getGameProfile().name() + " - "
					+ Math.round(mc.player.distanceTo(other)) + " м"
					+ (other.isInvisible() ? " [инвиз]" : ""));
		}
		if (near.size() > MAX_LINES) lines.add("... ещё " + (near.size() - MAX_LINES));

		width = 80;
		for (String line : lines) width = Math.max(width, mc.font.width(line) + 8);
		height = lines.size() * LINE + 6;

		int x = x(graphics.guiWidth());
		int y = y(graphics.guiHeight());
		graphics.fill(x, y, x + width, y + height, 0x90000000);
		for (int i = 0; i < lines.size(); i++) {
			int color = i == 0 ? 0xFFFFD54F : 0xFFFFFFFF;
			graphics.drawString(mc.font, lines.get(i), x + 4, y + 4 + i * LINE, color);
		}
	}

	/** Позиция с учётом того, чтобы панель не уходила за край экрана. */
	public static int x(int screenWidth) {
		return Mth.clamp(RadarConfig.x, 0, Math.max(0, screenWidth - width));
	}

	public static int y(int screenHeight) {
		return Mth.clamp(RadarConfig.y, 0, Math.max(0, screenHeight - height));
	}
}
