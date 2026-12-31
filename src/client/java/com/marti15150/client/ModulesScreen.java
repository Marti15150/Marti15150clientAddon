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
			int column = module.ordinal() % 4;
			int row = module.ordinal() / 4;
			if (old) {
				area(left() + 26 + column * 210, top() + 82 + row * 175, 190, 156, module::toggle);
			} else {
				area(left() + 55 + column * 385, top() + 160 + row * 315, 340, 275, module::toggle);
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
			int tileX = x + 55 + module.ordinal() % 4 * 385;
			int tileY = y + 160 + module.ordinal() / 4 * 315;
			boolean over = hover(graphics, tileX, tileY, 340, 275);
			Draw.frame(graphics, tileX, tileY, 340, 275, 40, 9, over ? 0xFFFFFFFF : 0x99A0A0A0, Draw.HUD_FILL);
			Draw.scaled(graphics, module.icon, tileX + 170 - module.iconWidth, tileY + 102 - module.iconHeight,
					module.iconWidth, module.iconHeight, 2);
			Draw.frame(graphics, tileX, tileY + 203, 340, 72, 32, 0, 0, module.enabled() ? 0xFF22D04A : 0xFFED1C24);
			Draw.centered(graphics, module.title, tileX + 170, tileY + 226, 3.6F);
		}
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
			int tileX = x + 26 + module.ordinal() % 4 * 210;
			int tileY = y + 82 + module.ordinal() / 4 * 175;
			boolean over = hover(graphics, tileX, tileY, 190, 156);
			Draw.frame(graphics, tileX, tileY, 190, 156, 0, 9, over ? 0xFFFFFFFF : 0xFF000000, Draw.HUD_FILL);
			boolean two = module == Module.SCOREBOARD;
			Draw.scaled(graphics, module.icon, tileX + 95 - module.iconWidth / 2.0F, tileY + (two ? 14 : 18),
					module.iconWidth, module.iconHeight, 1);
			if (two) {
				Draw.vanilla(graphics, "Hide", tileX + 95, tileY + 68, 2.4F, 0xFFFFFFFF);
				Draw.vanilla(graphics, "Scoreboard", tileX + 95, tileY + 90, 2.4F, 0xFFFFFFFF);
			} else {
				Draw.vanilla(graphics, module.title, tileX + 95, tileY + 82, 2.4F, 0xFFFFFFFF);
			}
			graphics.fill(tileX + 9, tileY + 111, tileX + 181, tileY + 147, module.enabled() ? 0xFF22FF00 : 0xFFED1C24);
			Draw.vanilla(graphics, module.enabled() ? "Enabled" : "Disabled", tileX + 95, tileY + 119, 2.6F, 0xFFFFFFFF);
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
