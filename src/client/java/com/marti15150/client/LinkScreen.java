package com.marti15150.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.net.URI;

public class LinkScreen extends Screen {
	private static final URI APP_URL = URI.create("https://github.com/YOUR_NAME/YOUR_APP_REPO/releases/latest");
	private static final int MAX_ATTEMPTS = 5;

	private final Screen parent;
	private EditBox input;
	private Button linkButton;
	private Button skipButton;
	private Button downloadButton;
	private String typed = "";
	private String message = "";
	private String lastCode = "";
	private int attempts;
	private int top;

	public LinkScreen(Screen parent) {
		super(Component.literal("Account Linking"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		top = Math.max(8, (height - 210) / 2);
		int left = width / 2 - 80;

		input = new EditBox(font, -1000, -1000, 50, 20, Component.literal("Code"));
		input.setMaxLength(4);
		input.setValue(typed);
		input.setResponder(value -> {
			String digits = value.replaceAll("[^0-9]", "");
			if (!digits.equals(value)) {
				input.setValue(digits);
			} else {
				typed = digits;
			}
		});
		addRenderableWidget(input);

		linkButton = addRenderableWidget(Button.builder(Component.literal("LINK"), b -> tryLink())
				.bounds(left, top + 130, 160, 24).build());
		skipButton = addRenderableWidget(Button.builder(Component.literal("SKIP"), b -> onClose())
				.bounds(left, top + 160, 160, 20).build());
		downloadButton = addRenderableWidget(Button.builder(Component.literal("DOWNLOAD THE APP"),
				b -> ConfirmLinkScreen.confirmLinkNow(this, APP_URL))
				.bounds(left, top + 190, 160, 20).build());

		setInitialFocus(input);
	}

	private void tryLink() {
		String code = LinkStorage.readCode();
		if (code == null) {
			message = "No active code. Open the app first.";
			return;
		}
		if (!code.equals(lastCode)) {
			lastCode = code;
			attempts = 0;
		}
		if (attempts >= MAX_ATTEMPTS) {
			message = "Too many tries. Wait for a new code.";
		} else if (!code.equals(typed)) {
			attempts++;
			message = "Wrong code.";
		} else if (LinkStorage.link()) {
			onClose();
		} else {
			message = "Could not save the link.";
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		if (getFocused() != input) {
			setFocused(input);
		}
		super.extractRenderState(graphics);
		int center = width / 2;

		graphics.pose().pushMatrix();
		graphics.pose().translate(center, top);
		graphics.pose().scale(2.0F, 2.0F);
		label(graphics, "ACCOUNT LINKING", 0, 0, 0xFF000000);
		graphics.pose().popMatrix();
		label(graphics, "PLEASE LINK YOUR ACCOUNT TO CONTINUE", center, top + 20, 0xFFC3C3C3);

		for (int i = 0; i < 4; i++) {
			int x = center - 80 + i * 44;
			int y = top + 36;
			graphics.fill(x, y, x + 28, y + 40, 0xFF000000);
			graphics.fill(x + 2, y + 2, x + 26, y + 38, 0xCCFFFFFF);
			if (i < typed.length()) {
				label(graphics, typed.substring(i, i + 1), x + 14, y + 16, 0xFF000000);
			}
		}

		label(graphics, "TYPE YOUR 4 DIGIT CODE, THAT YOU GOT", center, top + 84, 0xFF000000);
		label(graphics, "FROM THE APP!", center, top + 95, 0xFF000000);
		label(graphics, message, center, top + 112, 0xFFD00000);

		drawButton(graphics, linkButton);
		drawButton(graphics, skipButton);
		drawButton(graphics, downloadButton);
	}

	private void label(GuiGraphicsExtractor graphics, String text, int x, int y, int color) {
		graphics.text(font, text, x - font.width(text) / 2, y, color, false);
	}

	private void drawButton(GuiGraphicsExtractor graphics, Button button) {
		int x = button.getX();
		int y = button.getY();
		int w = button.getWidth();
		int h = button.getHeight();
		boolean hover = graphics.mouseX() >= x && graphics.mouseX() < x + w
				&& graphics.mouseY() >= y && graphics.mouseY() < y + h;
		graphics.fill(x, y, x + w, y + h, 0xFF000000);
		graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFFFFFFF);
		graphics.fill(x + 3, y + 3, x + w - 3, y + h - 3, hover ? 0xFFA0A0A0 : 0xFFC3C3C3);
		label(graphics, button.getMessage().getString(), x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
