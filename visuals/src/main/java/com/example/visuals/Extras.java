package com.example.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** HitSound, HitColor, ChinaHat, AutoRespawn и цель для TargetHUD. */
public final class Extras {
	public static Player target;
	public static long targetUntil;
	private static int deadTicks;

	// цветные точки по двенадцати рёбрам блока
	private static void outline(Minecraft mc, BlockHitResult hit) {
		DustParticleOptions dust = new DustParticleOptions(Settings.color() & 0xFFFFFF, 0.35f);
		var pos = hit.getBlockPos();
		for (int step = 0; step <= 4; step++) {
			double t = step / 4.0;
			for (int a = 0; a <= 1; a++) {
				for (int b = 0; b <= 1; b++) {
					mc.level.addParticle(dust, pos.getX() + t, pos.getY() + a, pos.getZ() + b, 0, 0, 0);
					mc.level.addParticle(dust, pos.getX() + a, pos.getY() + t, pos.getZ() + b, 0, 0, 0);
					mc.level.addParticle(dust, pos.getX() + a, pos.getY() + b, pos.getZ() + t, 0, 0, 0);
				}
			}
		}
	}

	public static void init() {
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			var contents = stack.get(DataComponents.CONTAINER);
			if (!Module.SHULKER.enabled || contents == null) return;
			for (ItemStack item : contents.nonEmptyItems()) {
				lines.add(Component.literal("• ").append(item.getHoverName()).append(" x" + item.getCount()));
			}
		});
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
			if (Module.BLOCK_OVERLAY.enabled && mc.level.getGameTime() % 5 == 0
					&& mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
				outline(mc, hit);
			}
			if (Module.AUTO_RESPAWN.enabled && mc.screen instanceof DeathScreen) {
				if (++deadTicks == 20) mc.player.respawn();
			} else {
				deadTicks = 0;
			}
		});
	}
}
