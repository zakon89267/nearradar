package com.example.visuals;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Settings {
	private static final int[] COLORS = {0xFF8B5CF6, 0xFF33AAFF, 0xFF22C55E, 0xFFF43F5E, 0xFFF59E0B};
	public static final String[] COLOR_NAMES = {"Фиолетовый", "Синий", "Зелёный", "Красный", "Оранжевый"};
	public static int colorIndex = 0;
	// ползунки, значения от 0 до 1
	public static final float[] SLIDERS = {0.65f, 0.4f, 0.3f};
	public static final String[] SLIDER_NAMES = {"Фон панелей", "Частицы", "Прицел"};

	public static int background() {
		return (int) (SLIDERS[0] * 255) << 24 | 0x141418;
	}

	public static int color() {
		return COLORS[colorIndex];
	}

	public static void nextColor() {
		colorIndex = (colorIndex + 1) % COLORS.length;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("3akon-visuals.properties");
	}

	public static void load() {
		if (!Files.exists(file())) return;
		Properties p = new Properties();
		try (Reader reader = Files.newBufferedReader(file())) {
			p.load(reader);
			colorIndex = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
			for (int i = 0; i < SLIDERS.length; i++) {
				SLIDERS[i] = Float.parseFloat(p.getProperty("slider" + i, Float.toString(SLIDERS[i])));
			}
			for (Module m : Module.values()) {
				m.enabled = Boolean.parseBoolean(p.getProperty(m.name() + ".enabled", Boolean.toString(m.enabled)));
				m.x = Integer.parseInt(p.getProperty(m.name() + ".x", Integer.toString(m.x)));
				m.y = Integer.parseInt(p.getProperty(m.name() + ".y", Integer.toString(m.y)));
			}
		} catch (IOException | NumberFormatException e) {
			System.err.println("[3akon] не удалось прочитать настройки: " + e);
		}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("color", Integer.toString(colorIndex));
		for (int i = 0; i < SLIDERS.length; i++) {
			p.setProperty("slider" + i, Float.toString(SLIDERS[i]));
		}
		for (Module m : Module.values()) {
			p.setProperty(m.name() + ".enabled", Boolean.toString(m.enabled));
			p.setProperty(m.name() + ".x", Integer.toString(m.x));
			p.setProperty(m.name() + ".y", Integer.toString(m.y));
		}
		try (Writer writer = Files.newBufferedWriter(file())) {
			p.store(writer, "3AKON Visuals");
		} catch (IOException e) {
			System.err.println("[3akon] не удалось сохранить настройки: " + e);
		}
	}
}
