package com.marti15150.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

public class Marti15150LauncherClient implements ClientModInitializer {
	private static boolean shown;
	private static Screen pending;
	private static Screen vanillaShown;

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof TitleScreen) {
				replaceLater(screen);
			} else if (screen instanceof PauseScreen && Menus.find(screen, "menu.returnToGame") != null) {
				if (Menus.isOld() || screen == vanillaShown) {
					Menus.addSwitch(screen, 4, height - 24, () -> {
						if (Menus.isOld()) {
							Menus.toggle();
						}
						vanillaShown = null;
						client.gui.setScreen(new MartiPauseScreen(screen));
					});
				} else {
					replaceLater(screen);
				}
			} else if (screen instanceof MartiMenuScreen menu) {
				Menus.addSwitch(screen, width - 24, height - 24, () -> {
					Menus.toggle();
					client.gui.setScreen(titleMenu(menu.vanilla()));
				});
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Screen screen = pending;
			if (screen == null) {
				return;
			}
			pending = null;
			if (screen instanceof PauseScreen) {
				client.gui.setScreen(new MartiPauseScreen(screen));
				return;
			}
			Screen menu = titleMenu(screen);
			if (!shown && !LinkStorage.isLinked() && !(LinkStorage.hasKey() && LinkStorage.link())) {
				shown = true;
				client.gui.setScreen(new LinkScreen(menu));
			} else {
				client.gui.setScreen(menu);
			}
		});
	}

	private static void replaceLater(Screen screen) {
		pending = screen;
		ScreenEvents.remove(screen).register(removed -> {
			if (pending == removed) {
				pending = null;
			}
		});
	}

	static Screen titleMenu(Screen vanilla) {
		return Menus.isOld() ? new MartiMenuScreen(vanilla) : new MartiTitleScreen(vanilla);
	}

	static void showVanilla(Screen vanilla) {
		vanillaShown = vanilla;
		Minecraft.getInstance().gui.setScreen(vanilla);
	}
}
