package com.marti15150.client.mixin;

import com.marti15150.client.Perspective;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Camera.class)
public class CameraMixin {
	@ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
	private float marti15150$yaw(float yaw) {
		return Perspective.active() ? Perspective.yaw : yaw;
	}

	@ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
	private float marti15150$pitch(float pitch) {
		return Perspective.active() ? Perspective.pitch : pitch;
	}
}
