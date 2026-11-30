package com.kbmenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

/**
 * Knockback Displacement:
 * Tick N:   Kamera dreht auf Tastendruck nach rechts/links/hinten (Server bekommt diese Blickrichtung).
 * Tick N+d: Schlag auf das gemerkte Ziel, danach sofort zurueck auf die alte Blickrichtung.
 */
public final class KnockbackMacro {
	private static boolean wasDown = false;
	private static boolean active = false;
	private static Entity target;
	private static int ticksLeft;
	private static float origYaw;
	private static float origPitch;

	private KnockbackMacro() {}

	public static void tick(MinecraftClient client) {
		ClientPlayerEntity player = client.player;
		if (player == null || client.world == null || client.interactionManager == null) {
			reset();
			wasDown = false;
			return;
		}

		KbConfig cfg = KbConfig.get();
		boolean down = isBoundKeyDown(cfg);
		boolean pressed = down && !wasDown;
		wasDown = down;

		if (active) {
			ticksLeft--;
			if (ticksLeft <= 0) {
				if (target != null && target.isAlive() && player.distanceTo(target) <= 6.0f) {
					client.interactionManager.attackEntity(player, target);
					player.swingHand(Hand.MAIN_HAND);
				}
				player.setYaw(origYaw);
				player.setPitch(origPitch);
				reset();
			}
			return;
		}

		if (!pressed || !cfg.enabled || client.currentScreen != null) return;

		HitResult hit = client.crosshairTarget;
		if (!(hit instanceof EntityHitResult entityHit)) return;
		Entity entity = entityHit.getEntity();
		if (!(entity instanceof LivingEntity)) return;

		target = entity;
		origYaw = player.getYaw();
		origPitch = player.getPitch();
		player.setYaw(origYaw + cfg.direction.degrees);
		ticksLeft = Math.max(1, cfg.delayTicks);
		active = true;
	}

	private static void reset() {
		active = false;
		target = null;
		ticksLeft = 0;
	}

	private static boolean isBoundKeyDown(KbConfig cfg) {
		if (cfg.keyCode < 0) return false;
		long handle = GLFW.glfwGetCurrentContext();
		if (handle == 0L) return false;
		if (cfg.mouse) {
			return GLFW.glfwGetMouseButton(handle, cfg.keyCode) == GLFW.GLFW_PRESS;
		}
		return GLFW.glfwGetKey(handle, cfg.keyCode) == GLFW.GLFW_PRESS;
	}
}
