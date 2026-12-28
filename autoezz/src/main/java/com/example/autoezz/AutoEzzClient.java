package com.example.autoezz;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

public class AutoEzzClient implements ClientModInitializer {
	private static final long HIT_WINDOW = 5000;
	private static final long REPEAT_DELAY = 5000;

	private String template = "-ezz {nick} 200";
	private final Map<UUID, Hit> hits = new HashMap<>();
	private final Map<String, Long> sent = new HashMap<>();

	private record Hit(Player target, long time) {
	}

	@Override
	public void onInitializeClient() {
		loadTemplate();

		// запоминаем игроков, которых ты ударил
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof Player target) {
				hits.put(target.getUUID(), new Hit(target, System.currentTimeMillis()));
			}
			return InteractionResult.PASS;
		});

		// способ 1: игрок умер вскоре после твоего удара
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || !client.player.isAlive() && hits.isEmpty()) return;
			long now = System.currentTimeMillis();
			hits.values().removeIf(hit -> {
				if (now - hit.time() > HIT_WINDOW) return true;
				if (!hit.target().isDeadOrDying()) return false;
				send(hit.target().getGameProfile().name());
				return true;
			});
		});

		// способ 2: сообщение о смерти в чате (например, убийство из лука)
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!overlay) readDeathMessage(message);
		});
	}

	private void readDeathMessage(Component message) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.getConnection() == null) return;
		if (!(message.getContents() instanceof TranslatableContents text)) return;
		Object[] args = text.getArgs();
		if (!text.getKey().startsWith("death.") || args.length < 2) return;

		String myName = client.player.getGameProfile().name();
		if (!containsName(asString(args[1]), myName)) return;

		String victim = asString(args[0]);
		for (PlayerInfo info : client.getConnection().getOnlinePlayers()) {
			String name = info.getProfile().name();
			if (!name.equals(myName) && containsName(victim, name)) {
				hits.values().removeIf(hit -> hit.target().getGameProfile().name().equals(name));
				send(name);
				return;
			}
		}
	}

	private static String asString(Object arg) {
		return arg instanceof Component component ? component.getString() : String.valueOf(arg);
	}

	private static boolean containsName(String text, String name) {
		return Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(name) + "(?![A-Za-z0-9_])").matcher(text).find();
	}

	private void send(String nick) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		long now = System.currentTimeMillis();
		Long last = sent.get(nick);
		if (last != null && now - last < REPEAT_DELAY) return;
		sent.put(nick, now);
		client.player.connection.sendChat(template.replace("{nick}", nick));
	}

	private void loadTemplate() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("autoezz.txt");
		try {
			if (Files.exists(file)) {
				String line = Files.readString(file, StandardCharsets.UTF_8).strip();
				if (!line.isEmpty()) template = line;
			} else {
				Files.writeString(file, template, StandardCharsets.UTF_8);
			}
		} catch (IOException e) {
			System.err.println("[autoezz] не удалось прочитать настройки: " + e);
		}
	}
}
