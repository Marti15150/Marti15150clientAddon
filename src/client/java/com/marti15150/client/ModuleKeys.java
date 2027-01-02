package com.marti15150.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class ModuleKeys {
	public static KeyMapping OPEN;

	private ModuleKeys() {
	}

	public static void register() {
		OPEN = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.marti15150.modules", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("marti15150-launcher", "modules"),
				graphics -> ModuleHud.draw(graphics));
		HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, original -> graphics -> {
			if (!Module.SCOREBOARD.enabled()) {
				original.extractRenderState(graphics);
			}
		});
		HudElementRegistry.replaceElement(VanillaHudElements.CHAT, original -> graphics -> {
			if (!Module.CHAT.enabled()) {
				original.extractRenderState(graphics);
			}
		});

		ChatHeads.register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN.consumeClick()) {
				if (client.player != null) {
					client.gui.setScreen(new ModulesScreen());
				}
			}
			fullbright(client);
			Perspective.tick(client);
		});
	}

	private static void fullbright(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null) {
			return;
		}
		MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
		if (Module.FULLBRIGHT.enabled()) {
			if (current == null) {
				player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
			}
		} else if (current != null && current.isInfiniteDuration() && !current.isVisible()) {
			player.removeEffect(MobEffects.NIGHT_VISION);
		}
	}
}
