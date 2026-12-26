package com.marti15150.client.mixin;

import com.marti15150.client.CustomTitleScreen;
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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

	private static final Identifier LOGO = Identifier.fromNamespaceAndPath("minecraft", "textures/gui/title/marti_logo.png");

	protected TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void marti15150$simplifyButtons(CallbackInfo ci) {
		// Remove all existing widgets
		List<GuiEventListener> toRemove = new ArrayList<>(this.children());
		for (GuiEventListener child : toRemove) {
			if (child instanceof AbstractWidget) {
				this.removeWidget((AbstractWidget) child);
			}
		}

		int centerX = this.width / 2;
		int buttonWidth = 200;
		int buttonHeight = 20;
		int startY = this.height / 2 + 10;
		int spacing = 24;

		// Only the 4 buttons from the screenshot
		this.addRenderableWidget(Button.builder(Component.literal("Singleplayer"), b -> {
			this.minecraft.setScreen(new SelectWorldScreen(this));
		}).bounds(centerX - buttonWidth / 2, startY, buttonWidth, buttonHeight).build());

		this.addRenderableWidget(Button.builder(Component.literal("Multiplayer"), b -> {
			this.minecraft.setScreen(new JoinMultiplayerScreen(this));
		}).bounds(centerX - buttonWidth / 2, startY + spacing, buttonWidth, buttonHeight).build());

		this.addRenderableWidget(Button.builder(Component.literal("Options"), b -> {
			this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
		}).bounds(centerX - 102, startY + spacing * 2, 98, buttonHeight).build());

		this.addRenderableWidget(Button.builder(Component.literal("Quit"), b -> {
			this.minecraft.stop();
		}).bounds(centerX + 4, startY + spacing * 2, 98, buttonHeight).build());
	}

	@Inject(method = "extractRenderState", at = @At("RETURN"))
	private void marti15150$drawLogo(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		int centerX = this.width / 2;
		int logoW = 160;
		int logoH = 110;
		int logoX = centerX - logoW / 2;
		int logoY = this.height / 4 - 30;

		// Draw the custom logo on top of everything
		graphics.blit(LOGO, logoX, logoY, 0, 0, logoW, logoH, logoW, logoH);
	}
}
