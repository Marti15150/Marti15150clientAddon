package com.marti15150.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Environment(EnvType.CLIENT)
public final class Menus {
	private static final Path FILE = FabricLoader.getInstance().getGameDir().resolve("marti15150-client/menu.txt");
	private static Boolean old;

	private Menus() {
	}

	public static boolean isOld() {
		if (old == null) {
			try {
				old = Files.readString(FILE).trim().equals("old");
			} catch (IOException e) {
				old = false;
			}
		}
		return old;
	}

	public static void toggle() {
		old = !isOld();
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, old ? "old" : "new");
		} catch (IOException ignored) {
		}
	}

	public static AbstractButton find(Screen screen, String... keys) {
		for (GuiEventListener child : screen.children()) {
			if (child instanceof AbstractButton button
					&& button.getMessage().getContents() instanceof TranslatableContents text) {
				for (String key : keys) {
					if (text.getKey().equals(key)) {
						return button;
					}
				}
			}
		}
		return null;
	}

	public static void press(AbstractButton button) {
		if (button != null) {
			button.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0, false));
		}
	}

	public static void addSwitch(Screen screen, int x, int y, Runnable action) {
		Button button = Button.builder(Component.literal("S"), b -> action.run()).bounds(x, y, 20, 20).build();
		Screens.getWidgets(screen).add(button);
		ScreenEvents.afterExtract(screen).register((current, graphics) -> {
			boolean hover = graphics.mouseX() >= x && graphics.mouseX() < x + 20
					&& graphics.mouseY() >= y && graphics.mouseY() < y + 20;
			graphics.fill(x, y, x + 20, y + 20, hover ? 0xFF444444 : 0xFF222222);
			graphics.text(Minecraft.getInstance().font, "S", x + 7, y + 6, 0xFFFFFFFF, false);
		});
	}
}
