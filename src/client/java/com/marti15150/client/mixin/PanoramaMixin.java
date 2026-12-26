package com.marti15150.client.mixin;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MultiPackResourceManager.class)
public class PanoramaMixin {
	@ModifyVariable(method = "getResource", at = @At("HEAD"), argsOnly = true)
	private Identifier marti15150$lockPanorama(Identifier id) {
		if (id.getNamespace().equals("minecraft") && id.getPath().matches("textures/gui/title/background/panorama_[0-5]\\.png")) {
			return Identifier.fromNamespaceAndPath("marti15150-launcher", id.getPath());
		}
		return id;
	}
}
