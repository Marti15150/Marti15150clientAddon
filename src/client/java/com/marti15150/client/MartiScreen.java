package com.marti15150.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
		Draw.frame(graphics, x, y, w, h, radius, 0, 0, color);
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

	private record Part(float x, float z, float y, int w, int h, int d, int u, int v, int layerU, int layerV,
			float grow, boolean cape) {
	}

	protected void character(GuiGraphicsExtractor graphics, int left, int top, float yaw) {
		boolean custom = MenuSkin.ready();
		Identifier skin = custom ? MenuSkin.ID
				: Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");
		int arm = custom && MenuSkin.slim ? 3 : 4;
		boolean old = custom && MenuSkin.legacy;
		float sin = (float) Math.sin(yaw);
		float cos = (float) Math.cos(yaw);

		List<Part> parts = new ArrayList<>();
		parts.add(new Part(0, 0, 0, 8, 8, 8, 0, 0, 32, 0, 0.5F, false));
		parts.add(new Part(0, 0, 8, 8, 12, 4, 16, 16, old ? -1 : 16, 32, 0.25F, false));
		parts.add(new Part(-4 - arm / 2.0F, 0, 8, arm, 12, 4, 40, 16, old ? -1 : 40, 32, 0.25F, false));
		parts.add(new Part(4 + arm / 2.0F, 0, 8, arm, 12, 4, old ? 40 : 32, old ? 16 : 48, old ? -1 : 48, 48, 0.25F, false));
		parts.add(new Part(-2, 0, 20, 4, 12, 4, 0, 16, old ? -1 : 0, 32, 0.25F, false));
		parts.add(new Part(2, 0, 20, 4, 12, 4, old ? 0 : 16, old ? 16 : 48, old ? -1 : 0, 48, 0.25F, false));
		if (MenuSkin.cape) {
			parts.add(new Part(0, -2.7F, 8, 10, 16, 1, 0, 0, -1, 0, 0, true));
		}
		parts.sort(Comparator.comparingDouble((Part part) -> -part.x() * sin + part.z() * cos));

		float center = left + 236;
		float head = top + 14;
		for (Part part : parts) {
			Identifier texture = part.cape() ? MenuSkin.CAPE_ID : skin;
			int textureHeight = part.cape() || old ? 32 : 64;
			cuboid(graphics, texture, part, part.u(), part.v(), 0, center, head, sin, cos, textureHeight);
			if (part.layerU() >= 0) {
				cuboid(graphics, texture, part, part.layerU(), part.layerV(), part.grow(), center, head, sin, cos,
						textureHeight);
			}
		}
	}

	private void cuboid(GuiGraphicsExtractor graphics, Identifier texture, Part part, int u, int v, float grow,
			float center, float head, float sin, float cos, int textureHeight) {
		float p = 26.0F;
		int w = part.w();
		int d = part.d();
		// right side, front, left side, back
		int[] normalX = {-1, 0, 1, 0};
		int[] normalZ = {0, 1, 0, -1};
		int[] faceWidth = {d, w, d, w};
		int[] offset = part.cape() ? new int[]{d + w, d + w + d, 0, d} : new int[]{0, d, d + w, d + w + d};
		for (int face = 0; face < 4; face++) {
			float facing = -normalX[face] * sin + normalZ[face] * cos;
			if (facing <= 0.01F) {
				continue;
			}
			float x = part.x() + normalX[face] * (w / 2.0F + grow);
			float z = part.z() + normalZ[face] * (d / 2.0F + grow);
			float width = (faceWidth[face] + grow * 2) * facing;
			graphics.pose().pushMatrix();
			graphics.pose().translate(center + p * (x * cos + z * sin - width / 2), head + p * (part.y() - grow));
			graphics.pose().scale(p * width / faceWidth[face], p * (part.h() + grow * 2) / part.h());
			graphics.blit(GuiPipeline.TEXTURED, texture, 0, 0, u + offset[face], v + d, faceWidth[face], part.h(),
					64, textureHeight);
			graphics.pose().popMatrix();
		}
	}
}
