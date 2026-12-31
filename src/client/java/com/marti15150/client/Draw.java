package com.marti15150.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public final class Draw {
	public static final int HUD_FILL = 0x99000000;
	private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.,-_:'!?%()/";
	private static final String NARROW = "I2142.2,2-3:2'2!2(2)2";

	private Draw() {
	}

	private static Identifier texture(String name) {
		return Identifier.fromNamespaceAndPath("marti15150-launcher", "textures/gui/marti/" + name + ".png");
	}

	public static void image(GuiGraphicsExtractor graphics, String name, int x, int y, int w, int h) {
		graphics.blit(GuiPipeline.TEXTURED, texture(name), x, y, 0, 0, w, h, w, h);
	}

	public static void scaled(GuiGraphicsExtractor graphics, String name, float x, float y, int w, int h, float scale) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		image(graphics, name, 0, 0, w, h);
		graphics.pose().popMatrix();
	}

	public static void frame(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int radius,
			int border, int borderColor, int fill) {
		for (int row = 0; row < h; row++) {
			int outer = inset(row, h, radius);
			if (row < border || row >= h - border) {
				graphics.fill(x + outer, y + row, x + w - outer, y + row + 1, borderColor);
				continue;
			}
			int inner = border + inset(row - border, h - border * 2, Math.max(0, radius - border));
			inner = Math.max(inner, outer);
			if (inner > outer) {
				graphics.fill(x + outer, y + row, x + inner, y + row + 1, borderColor);
				graphics.fill(x + w - inner, y + row, x + w - outer, y + row + 1, borderColor);
			}
			graphics.fill(x + inner, y + row, x + w - inner, y + row + 1, fill);
		}
	}

	private static int inset(int row, int h, int radius) {
		double edge = Math.min(row + 0.5, h - row - 0.5);
		if (edge >= radius) {
			return 0;
		}
		double distance = radius - edge;
		return radius - (int) Math.round(Math.sqrt(radius * radius - distance * distance));
	}

	private static int glyphWidth(char c) {
		return switch (c) {
			case 'I', '.', ',', ':', '\'', '!', '(', ')' -> 2;
			case '-' -> 3;
			case '1' -> 4;
			default -> 5;
		};
	}

	private static boolean supported(String text) {
		for (char c : text.toCharArray()) {
			if (c != ' ' && CHARS.indexOf(c) < 0) {
				return false;
			}
		}
		return true;
	}

	public static int width(String value, float scale) {
		String text = value.toUpperCase(Locale.ROOT);
		if (!supported(text)) {
			return Math.round(Minecraft.getInstance().font.width(value) * scale);
		}
		int total = -1;
		for (char c : text.toCharArray()) {
			total += c == ' ' ? 3 : glyphWidth(c) + 1;
		}
		return Math.round(total * scale);
	}

	public static void word(GuiGraphicsExtractor graphics, String value, float x, float y, float scale, boolean dark) {
		String text = value.toUpperCase(Locale.ROOT);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		if (!supported(text)) {
			graphics.text(Minecraft.getInstance().font, value, 0, 0, dark ? 0xFF141414 : 0xFFFFFFFF, false);
		} else {
			Identifier atlas = texture(dark ? "font_dark" : "font");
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

	public static void centered(GuiGraphicsExtractor graphics, String value, float center, float y, float scale) {
		word(graphics, value, center - width(value, scale) / 2.0F, y, scale, false);
	}

	public static void vanilla(GuiGraphicsExtractor graphics, String value, float center, float y, float scale, int color) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(center - Minecraft.getInstance().font.width(value) * scale / 2, y);
		graphics.pose().scale(scale, scale);
		graphics.text(Minecraft.getInstance().font, value, 0, 0, color, false);
		graphics.pose().popMatrix();
	}
}
