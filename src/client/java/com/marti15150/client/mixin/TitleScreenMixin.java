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
	private static final Identifier PANORAMA_0 = Identifier.fromNamespaceAndPath(
			"marti15150-launcher",
			"textures/gui/title/background/panorama_0.png"
	);
	@Unique
	private static final Identifier PANORAMA_1 = Identifier.fromNamespaceAndPath(
			"marti15150-launcher",
			"textures/gui/title/background/panorama_1.png"
	);
	@Unique
	private static final Identifier PANORAMA_2 = Identifier.fromNamespaceAndPath(
			"marti15150-launcher",
			"textures/gui/title/background/panorama_2.png"
	);
	@Unique
	private static final Identifier PANORAMA_3 = Identifier.fromNamespaceAndPath(
			"marti15150-launcher",
			"textures/gui/title/background/panorama_3.png"
	);
	@Unique
	private static final Identifier PANORAMA_4 = Identifier.fromNamespaceAndPath(
			"marti15150-launcher",
			"textures/gui/title/background/panorama_4.png"
	);
	@Unique
	private static final Identifier PANORAMA_5 = Identifier.fromNamespaceAndPath(
			"marti15150-launcher",
			"textures/gui/title/background/panorama_5.png"
	);

	@Unique
	private final List<Button> marti15150$buttons = new ArrayList<>();

	protected TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void marti15150$simplifyButtons(CallbackInfo ci) {
		marti15150$clearVanillaExtras();

		// Remove all vanilla widgets (including Realms notifications, buttons, splashes, etc.)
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
		Button btn = new Button.Builder(label, onPress)
				.bounds(x, y, w, h)
				.build() {
			@Override
			public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
				// Intentionally empty: prevents vanilla or resource-pack button/icon rendering
			}
		};
		btn.visible = true;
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
		// Also hide any late-added vanilla widgets (such as Realms notification icon)
		for (GuiEventListener child : this.children()) {
			if (child instanceof AbstractWidget widget && !marti15150$buttons.contains(widget)) {
				widget.visible = false;
				widget.active = false;
			}
		}
	}

	@Inject(method = "extractRenderState", at = @At("RETURN"))
	private void marti15150$renderCustomMenu(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		int centerX = this.width / 2;

		// Full-screen cover over any vanilla/resource-pack overlays, corner texts, or Realms icons
		marti15150$drawPanoramaCover(graphics);

		// Draw custom logo keeping 700x500 (7:5) aspect ratio
		int logoW = 140;
		int logoH = 100;
		int logoX = centerX - logoW / 2;
		int logoY = (this.height / 2 + 8) - logoH - 10;
		graphics.blit(MARTI_LOGO, logoX, logoY, 0, 0, logoW, logoH, logoW, logoH);

		// Draw custom rounded black pill buttons directly in code
		for (Button button : marti15150$buttons) {
			marti15150$drawPillButton(graphics, button);
		}
	}

	@Unique
	private void marti15150$drawPanoramaCover(GuiGraphicsExtractor graphics) {
		// Subtle dark-blue/night tint fallback so even before panorama loads there are no stray pixels
		graphics.fill(0, 0, this.width, this.height, 0xFF0E1624);

		// Slowly rotate across the mod's own panorama faces (immune to texture packs)
		float yaw = (System.currentTimeMillis() % 60000L) / 60000.0F * 360.0F;
		Identifier face = marti15150$selectPanoramaFace(yaw);
		graphics.blit(face, 0, 0, 0, 0, this.width, this.height, this.width, this.height);
	}

	@Unique
	private Identifier marti15150$selectPanoramaFace(float yaw) {
		int sector = ((int) (yaw / 90.0F)) % 4;
		return switch (sector) {
			case 0 -> PANORAMA_0;
			case 1 -> PANORAMA_1;
			case 2 -> PANORAMA_2;
			default -> PANORAMA_3;
		};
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
