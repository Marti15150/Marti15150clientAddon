package com.marti15150.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;

public class ModulesScreen extends MartiScreen {
	private boolean old;

	@Override
	protected void init() {
		super.init();
		old = Menus.isOld();
		if (old) {
			scale = Math.min(width / 1578.0F, height / 888.0F);
			designWidth = Math.round(width / scale);
			designHeight = Math.round(height / scale);
		}
		if (old) {
			area(left() + 910, top() + 8, 48, 48, this::onClose);
		} else {
			area(left() + 1495, top() + 30, 80, 80, this::onClose);
		}
		for (Module module : Module.values()) {
			int column = module.ordinal() % 5;
			int row = module.ordinal() / 5;
			if (old) {
				area(left() + 28 + column * 185, top() + 74 + row * 158, 168, 146, module::toggle);
			} else {
				area(left() + 62 + column * 300, top() + 160 + row * 258, 280, 230, module::toggle);
			}
		}
	}

	private int left() {
		return (designWidth - (old ? 964 : 1605)) / 2;
	}

	private int top() {
		return (designHeight - (old ? 555 : 960)) / 2;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale, scale);
		if (old) {
			drawOld(graphics, left(), top());
		} else {
			drawNew(graphics, left(), top());
		}
		graphics.pose().popMatrix();
	}

	private void drawNew(GuiGraphicsExtractor graphics, int x, int y) {
		Draw.frame(graphics, x, y, 1605, 960, 100, 9, 0x99A0A0A0, Draw.HUD_FILL);
		Draw.scaled(graphics, "badge_logo", x + 75, y + 32, 116, 200, 0.4F);
		Draw.word(graphics, "MARTI15150 CLIENT", x + 148, y + 52, 6, false);
		Draw.word(graphics, "X", x + 1515, y + 48, 8, false);
		for (Module module : Module.values()) {
			int tileX = x + 62 + module.ordinal() % 5 * 300;
			int tileY = y + 160 + module.ordinal() / 5 * 258;
			boolean over = hover(graphics, tileX, tileY, 280, 230);
			Draw.frame(graphics, tileX, tileY, 280, 230, 36, 8, over ? 0xFFFFFFFF : 0x99A0A0A0, Draw.HUD_FILL);
			float size = 120.0F / Math.max(module.iconWidth, module.iconHeight * 1.4F);
			Draw.scaled(graphics, module.icon, tileX + 140 - module.iconWidth * size / 2,
					tileY + 88 - module.iconHeight * size / 2, module.iconWidth, module.iconHeight, size);
			Draw.frame(graphics, tileX, tileY + 170, 280, 60, 28, 0, 0, module.enabled() ? 0xFF22D04A : 0xFFED1C24);
			String[] lines = lines(module.title);
			if (lines.length == 1) {
				Draw.centered(graphics, lines[0], tileX + 140, tileY + 188, 3.4F);
			} else {
				Draw.centered(graphics, lines[0], tileX + 140, tileY + 176, 3);
				Draw.centered(graphics, lines[1], tileX + 140, tileY + 203, 3);
			}
		}
	}

	private static String[] lines(String title) {
		if (title.length() <= 13) {
			return new String[]{title};
		}
		int space = title.lastIndexOf(' ');
		return new String[]{title.substring(0, space), title.substring(space + 1)};
	}

	private void drawOld(GuiGraphicsExtractor graphics, int x, int y) {
		Draw.frame(graphics, x, y, 964, 555, 0, 9, 0xFF000000, Draw.HUD_FILL);
		graphics.fill(x + 9, y + 58, x + 955, y + 67, 0xFF000000);
		Draw.scaled(graphics, "badge_logo", x + 20, y + 12, 116, 200, 0.22F);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + 62, y + 19);
		graphics.pose().scale(3.5F, 3.5F);
		graphics.text(font, "Marti15150 Client", 0, 0, 0xFFFFFFFF, false);
		graphics.pose().popMatrix();
		Draw.vanilla(graphics, "x", x + 934, y + 18, 3.5F, 0xFFFFFFFF);
		for (Module module : Module.values()) {
			int tileX = x + 28 + module.ordinal() % 5 * 185;
			int tileY = y + 74 + module.ordinal() / 5 * 158;
			boolean over = hover(graphics, tileX, tileY, 168, 146);
			Draw.frame(graphics, tileX, tileY, 168, 146, 0, 8, over ? 0xFFFFFFFF : 0xFF000000, Draw.HUD_FILL);
			float size = 64.0F / Math.max(module.iconWidth, module.iconHeight * 1.4F);
			Draw.scaled(graphics, module.icon, tileX + 84 - module.iconWidth * size / 2,
					tileY + 38 - module.iconHeight * size / 2, module.iconWidth, module.iconHeight, size);
			String[] lines = lines(module.title);
			if (lines.length == 1) {
				Draw.vanilla(graphics, lines[0], tileX + 84, tileY + 78, 2.2F, 0xFFFFFFFF);
			} else {
				Draw.vanilla(graphics, lines[0], tileX + 84, tileY + 66, 2, 0xFFFFFFFF);
				Draw.vanilla(graphics, lines[1], tileX + 84, tileY + 86, 2, 0xFFFFFFFF);
			}
			graphics.fill(tileX + 8, tileY + 106, tileX + 160, tileY + 138, module.enabled() ? 0xFF22FF00 : 0xFFED1C24);
			Draw.vanilla(graphics, module.enabled() ? "Enabled" : "Disabled", tileX + 84, tileY + 113, 2.3F, 0xFFFFFFFF);
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (ModuleKeys.OPEN.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
