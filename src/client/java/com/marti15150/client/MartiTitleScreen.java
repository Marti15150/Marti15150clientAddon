package com.marti15150.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public class MartiTitleScreen extends MartiScreen {
	private static final String[] NAMES = {"singleplayer", "multiplayer", "realms", "options_big", "quit"};
	private static final int[] WIDTHS = {440, 410, 238, 254, 134};

	private final Screen vanilla;

	public MartiTitleScreen(Screen vanilla) {
		this.vanilla = vanilla;
	}

	@Override
	protected void init() {
		super.init();
		Runnable[] actions = {
				() -> minecraft.gui.setScreen(new SelectWorldScreen(this)),
				() -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)),
				() -> Menus.press(Menus.find(vanilla, "menu.online")),
				() -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options)),
				() -> minecraft.stop()
		};
		for (int i = 0; i < NAMES.length; i++) {
			area(29, itemY(i) - 9, WIDTHS[i], 64, actions[i]);
		}
		area(designWidth - 84, designHeight - 80, 70, 72, () -> {
			Menus.toggle();
			minecraft.gui.setScreen(Marti15150LauncherClient.titleMenu(vanilla));
		});
	}

	private int itemY(int index) {
		return designHeight - 325 + index * 64;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		float cover = Math.max(width / 1920.0F, height / 1198.0F);
		graphics.pose().pushMatrix();
		graphics.pose().translate((width - 1920 * cover) / 2, (height - 1198 * cover) / 2);
		graphics.pose().scale(cover, cover);
		image(graphics, "background", 0, 0, 1920, 1198);
		graphics.pose().popMatrix();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale, scale);
		image(graphics, "title", (designWidth - 1602) / 2, 59, 1602, 135);
		character(graphics, (designWidth - 473) / 2, designHeight * 260 / 1200,
				(System.currentTimeMillis() % 14000) / 14000.0F * (float) (Math.PI * 2));
		for (int i = 0; i < NAMES.length; i++) {
			int x = hover(graphics, 29, itemY(i) - 9, WIDTHS[i], 64) ? 47 : 29;
			image(graphics, NAMES[i], x, itemY(i), WIDTHS[i], 46);
		}
		switchButton(graphics, designWidth - 84, designHeight - 80);
		graphics.pose().popMatrix();
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
