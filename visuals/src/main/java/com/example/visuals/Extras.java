package com.example.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** HitSound, HitColor, ChinaHat, AutoRespawn и цель для TargetHUD. */
public final class Extras {
	public static Player target;
	public static long targetUntil;
	private static int deadTicks;

	public static void init() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			Minecraft mc = Minecraft.getInstance();
			if (level.isClientSide() && player == mc.player && entity instanceof LivingEntity) {
				if (Module.HIT_SOUND.enabled) {
					mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.7f));
				}
				if (Module.HIT_COLOR.enabled) {
					DustParticleOptions dust = new DustParticleOptions(Settings.color() & 0xFFFFFF, 1.2f);
					for (int i = 0; i < 14; i++) {
						mc.level.addParticle(dust, entity.getX() + (Math.random() - 0.5) * 0.8,
								entity.getY() + Math.random() * 1.8, entity.getZ() + (Math.random() - 0.5) * 0.8, 0, 0, 0);
					}
				}
			}
			return InteractionResult.PASS;
		});

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (mc.player == null || mc.level == null) return;
			if (mc.crosshairPickEntity instanceof Player seen && !seen.isInvisible()) {
				target = seen;
				targetUntil = System.currentTimeMillis() + 2000;
			}
			// шляпу видно только от третьего лица
			if (Module.CHINA_HAT.enabled && !mc.options.getCameraType().isFirstPerson()) {
				DustParticleOptions dust = new DustParticleOptions(Settings.color() & 0xFFFFFF, 0.5f);
				for (int ring = 0; ring < 4; ring++) {
					double radius = 0.65 - ring * 0.18;
					for (int i = 0; i < 16 - ring * 3; i++) {
						double angle = Math.PI * 2 * i / (16 - ring * 3);
						mc.level.addParticle(dust, mc.player.getX() + Math.cos(angle) * radius,
								mc.player.getY() + mc.player.getBbHeight() + 0.1 + ring * 0.09,
								mc.player.getZ() + Math.sin(angle) * radius, 0, 0, 0);
					}
				}
			}
			if (Module.AUTO_RESPAWN.enabled && mc.screen instanceof DeathScreen) {
				if (++deadTicks == 20) mc.player.respawn();
			} else {
				deadTicks = 0;
			}
		});
	}
}
