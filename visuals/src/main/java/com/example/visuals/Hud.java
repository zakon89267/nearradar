package com.example.visuals;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class Hud {
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
	private static final Deque<Long> CLICKS = new ArrayDeque<>();
	private static boolean attackWasDown;
	private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

	public static void draw(GuiGraphics g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		countClicks(mc);

		for (Module m : Module.values()) {
			if (!m.enabled) continue;
			switch (m) {
				case INFO -> {
					PlayerInfo info = mc.getConnection() == null ? null
							: mc.getConnection().getPlayerInfo(mc.player.getUUID());
					String ping = info == null ? "" : "  |  " + info.getLatency() + " мс";
					text(g, m, List.of(mc.getFps() + " FPS" + ping));
				}
				case COORDS -> text(g, m, List.of(
						"XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(),
						"Смотришь: " + direction(mc.player.getDirection().getName())));
				case CLOCK -> {
					long time = Math.floorMod(mc.level.getDayTime(), 24000L);
					long left = time < 13000 ? 13000 - time : 24000 - time;
					String when = time < 13000 ? "До ночи " : "До утра ";
					text(g, m, List.of(when + clock(left)));
				}
				case KEYS -> keys(g, m, mc);
				case ARMOR -> armor(g, m, mc);
				case EFFECTS -> {
					List<String> lines = new ArrayList<>();
					for (MobEffectInstance effect : mc.player.getActiveEffects()) {
						String time = effect.isInfiniteDuration() ? "∞" : clock(effect.getDuration());
						lines.add(effect.getEffect().value().getDisplayName().getString() + " "
								+ (effect.getAmplifier() + 1) + "  " + time);
					}
					if (!lines.isEmpty()) text(g, m, lines);
					else if (mc.screen != null) text(g, m, List.of("Эффекты"));
				}
				case ISLAND -> island(g, mc);
				case COOLDOWNS -> cooldowns(g, m, mc);
				case NEAR -> near(g, m, mc);
				case TARGET_HUD -> targetHud(g, m, mc);
				case KEYBINDS -> text(g, m, List.of(
						"Меню: " + VisualsClient.menuKey.getTranslatedKeyMessage().getString(),
						"Фразы: " + VisualsClient.wheelKey.getTranslatedKeyMessage().getString()));
				default -> { }
			}
		}
	}

	private static String clock(long ticks) {
		long seconds = ticks / 20;
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}

	private static String direction(String name) {
		return switch (name) {
			case "north" -> "север";
			case "south" -> "юг";
			case "west" -> "запад";
			case "east" -> "восток";
			default -> name;
		};
	}

	private static int x(GuiGraphics g, Module m) {
		return Mth.clamp(m.x, 0, Math.max(0, g.guiWidth() - m.width));
	}

	private static int y(GuiGraphics g, Module m) {
		return Mth.clamp(m.y, 0, Math.max(0, g.guiHeight() - m.height));
	}

	private static void text(GuiGraphics g, Module m, List<String> lines) {
		Minecraft mc = Minecraft.getInstance();
		int width = 40;
		for (String line : lines) width = Math.max(width, mc.font.width(line) + 12);
		m.width = width;
		m.height = lines.size() * 11 + 5;
		int x = x(g, m);
		int y = y(g, m);
		g.fill(x, y, x + m.width, y + m.height, Settings.background());
		g.fill(x, y, x + 2, y + m.height, Settings.color());
		for (int i = 0; i < lines.size(); i++) {
			g.drawString(mc.font, lines.get(i), x + 7, y + 4 + i * 11, 0xFFFFFFFF);
		}
	}

	private static void near(GuiGraphics g, Module m, Minecraft mc) {
		if (mc.getConnection() == null || System.currentTimeMillis() < Combat.until) return;
		var players = mc.level.players().stream()
				.filter(p -> p != mc.player && !p.isSpectator() && !p.isInvisible()
						&& mc.getConnection().getPlayerInfo(p.getUUID()) != null
						&& mc.player.distanceTo(p) <= 300)
				.sorted(java.util.Comparator.comparingDouble(p -> mc.player.distanceTo(p)))
				.toList();
		List<String> lines = new ArrayList<>();
		lines.add("Рядом: " + players.size());
		for (var p : players.subList(0, Math.min(players.size(), 12))) {
			float angle = (float) Math.toDegrees(Math.atan2(-(p.getX() - mc.player.getX()), p.getZ() - mc.player.getZ()));
			int turn = Math.floorMod(Math.round(Mth.wrapDegrees(angle - mc.player.getYRot()) / 45f), 8);
			lines.add(ARROWS[turn] + " " + p.getGameProfile().name() + " - " + Math.round(mc.player.distanceTo(p)) + " м");
		}
		text(g, m, lines);
	}

	private static void targetHud(GuiGraphics g, Module m, Minecraft mc) {
		var target = Extras.target;
		boolean fresh = target != null && System.currentTimeMillis() < Extras.targetUntil && target.isAlive();
		if (!fresh) {
			if (mc.screen != null) text(g, m, List.of("TargetHUD"));
			return;
		}
		m.width = 110;
		m.height = 30;
		int x = x(g, m);
		int y = y(g, m);
		g.fill(x, y, x + m.width, y + m.height, Settings.background());
		g.drawString(mc.font, target.getGameProfile().name(), x + 6, y + 5, 0xFFFFFFFF);
		float health = Mth.clamp(target.getHealth() / target.getMaxHealth(), 0f, 1f);
		g.fill(x + 6, y + 18, x + 104, y + 24, 0xFF3A3A3A);
		g.fill(x + 6, y + 18, x + 6 + Math.round(98 * health), y + 24, Settings.color());
	}

	private static void island(GuiGraphics g, Minecraft mc) {
		String text = "3AKOH  |  " + (Module.STREAMER.enabled ? "Игрок" : mc.player.getGameProfile().name()) + "  |  " + mc.getFps() + " FPS";
		int w = mc.font.width(text) + 20;
		int x = (g.guiWidth() - w) / 2;
		g.fill(x + 2, 4, x + w - 2, 20, Settings.background());
		g.fill(x, 6, x + 2, 18, Settings.background());
		g.fill(x + w - 2, 6, x + w, 18, Settings.background());
		g.fill(x + 8, 19, x + w - 8, 20, Settings.color());
		g.drawCenteredString(mc.font, text, g.guiWidth() / 2, 8, 0xFFFFFFFF);
	}

	private static void cooldowns(GuiGraphics g, Module m, Minecraft mc) {
		List<ItemStack> items = new ArrayList<>();
		List<Integer> percents = new ArrayList<>();
		for (int i = 0; i <= 9; i++) {
			ItemStack stack = i == 9 ? mc.player.getOffhandItem() : mc.player.getInventory().getItem(i);
			if (stack.isEmpty()) continue;
			float left = mc.player.getCooldowns().getCooldownPercent(stack, 0f);
			if (left > 0 && items.stream().noneMatch(other -> other.getItem() == stack.getItem())) {
				items.add(stack);
				percents.add((int) Math.ceil(left * 100));
			}
		}
		if (items.isEmpty()) {
			if (mc.screen != null) text(g, m, List.of("Cooldowns"));
			return;
		}
		m.width = 56;
		m.height = items.size() * 18 + 2;
		int x = x(g, m);
		int y = y(g, m);
		g.fill(x, y, x + m.width, y + m.height, Settings.background());
		for (int i = 0; i < items.size(); i++) {
			g.renderItem(items.get(i), x + 2, y + 2 + i * 18);
			g.drawString(mc.font, percents.get(i) + "%", x + 22, y + 6 + i * 18, 0xFFFFFFFF);
		}
	}

	private static void countClicks(Minecraft mc) {
		long now = System.currentTimeMillis();
		boolean down = mc.options.keyAttack.isDown();
		if (down && !attackWasDown) CLICKS.add(now);
		attackWasDown = down;
		while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000) CLICKS.removeFirst();
	}

	private static void key(GuiGraphics g, int x, int y, int w, String label, boolean down) {
		g.fill(x, y, x + w, y + 18, down ? Settings.color() : Settings.background());
		g.drawCenteredString(Minecraft.getInstance().font, label, x + w / 2, y + 5, 0xFFFFFFFF);
	}

	private static void keys(GuiGraphics g, Module m, Minecraft mc) {
		m.width = 58;
		m.height = 78;
		int x = x(g, m);
		int y = y(g, m);
		key(g, x + 20, y, 18, "W", mc.options.keyUp.isDown());
		key(g, x, y + 20, 18, "A", mc.options.keyLeft.isDown());
		key(g, x + 20, y + 20, 18, "S", mc.options.keyDown.isDown());
		key(g, x + 40, y + 20, 18, "D", mc.options.keyRight.isDown());
		key(g, x, y + 40, 58, "SPACE", mc.options.keyJump.isDown());
		key(g, x, y + 60, 58, CLICKS.size() + " CPS", mc.options.keyAttack.isDown());
	}

	private static void armor(GuiGraphics g, Module m, Minecraft mc) {
		List<ItemStack> items = new ArrayList<>();
		for (EquipmentSlot slot : SLOTS) {
			ItemStack stack = mc.player.getItemBySlot(slot);
			if (!stack.isEmpty() && stack.isDamageableItem()) items.add(stack);
		}
		if (items.isEmpty() && mc.screen == null) return;
		m.width = 56;
		m.height = Math.max(1, items.size()) * 18 + 2;
		int x = x(g, m);
		int y = y(g, m);
		g.fill(x, y, x + m.width, y + m.height, Settings.background());
		if (items.isEmpty()) g.drawString(mc.font, "Броня", x + 7, y + 6, 0xFFFFFFFF);
		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			int percent = 100 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
			int color = percent > 50 ? 0xFF4ADE80 : percent > 20 ? 0xFFFACC15 : 0xFFF87171;
			g.renderItem(stack, x + 2, y + 2 + i * 18);
			g.drawString(mc.font, percent + "%", x + 22, y + 6 + i * 18, color);
		}
	}
}
