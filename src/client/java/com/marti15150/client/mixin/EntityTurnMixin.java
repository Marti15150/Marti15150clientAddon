package com.marti15150.client.mixin;

import com.marti15150.client.Perspective;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityTurnMixin {
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true, require = 0)
	private void marti15150$perspective(double x, double y, CallbackInfo ci) {
		if ((Object) this == Minecraft.getInstance().player && Perspective.active()) {
			Perspective.turn(x, y);
			ci.cancel();
		}
	}
}
