package com.marti15150.client.mixin;

import com.marti15150.client.LocalSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
	private void marti15150$localSkin(CallbackInfoReturnable<PlayerSkin> cir) {
		if ((Object) this == Minecraft.getInstance().player) {
			cir.setReturnValue(LocalSkin.apply(cir.getReturnValue()));
		}
	}
}
