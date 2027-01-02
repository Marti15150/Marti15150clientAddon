package com.marti15150.client;

import net.minecraft.client.Minecraft;

public final class Perspective {
	public static float yaw;
	public static float pitch;

	private Perspective() {
	}

	public static boolean active() {
		return Module.PERSPECTIVE.enabled() && !Minecraft.getInstance().options.getCameraType().isFirstPerson();
	}

	public static void tick(Minecraft client) {
		if (client.player != null && !active()) {
			yaw = client.player.getYRot();
			pitch = client.player.getXRot();
		}
	}

	public static void turn(double x, double y) {
		yaw += (float) x * 0.15F;
		pitch = Math.max(-90, Math.min(90, pitch + (float) y * 0.15F));
	}
}
