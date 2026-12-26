package com.marti15150.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

public class Marti15150LauncherClient implements ClientModInitializer {
	private static boolean shown;
	private static Screen pending;

	@Override
	public void onInitializeClient() {
		// Original account linking logic – kept intact
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!shown && screen instanceof TitleScreen && !LinkStorage.isLinked()) {
				if (LinkStorage.hasKey() && LinkStorage.link()) {
					return;
				}
				shown = true;
				pending = screen;
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (pending != null) {
				Screen parent = pending;
				pending = null;
				client.gui.setScreen(new LinkScreen(parent));
			}
		});
	}
}
