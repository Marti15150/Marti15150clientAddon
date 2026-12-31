package com.marti15150.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public abstract class MartiScreen extends Screen {
	private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.,-_:'!?%()/";
	private static final int[] NARROW = {'I', 2, '1', 4, '.', 2, ',', 2, '-', 3, ':', 2, '\'', 2, '!', 2, '(', 2, ')', 2};

	protected float scale;
	protected int designWidth;
	protected int designHeight;

	protected MartiScreen() {
		super(Component.literal("Marti15150 Client"));
	}

	@Override
	protected void init() {
		scale = Math.min(width / 1920.0F, height / 1200.0F);
		designWidth = Math.round(width / scale);
		designHeight = Math.round(height / scale);
	}

	protected void area(int x, int y, int w, int h, Runnable action) {
		addWidget(Button.builder(Component.empty(), b -> action.run())
				.bounds(Math.round(x * scale), Math.round(y * scale), Math.round(w * scale), Math.round(h * scale))
				.build());
	}

	protected boolean hover(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
		float mouseX = graphics.mouseX() / scale;
		float mouseY = graphics.mouseY() / scale;
		return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
	}

	protected void image(GuiGraphicsExtractor graphics, String name, int x, int y, int w, int h) {
		Identifier id = Identifier.fromNamespaceAndPath("marti15150-launcher", "textures/gui/marti/" + name + ".png");
		graphics.blit(GuiPipeline.TEXTURED, id, x, y, 0, 0, w, h, w, h);
	}

	protected void rounded(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int radius, int color) {
		for (int row = 0; row < h; row++) {
			int inset = 0;
			double edge = Math.min(row + 0.5, h - row - 0.5);
			if (edge < radius) {
				double distance = radius - edge;
				inset = radius - (int) Math.round(Math.sqrt(radius * radius - distance * distance));
			}
			graphics.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
		}
	}

	private static int glyphWidth(char c) {
		for (int i = 0; i < NARROW.length; i += 2) {
			if (NARROW[i] == c) {
				return NARROW[i + 1];
			}
		}
		return 5;
	}

	private static boolean supported(String text) {
		for (char c : text.toCharArray()) {
			if (c != ' ' && CHARS.indexOf(c) < 0) {
				return false;
			}
		}
		return true;
	}

	protected int textWidth(String value) {
		String text = value.toUpperCase(java.util.Locale.ROOT);
		if (!supported(text)) {
			return font.width(value) * 4;
		}
		int total = 0;
		for (char c : text.toCharArray()) {
			total += c == ' ' ? 3 : glyphWidth(c) + 1;
		}
		return total * 4;
	}

	protected void word(GuiGraphicsExtractor graphics, String value, int x, int y) {
		String text = value.toUpperCase(java.util.Locale.ROOT);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(4.0F, 4.0F);
		if (!supported(text)) {
			graphics.text(font, value, 0, 0, 0xFFFFFFFF, false);
		} else {
			Identifier atlas = Identifier.fromNamespaceAndPath("marti15150-launcher", "textures/gui/marti/font.png");
			int cursor = 0;
			for (char c : text.toCharArray()) {
				if (c == ' ') {
					cursor += 3;
					continue;
				}
				int w = glyphWidth(c);
				graphics.blit(GuiPipeline.TEXTURED, atlas, cursor, 0, CHARS.indexOf(c) * 6, 0, w, 7, 288, 7);
				cursor += w + 1;
			}
		}
		graphics.pose().popMatrix();
	}

	protected void switchButton(GuiGraphicsExtractor graphics, int x, int y) {
		rounded(graphics, x, y, 70, 72, 20, hover(graphics, x, y, 70, 72) ? 0xCC222222 : 0x99000000);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + 20, y + 18);
		graphics.pose().scale(1.5F, 1.25F);
		word(graphics, "S", 0, 0);
		graphics.pose().popMatrix();
	}

	protected void character(GuiGraphicsExtractor graphics, int left, int top) {
		if (!MenuSkin.ready()) {
			image(graphics, "character", left, top, 473, 802);
			return;
		}
		float p = 28.4F;
		float center = left + 236;
		float head = top + 14;
		int arm = MenuSkin.slim ? 3 : 4;
		boolean old = MenuSkin.legacy;

		leg(graphics, center - 2 * p, head + 19 * p, 0.55F, 4, 20, 4, 36);
		leg(graphics, center + 2 * p, head + 19 * p, -0.55F, old ? 4 : 20, old ? 20 : 52, 4, 52);

		part(graphics, center - 4 * p, head + 8 * p, p, p, 20, 20, 8, 12);
		if (!old) {
			layer(graphics, center - 4 * p, head + 8 * p, p, p, 20, 36, 8, 12);
		}

		part(graphics, center - (4 + arm) * p, head + 8 * p, p, p, 44, 20, arm, 12);
		part(graphics, center + 4 * p, head + 8 * p, p, p, old ? 44 : 36, old ? 20 : 52, arm, 12);
		if (!old) {
			layer(graphics, center - (4 + arm) * p, head + 8 * p, p, p, 44, 36, arm, 12);
			layer(graphics, center + 4 * p, head + 8 * p, p, p, 52, 52, arm, 12);
		}

		part(graphics, center - 4 * p, head, p, p, 8, 8, 8, 8);
		layer(graphics, center - 4 * p, head, p, p, 40, 8, 8, 8);
	}

	private void leg(GuiGraphicsExtractor graphics, float x, float y, float angle, int u, int v, int layerU, int layerV) {
		float p = 28.4F;
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().rotate(angle);
		part(graphics, -2 * p, -p, p, p * 0.85F, u, v, 4, 12);
		if (!MenuSkin.legacy) {
			layer(graphics, -2 * p, -p, p, p * 0.85F, layerU, layerV, 4, 12);
		}
		graphics.pose().popMatrix();
	}

	private void layer(GuiGraphicsExtractor graphics, float x, float y, float px, float py, int u, int v, int w, int h) {
		float wide = px * (w + 1) / w;
		float tall = py * (h + 1) / h;
		part(graphics, x - px / 2, y - py / 2, wide, tall, u, v, w, h);
	}

	private void part(GuiGraphicsExtractor graphics, float x, float y, float px, float py, int u, int v, int w, int h) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(px, py);
		graphics.blit(GuiPipeline.TEXTURED, MenuSkin.ID, 0, 0, u, v, w, h, 64, MenuSkin.legacy ? 32 : 64);
		graphics.pose().popMatrix();
	}
}
