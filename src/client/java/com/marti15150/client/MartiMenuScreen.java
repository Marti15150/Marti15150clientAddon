package com.marti15150.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class MartiMenuScreen extends Screen {
	private static final Identifier LOGO = Identifier.fromNamespaceAndPath("marti15150-launcher", "textures/gui/title/marti_logo.png");
	private static final int LOGO_WIDTH = 50;
	private static final int LOGO_HEIGHT = 50;

	private final List<Button> buttons = new ArrayList<>();

	private final Screen vanilla;

	public MartiMenuScreen(Screen vanilla) {
		super(Component.literal("Marti15150 Client"));
		this.vanilla = vanilla;
	}

	Screen vanilla() {
		return vanilla;
	}

	@Override
	protected void init() {
		buttons.clear();
		int left = width / 2 - 100;
		int top = height / 2 + 8;
		add("Singleplayer", left, top, 200, b -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
		add("Multiplayer", left, top + 24, 200, b -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
		add("Options", left, top + 48, 98, b -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options)));
		add("Quit", left + 102, top + 48, 98, b -> minecraft.stop());
	}

	private void add(String text, int x, int y, int w, Button.OnPress action) {
		buttons.add(addWidget(Button.builder(Component.literal(text), action).bounds(x, y, w, 20).build()));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		extractPanorama(graphics);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.blit(GuiPipeline.TEXTURED, LOGO, width / 2 - LOGO_WIDTH / 2, height / 2 - LOGO_HEIGHT - 4,
				0, 0, LOGO_WIDTH, LOGO_HEIGHT, LOGO_WIDTH, LOGO_HEIGHT);
		for (Button button : buttons) {
			drawPill(graphics, button);
		}
	}

	private void drawPill(GuiGraphicsExtractor graphics, Button button) {
		int x = button.getX();
		int y = button.getY();
		int w = button.getWidth();
		int h = button.getHeight();
		boolean hover = graphics.mouseX() >= x && graphics.mouseX() < x + w
				&& graphics.mouseY() >= y && graphics.mouseY() < y + h;
		int color = hover ? 0xFF333333 : 0xFF000000;
		int radius = h / 2;

		for (int row = 0; row < h; row++) {
			double distance = row + 0.5 - radius;
			int inset = radius - (int) Math.round(Math.sqrt(radius * radius - distance * distance));
			graphics.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
		}

		String text = button.getMessage().getString();
		graphics.text(font, text, x + (w - font.width(text)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, false);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
