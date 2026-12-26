package com.marti15150.client.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

	@Shadow
	private SplashRenderer splash;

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
		marti15150$clearVanillaExtras();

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

		Button singleplayer = marti15150$createInvisibleButton(
				Component.literal("Singleplayer"),
				centerX - buttonWidth / 2, startY, buttonWidth, buttonHeight,
				b -> this.minecraft.gui.setScreen(new SelectWorldScreen(this))
		);

		Button multiplayer = marti15150$createInvisibleButton(
				Component.literal("Multiplayer"),
				centerX - buttonWidth / 2, startY + spacing, buttonWidth, buttonHeight,
				b -> this.minecraft.gui.setScreen(new JoinMultiplayerScreen(this))
		);

		Button options = marti15150$createInvisibleButton(
				Component.literal("Options"),
				centerX - 100, startY + spacing * 2, 98, buttonHeight,
				b -> this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options))
		);

		Button quit = marti15150$createInvisibleButton(
				Component.literal("Quit"),
				centerX + 2, startY + spacing * 2, 98, buttonHeight,
				b -> this.minecraft.stop()
		);

		marti15150$buttons.add(singleplayer);
		marti15150$buttons.add(multiplayer);
		marti15150$buttons.add(options);
		marti15150$buttons.add(quit);
	}

	@Unique
	private Button marti15150$createInvisibleButton(
			Component label, int x, int y, int w, int h, Button.OnPress onPress
	) {
		Button btn = Button.builder(label, onPress)
				.bounds(x, y, w, h)
				.build();
		btn.setAlpha(0.0F);
		btn.active = true;
		return this.addRenderableWidget(btn);
	}

	@Unique
	private void marti15150$clearVanillaExtras() {
		this.splash = null;
		for (Field field : TitleScreen.class.getDeclaredFields()) {
			try {
				field.setAccessible(true);
				Class<?> type = field.getType();
				String name = field.getName().toLowerCase();
				if (name.contains("realm") || name.contains("splash") || name.contains("warning")
						|| type.getName().toLowerCase().contains("realm")) {
					if (!type.isPrimitive()) {
						field.set(this, null);
					} else if (type == boolean.class) {
						field.setBoolean(this, false);
					}
				}
			} catch (ReflectiveOperationException ignored) {
			}
		}
	}

	@Inject(method = "extractRenderState", at = @At("HEAD"))
	private void marti15150$beforeRender(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		marti15150$clearVanillaExtras();
		for (GuiEventListener child : this.children()) {
			if (child instanceof AbstractWidget widget && !marti15150$buttons.contains(widget)) {
				widget.setAlpha(0.0F);
				widget.active = false;
			}
		}
	}

	@Inject(method = "extractRenderState", at = @At("RETURN"))
	private void marti15150$renderCustomMenu(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		int centerX = this.width / 2;

		// Draw the custom rounded black buttons directly on TitleScreen
		for (Button button : marti15150$buttons) {
			marti15150$drawPillButton(graphics, button);
		}

		// Draw the white logo right above the black buttons (700x500 -> 140x100)
		int logoW = 140;
		int logoH = 100;
		int logoX = centerX - logoW / 2;
		int logoY = (this.height / 2 + 8) - logoH - 12;
		marti15150$blitTexture(graphics, MARTI_LOGO, logoX, logoY, logoW, logoH);
	}

	@Unique
	private void marti15150$blitTexture(
			GuiGraphicsExtractor graphics, Identifier id, int x, int y, int w, int h
	) {
		// Try exact GuiGraphicsExtractor.blit signatures used in Mojang/Fabric 26.4.x
		Class<?>[] sigs[] = new Class<?>[][]{
				new Class<?>[]{Identifier.class, int.class, int.class, int.class, int.class, float.class, float.class, int.class, int.class, int.class, int.class},
				new Class<?>[]{Identifier.class, int.class, int.class, float.class, float.class, int.class, int.class, int.class, int.class},
				new Class<?>[]{Identifier.class, int.class, int.class, int.class, int.class, int.class, int.class}
		};
		Object[][] args = new Object[][]{
				new Object[]{id, x, y, x + w, y + h, 0.0F, 0.0F, (float) w, (float) h, w, h},
				new Object[]{id, x, y, 0.0F, 0.0F, w, h, w, h},
				new Object[]{id, x, y, 0, 0, w, h}
		};
		for (int i = 0; i < sigs.length; i++) {
			if (marti15150$invokeBlit(graphics, sigs[i], args[i])) {
				return;
			}
		}
		// Last-resort fallback: draw a clean white outline/placeholder only if blit failed
		// (none, so no grid/noise ever appears)
	}

	@Unique
	private boolean marti15150$invokeBlit(
			GuiGraphicsExtractor graphics, Class<?>[] params, Object[] args
	) {
		try {
			Method m = GuiGraphicsExtractor.class.getMethod("blit", params);
			m.invoke(graphics, args);
			return true;
		} catch (ReflectiveOperationException ignored) {
			return false;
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

		graphics.fill(x + r, y, x + w - r, y + h, bg);

		for (int dy = 0; dy < h; dy++) {
			double cy = dy + 0.5 - r;
			int dx = (int) Math.round(Math.sqrt(Math.max(0.0, r * r - cy * cy)));
			int inset = r - dx;
			graphics.fill(x + inset, y + dy, x + r, y + dy + 1, bg);
			graphics.fill(x + w - r, y + dy, x + w - inset, y + dy + 1, bg);
		}

		String text = button.getMessage().getString();
		int textX = x + (w - this.font.width(text)) / 2;
		int textY = y + (h - 8) / 2;
		graphics.text(this.font, text, textX, textY, 0xFFFFFFFF, false);
	}
}
