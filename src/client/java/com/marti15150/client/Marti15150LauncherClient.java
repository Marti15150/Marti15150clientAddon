package com.marti15150.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

public class Marti15150LauncherClient implements ClientModInitializer {
	private static boolean shown;
	private static boolean replaceTitle;

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof TitleScreen) {
				replaceTitle = true;
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!replaceTitle) {
				return;
			}
			replaceTitle = false;
			Screen menu = new MartiMenuScreen();
			if (!shown && !LinkStorage.isLinked() && !(LinkStorage.hasKey() && LinkStorage.link())) {
				shown = true;
				client.gui.setScreen(new LinkScreen(menu));
			} else {
				client.gui.setScreen(menu);
			}
		});
	}
}
