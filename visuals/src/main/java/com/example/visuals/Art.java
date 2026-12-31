package com.example.visuals;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** Фон главного меню и твоя картинка с тянкой (PNG или JPG). */
public final class Art {
	private static final Identifier MENU = Identifier.fromNamespaceAndPath("visuals", "textures/gui/menu.png");
	private static final Identifier GIRL = Identifier.fromNamespaceAndPath("visuals", "custom/girl");
	private static int imageW;
	private static int imageH;
	private static long murUntil;
	private static int gx;
	private static int gy;
	private static int gw;
	private static int gh;
	private static volatile boolean choosing;

	private static Path stored() {
		return FabricLoader.getInstance().getConfigDir().resolve("3akoh-girl.img");
	}

	public static boolean hasGirl() {
		return imageW > 0;
	}

	public static void loadGirl() {
		if (Files.exists(stored())) load(stored());
	}

	private static boolean load(Path file) {
		try {
			BufferedImage source = ImageIO.read(file.toFile());
			if (source == null) return false;
			float scale = Math.min(1f, 1024f / Math.max(source.getWidth(), source.getHeight()));
			int w = Math.max(1, Math.round(source.getWidth() * scale));
			int h = Math.max(1, Math.round(source.getHeight() * scale));
			BufferedImage copy = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
			Graphics2D graphics = copy.createGraphics();
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			graphics.drawImage(source, 0, 0, w, h, null);
			graphics.dispose();
			ByteArrayOutputStream png = new ByteArrayOutputStream();
			ImageIO.write(copy, "png", png);
			NativeImage image = NativeImage.read(new ByteArrayInputStream(png.toByteArray()));
			Minecraft.getInstance().getTextureManager().register(GIRL, new DynamicTexture(() -> "3akoh girl", image));
			imageW = w;
			imageH = h;
			return true;
		} catch (IOException e) {
			System.err.println("[3akoh] картинка не читается: " + e);
			return false;
		}
	}

	/** Окно выбора картинки, игра при этом не зависает. */
	public static void chooseGirl() {
		if (choosing) return;
		choosing = true;
		Thread thread = new Thread(() -> {
			try (MemoryStack stack = MemoryStack.stackPush()) {
				PointerBuffer filters = stack.mallocPointer(3);
				filters.put(stack.UTF8("*.png")).put(stack.UTF8("*.jpg")).put(stack.UTF8("*.jpeg")).flip();
				String path = TinyFileDialogs.tinyfd_openFileDialog("Картинка для меню", "", filters, "PNG или JPG", false);
				if (path != null) {
					Minecraft.getInstance().execute(() -> {
						Path file = Path.of(path);
						if (!load(file)) return;
						try {
							Files.copy(file, stored(), StandardCopyOption.REPLACE_EXISTING);
						} catch (IOException e) {
							System.err.println("[3akoh] не удалось сохранить картинку: " + e);
						}
					});
				}
			} finally {
				choosing = false;
			}
		}, "3akoh-image-dialog");
		thread.setDaemon(true);
		thread.start();
	}

	/** Картинка внизу рамки: дышит, покачивается, подпрыгивает после клика. */
	public static void girl(GuiGraphics g, int x, int y, int maxW, int maxH) {
		if (!hasGirl()) return;
		long now = System.currentTimeMillis();
		boolean happy = now < murUntil;
		float breathe = 1f + (float) Math.sin(now / 650.0) * 0.012f;
		float scale = Math.min(maxW / (float) imageW, maxH / (float) imageH);
		int w = Math.round(imageW * scale);
		int h = Math.round(imageH * scale * breathe);
		int sway = (int) Math.round(Math.sin(now / 1100.0) * 2);
		int hop = happy ? (int) Math.round(Math.abs(Math.sin(now / 90.0)) * 5) : 0;
		gx = x + (maxW - w) / 2 + sway;
		gy = y + maxH - h - hop;
		gw = w;
		gh = h;
		g.blit(RenderPipelines.GUI_TEXTURED, GIRL, gx, gy, 0f, 0f, w, h, imageW, imageH, imageW, imageH);
		if (happy) {
			Draw.rounded(g, gx + w / 2 - 24, gy - 14, 48, 18, 0xF0FFFFFF);
			g.drawString(Minecraft.getInstance().font, "Мур~", gx + w / 2 - 12, gy - 9, 0xFF7C3AED, false);
		}
	}

	public static boolean clickGirl(double mx, double my) {
		if (!hasGirl() || !Draw.inside(mx, my, gx, gy, gw, gh)) return false;
		murUntil = System.currentTimeMillis() + 1400;
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CAT_PURREOW, 1.3f));
		return true;
	}

	public static void forgetGirl() {
		gw = 0;
		gh = 0;
	}

	/** Твоё фото: медленно приближается, идёт снег и плывёт туман. */
	public static void background(GuiGraphics g, int width, int height, int mouseX, int mouseY) {
		double time = System.currentTimeMillis() / 1000.0;
		float zoom = 1.06f + (float) Math.sin(time / 9.0) * 0.035f;
		int w = Math.round(width * zoom);
		int h = Math.round(height * zoom);
		int x = (width - w) / 2 + (int) Math.round(Math.sin(time / 13.0) * width * 0.012)
				- (int) ((mouseX / (float) Math.max(1, width) - 0.5f) * 6);
		int y = (height - h) / 2;
		g.blit(RenderPipelines.GUI_TEXTURED, MENU, x, y, 0f, 0f, w, h, 1280, 720, 1280, 720);

		for (int i = 0; i < 7; i++) {
			int fogW = width / 3 + i * 23;
			int fx = (int) ((i * 211 + time * (6 + i)) % (width + fogW)) - fogW;
			int fy = height * 2 / 5 + i * 11;
			g.fillGradient(fx, fy, fx + fogW, fy + 9, 0x00A0A4A8, 0x14A0A4A8);
			g.fillGradient(fx, fy + 9, fx + fogW, fy + 18, 0x14A0A4A8, 0x00A0A4A8);
		}
		for (int i = 0; i < 160; i++) {
			double speed = 9 + i % 7 * 5;
			int sx = (int) Math.floorMod((long) (i * 97 + Math.sin(time * 0.7 + i) * 10 + time * 4), (long) width);
			int sy = (int) Math.floorMod((long) (i * 53 + time * speed), (long) height);
			int size = i % 9 == 0 ? 2 : 1;
			g.fill(sx, sy, sx + size, sy + size, i % 3 == 0 ? 0xE0FFFFFF : 0x90FFFFFF);
		}
	}
}
