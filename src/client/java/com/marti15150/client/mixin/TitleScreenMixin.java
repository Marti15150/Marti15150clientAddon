package com.marti15150.client.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

	// Moved into our own mod namespace so standard Minecraft texture packs cannot override it
	@Unique
	private static final Identifier MARTI_LOGO = Identifier.fromNamespaceAndPath(
			"marti15150-launcher",
			"textures/gui/title/marti_logo.png"
	);

	@Unique
	private final List<Button> marti15150$buttons = new ArrayList<>();

	protected TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void marti15150$simplifyButtons(CallbackInfo ci) {
		// Remove all vanilla widgets
		List<GuiEventListener> toRemove = new ArrayList<>(this.children());
		for (GuiEventListener child : toRemove) {
			if (child instanceof AbstractWidget widget) {
				this.removeWidget(widget);
			}
		}
		marti15150$buttons.clear();

		int centerX = this.width / 2;
		int buttonWidth = 200;
		int buttonHeight = 20;
		int startY = this.height / 2 + 8;
		int spacing = 24;

		// Only the 4 buttons from the design (Singleplayer, Multiplayer, Options, Quit)
		Button singleplayer = this.addRenderableWidget(Button.builder(Component.literal("Singleplayer"), b -> {
			this.minecraft.gui.setScreen(new SelectWorldScreen(this));
		}).bounds(centerX - buttonWidth / 2, startY, buttonWidth, buttonHeight).build());

		Button multiplayer = this.addRenderableWidget(Button.builder(Component.literal("Multiplayer"), b -> {
			this.minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
		}).bounds(centerX - buttonWidth / 2, startY + spacing, buttonWidth, buttonHeight).build());

		Button options = this.addRenderableWidget(Button.builder(Component.literal("Options"), b -> {
			this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options));
		}).bounds(centerX - 100, startY + spacing * 2, 98, buttonHeight).build());

		Button quit = this.addRenderableWidget(Button.builder(Component.literal("Quit"), b -> {
			this.minecraft.stop();
		}).bounds(centerX + 2, startY + spacing * 2, 98, buttonHeight).build());

		marti15150$buttons.add(singleplayer);
		marti15150$buttons.add(multiplayer);
		marti15150$buttons.add(options);
		marti15150$buttons.add(quit);
	}

	@Inject(method = "extractRenderState", at = @At("RETURN"))
	private void marti15150$renderCustomMenu(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		int centerX = this.width / 2;

		// Draw custom logo keeping the 700x500 (7:5) aspect ratio
		int logoW = 140;
		int logoH = 100;
		int logoX = centerX - logoW / 2;
		int logoY = (this.height / 2 + 8) - logoH - 10;
		graphics.blit(MARTI_LOGO, logoX, logoY, 0, 0, logoW, logoH, logoW, logoH);

		// Draw custom rounded black buttons directly in code so texture packs cannot change them
		for (Button button : marti15150$buttons) {
			marti15150$drawPillButton(graphics, button);
		}
	}

	@Unique
	private void marti15150$drawPillButton(GuiGraphicsExtractor graphics, Button button) {
		int x = button.getX();
		int y = button.getY();
		int w = button.getWidth();
		int h = button.getHeight();
		boolean hover = graphics.mouseX() >= x && graphics.mouseX() < x + w
				&& graphics.mouseY() >= y && graphics.mouseY() < y + h;

		int bg = hover ? 0xFF1F1F1F : 0xFF000000;
		int r = h / 2;

		// Center solid rectangle
		graphics.fill(x + r, y, x + w - r, y + h, bg);

		// Left & right rounded caps
		for (int dy = 0; dy < h; dy++) {
			double cy = dy + 0.5 - r;
			int dx = (int) Math.round(Math.sqrt(Math.max(0.0, r * r - cy * cy)));
			int inset = r - dx;
			graphics.fill(x + inset, y + dy, x + r, y + dy + 1, bg);
			graphics.fill(x + w - r, y + dy, x + w - inset, y + dy + 1, bg);
		}

		// Centered white label
		String text = button.getMessage().getString();
		int textX = x + (w - this.font.width(text)) / 2;
		int textY = y + (h - 8) / 2;
		graphics.text(this.font, text, textX, textY, 0xFFFFFFFF, false);
	}
}
