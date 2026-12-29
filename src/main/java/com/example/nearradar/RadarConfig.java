package com.example.nearradar;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class RadarConfig {
	public static int x = 5;
	public static int y = 5;
	public static boolean enabled = true;
	public static int combatSeconds = 30;

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nearradar.properties");
	}

	public static void load() {
		if (!Files.exists(file())) return;
		Properties p = new Properties();
		try (Reader reader = Files.newBufferedReader(file())) {
			p.load(reader);
			x = Integer.parseInt(p.getProperty("x", "5"));
			y = Integer.parseInt(p.getProperty("y", "5"));
			enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
			combatSeconds = Integer.parseInt(p.getProperty("combatSeconds", "30"));
		} catch (IOException | NumberFormatException e) {
			System.err.println("[nearradar] не удалось прочитать настройки: " + e);
		}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("x", Integer.toString(x));
		p.setProperty("y", Integer.toString(y));
		p.setProperty("enabled", Boolean.toString(enabled));
		p.setProperty("combatSeconds", Integer.toString(combatSeconds));
		try (Writer writer = Files.newBufferedWriter(file())) {
			p.store(writer, "Near Radar");
		} catch (IOException e) {
			System.err.println("[nearradar] не удалось сохранить настройки: " + e);
		}
	}
}
