package com.example.chatwheel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

public final class Phrases {
	public static final String[] LIST = {
			"Привет!", "Пока!", "Спасибо!", "Помоги!", "Иди сюда",
			"Го вместе", "Хорошая игра!", "Подожди", "Да", "Нет"
	};

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("chatwheel.txt");
	}

	public static void load() {
		if (!Files.exists(file())) return;
		try {
			List<String> lines = Files.readAllLines(file(), StandardCharsets.UTF_8);
			for (int i = 0; i < Math.min(lines.size(), LIST.length); i++) {
				LIST[i] = lines.get(i);
			}
		} catch (IOException e) {
			System.err.println("[chatwheel] не удалось прочитать фразы: " + e);
		}
	}

	public static void save() {
		try {
			Files.write(file(), List.of(LIST), StandardCharsets.UTF_8);
		} catch (IOException e) {
			System.err.println("[chatwheel] не удалось сохранить фразы: " + e);
		}
	}
}
