package com.example.visuals;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Частицы и авто-спринт, только на стороне клиента. */
public final class Effects {
	private static boolean wasOnGround = true;
	private static double lastX;
	private static double lastZ;

	public static void tick(Minecraft mc) {
		if (mc.player == null || mc.level == null || mc.isPaused()) return;
		double x = mc.player.getX();
		double y = mc.player.getY();
		double z = mc.player.getZ();
		DustParticleOptions dust = new DustParticleOptions(Settings.color() & 0xFFFFFF, 1f);

		if (Module.SPRINT.enabled && mc.options.keyUp.isDown() && !mc.player.isSprinting()
				&& !mc.player.isUsingItem() && !mc.player.isShiftKeyDown() && !mc.player.horizontalCollision
				&& mc.player.getFoodData().getFoodLevel() > 6) {
			mc.player.setSprinting(true);
		}

		boolean onGround = mc.player.onGround();
		if (Module.JUMP_CIRCLE.enabled && wasOnGround && !onGround && mc.player.getDeltaMovement().y > 0) {
			for (int i = 0; i < 36; i++) {
				double angle = Math.toRadians(i * 10);
				mc.level.addParticle(dust, x + Math.cos(angle) * 0.9, y + 0.05, z + Math.sin(angle) * 0.9, 0, 0, 0);
			}
		}
		wasOnGround = onGround;

		if (Module.TRAILS.enabled && (Math.abs(x - lastX) > 0.05 || Math.abs(z - lastZ) > 0.05)) {
			mc.level.addParticle(dust, x, y + 0.15, z, 0, 0, 0);
		}
		lastX = x;
		lastZ = z;

		if (Module.PARTICLES.enabled) {
			ThreadLocalRandom random = ThreadLocalRandom.current();
			int amount = (int) (Settings.SLIDERS[1] * 6);
			for (int i = 0; i < amount; i++) {
				mc.level.addParticle(ParticleTypes.END_ROD, x + random.nextDouble(-10, 10),
						y + random.nextDouble(0, 6), z + random.nextDouble(-10, 10), 0, -0.01, 0);
			}
		}
	}
}
