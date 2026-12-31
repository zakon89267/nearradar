package com.example.visuals;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.PointerBuffer;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.libc.LibCStdlib;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** Свой звук при срабатывании тотема: WAV или OGG длиной до 10 секунд. */
public final class TotemSounds {
	private static final double MAX_SECONDS = 10.0;
	public static volatile String status = "Файл не выбран";
	private static byte[] pcm;
	private static AudioFormat format;
	private static volatile boolean choosing;

	private static Path stored(String extension) {
		return FabricLoader.getInstance().getConfigDir().resolve("3akoh-totem." + extension);
	}

	public static void load() {
		for (String extension : new String[] {"wav", "ogg"}) {
			if (Files.exists(stored(extension))) {
				try {
					decode(stored(extension));
					status = "Звук загружен";
					return;
				} catch (Exception e) {
					System.err.println("[3akoh] не удалось загрузить звук: " + e);
				}
			}
		}
	}

	/** Открывает окно выбора файла, не замораживая игру. */
	public static void choose() {
		if (choosing) return;
		choosing = true;
		Thread thread = new Thread(() -> {
			try (MemoryStack stack = MemoryStack.stackPush()) {
				PointerBuffer filters = stack.mallocPointer(2);
				filters.put(stack.UTF8("*.wav")).put(stack.UTF8("*.ogg")).flip();
				String path = TinyFileDialogs.tinyfd_openFileDialog(
						"Звук тотема (до 10 секунд)", "", filters, "WAV или OGG", false);
				if (path != null) Minecraft.getInstance().execute(() -> use(Path.of(path)));
			} finally {
				choosing = false;
			}
		}, "3akoh-file-dialog");
		thread.setDaemon(true);
		thread.start();
	}

	private static void use(Path file) {
		String name = file.getFileName().toString().toLowerCase();
		String extension = name.endsWith(".ogg") ? "ogg" : "wav";
		try {
			decode(file);
			Files.deleteIfExists(stored(extension.equals("ogg") ? "wav" : "ogg"));
			Files.copy(file, stored(extension), StandardCopyOption.REPLACE_EXISTING);
			Module.TOTEM.enabled = true;
			Settings.save();
			status = "Звук загружен";
			play();
		} catch (Exception e) {
			status = e instanceof IllegalArgumentException ? e.getMessage() : "Не удалось открыть файл";
			System.err.println("[3akoh] " + e);
		}
	}

	private static void decode(Path file) throws Exception {
		if (Files.size(file) > 20_000_000) throw new IllegalArgumentException("Файл слишком большой");
		byte[] data = Files.readAllBytes(file);
		if (file.getFileName().toString().toLowerCase().endsWith(".ogg")) {
			decodeOgg(data);
			return;
		}
		try (AudioInputStream in = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
			AudioFormat source = in.getFormat();
			AudioFormat target = new AudioFormat(source.getSampleRate(), 16, source.getChannels(), true, false);
			try (AudioInputStream converted = AudioSystem.getAudioInputStream(target, in)) {
				keep(converted.readAllBytes(), target);
			}
		}
	}

	private static void decodeOgg(byte[] data) throws IOException {
		ByteBuffer input = MemoryUtil.memAlloc(data.length);
		try (MemoryStack stack = MemoryStack.stackPush()) {
			input.put(data).flip();
			IntBuffer channels = stack.mallocInt(1);
			IntBuffer rate = stack.mallocInt(1);
			ShortBuffer samples = STBVorbis.stb_vorbis_decode_memory(input, channels, rate);
			if (samples == null) throw new IOException("не OGG Vorbis");
			try {
				ByteBuffer bytes = ByteBuffer.allocate(samples.remaining() * 2).order(ByteOrder.LITTLE_ENDIAN);
				bytes.asShortBuffer().put(samples.duplicate());
				keep(bytes.array(), new AudioFormat(rate.get(0), 16, channels.get(0), true, false));
			} finally {
				LibCStdlib.free(samples);
			}
		} finally {
			MemoryUtil.memFree(input);
		}
	}

	private static void keep(byte[] bytes, AudioFormat audio) {
		double seconds = bytes.length / (double) (audio.getFrameSize() * audio.getFrameRate());
		if (seconds > MAX_SECONDS) throw new IllegalArgumentException("Звук длиннее 10 секунд");
		pcm = bytes;
		format = audio;
	}

	/** Вызывается, когда у игрока срабатывает тотем. */
	public static void onTotem(Entity entity) {
		Minecraft mc = Minecraft.getInstance();
		if (!Module.TOTEM.enabled || !(entity instanceof Player) || mc.player == null) return;
		boolean me = entity == mc.player;
		if (me && Settings.totemMode == 2 || !me && Settings.totemMode == 0) return;
		play();
	}

	public static void play() {
		if (pcm == null) return;
		try {
			Clip clip = AudioSystem.getClip();
			clip.open(format, pcm, 0, pcm.length);
			if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
				FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
				float db = (float) (20 * Math.log10(Math.max(0.0001, Settings.SLIDERS[3])));
				gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
			}
			clip.addLineListener(event -> {
				if (event.getType() == LineEvent.Type.STOP) clip.close();
			});
			clip.start();
		} catch (Exception e) {
			System.err.println("[3akoh] не удалось воспроизвести звук: " + e);
		}
	}
}
