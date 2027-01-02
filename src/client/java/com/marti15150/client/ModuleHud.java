package com.marti15150.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class ModuleHud {
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

	private static final Deque<Long> LEFT = new ArrayDeque<>();
	private static final Deque<Long> RIGHT = new ArrayDeque<>();
	private static boolean leftDown;
	private static boolean rightDown;

	public static boolean hidden;

	private ModuleHud() {
	}

	public static void draw(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (hidden || player == null) {
			return;
		}
		countClicks(minecraft.options);
		boolean old = Menus.isOld();
		if (Module.ARMOR.enabled()) {
			armor(graphics, player, old);
		}

		float scale = Math.min(graphics.guiWidth() / 1920.0F, graphics.guiHeight() / 1200.0F);
		int width = Math.round(graphics.guiWidth() / scale);
		int height = Math.round(graphics.guiHeight() / scale);
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale, scale);
		top(graphics, minecraft, player, width, old);
		if (Module.COORDS.enabled()) {
			box(graphics, 12, 12, 360, 140, old, Draw.HUD_FILL);
			String[] position = {"X: " + player.getBlockX(), "Y: " + player.getBlockY(), "Z: " + player.getBlockZ()};
			for (int i = 0; i < position.length; i++) {
				if (old) {
					graphics.pose().pushMatrix();
					graphics.pose().translate(36, 28 + i * 40);
					graphics.pose().scale(3.5F, 3.5F);
					graphics.text(minecraft.font, position[i], 0, 0, 0xFFFFFFFF, false);
					graphics.pose().popMatrix();
				} else {
					Draw.word(graphics, position[i], 36, 30 + i * 40, 4, false);
				}
			}
		}
		if (Module.KEYSTROKES.enabled()) {
			keys(graphics, minecraft.options, width - 276, height - 394, old);
		}
		graphics.pose().popMatrix();
	}

	private static void countClicks(Options options) {
		long now = System.currentTimeMillis();
		boolean left = options.keyAttack.isDown();
		boolean right = options.keyUse.isDown();
		if (left && !leftDown) {
			LEFT.add(now);
		}
		if (right && !rightDown) {
			RIGHT.add(now);
		}
		leftDown = left;
		rightDown = right;
		while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) {
			LEFT.poll();
		}
		while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) {
			RIGHT.poll();
		}
	}

	private static void box(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean old, int fill) {
		if (old) {
			Draw.frame(graphics, x, y, w, h, 0, 5, 0xFF000000, fill);
		} else {
			Draw.frame(graphics, x, y, w, h, Math.min(24, h / 3), 0, 0, fill);
		}
	}

	private static void label(GuiGraphicsExtractor graphics, String text, int x, int y, int w, int h, boolean old, boolean dark) {
		if (old) {
			Draw.vanilla(graphics, text, x + w / 2.0F, y + h / 2.0F - 14, 3.5F, dark ? 0xFF141414 : 0xFFFFFFFF);
		} else {
			Draw.word(graphics, text, x + (w - Draw.width(text, 4)) / 2.0F, y + h / 2.0F - 14, 4, dark);
		}
	}

	private static void top(GuiGraphicsExtractor graphics, Minecraft minecraft, LocalPlayer player, int width, boolean old) {
		String fps = Module.FPS.enabled() ? minecraft.getFps() + " FPS" : null;
		String ping = null;
		if (Module.PING.enabled() && minecraft.getConnection() != null) {
			PlayerInfo info = minecraft.getConnection().getPlayerInfo(player.getUUID());
			ping = (info == null ? 0 : info.getLatency()) + " MS";
		}
		String cps = Module.CPS.enabled() ? LEFT.size() + "/" + RIGHT.size() + " CPS" : null;
		int count = (fps == null ? 0 : 1) + (ping == null ? 0 : 1) + (cps == null ? 0 : 1);
		int x = width / 2 - (count * 230 + (count - 1) * 14) / 2;
		for (String text : new String[]{fps, ping, cps}) {
			if (text != null) {
				box(graphics, x, 8, 230, 68, old, Draw.HUD_FILL);
				label(graphics, text, x, 8, 230, 68, old, false);
				x += 244;
			}
		}
	}

	private static void key(GuiGraphicsExtractor graphics, KeyMapping mapping, String text, int x, int y, int w, int h, boolean old) {
		boolean down = mapping.isDown();
		box(graphics, x, y, w, h, old, down ? 0xCCFFFFFF : Draw.HUD_FILL);
		if (text == null) {
			graphics.fill(x + 24, y + h / 2 - 5, x + w - 24, y + h / 2 + 5, down ? 0xFF141414 : 0xFFFFFFFF);
		} else {
			label(graphics, text, x, y, w, h, old, down);
		}
	}

	private static void keys(GuiGraphicsExtractor graphics, Options options, int x, int y, boolean old) {
		key(graphics, options.keyUp, "W", x + 90, y, 80, 84, old);
		key(graphics, options.keyLeft, "A", x, y + 94, 80, 84, old);
		key(graphics, options.keyDown, "S", x + 90, y + 94, 80, 84, old);
		key(graphics, options.keyRight, "D", x + 180, y + 94, 80, 84, old);
		key(graphics, options.keyJump, null, x, y + 188, 260, 56, old);
		key(graphics, options.keyAttack, "LMB", x, y + 254, 125, 64, old);
		key(graphics, options.keyUse, "RMB", x + 135, y + 254, 125, 64, old);
		key(graphics, options.keySprint, "CTRL", x, y + 328, 125, 64, old);
		key(graphics, options.keyShift, "SHIFT", x + 135, y + 328, 125, 64, old);
	}

	private static void armor(GuiGraphicsExtractor graphics, LocalPlayer player, boolean old) {
		List<ItemStack> worn = new ArrayList<>();
		for (EquipmentSlot slot : ARMOR) {
			ItemStack stack = player.getItemBySlot(slot);
			if (!stack.isEmpty()) {
				worn.add(stack);
			}
		}
		boolean offhand = !player.getOffhandItem().isEmpty() && player.getMainArm() == HumanoidArm.RIGHT;
		int right = graphics.guiWidth() / 2 - 91 - (offhand ? 33 : 4);
		int y = graphics.guiHeight() - 22;
		for (int i = 0; i < worn.size(); i++) {
			int x = right - 22 - (worn.size() - 1 - i) * 24;
			Draw.frame(graphics, x, y, 22, 22, old ? 0 : 6, old ? 1 : 0, old ? 0xFF000000 : 0, Draw.HUD_FILL);
			ItemStack stack = worn.get(i);
			graphics.fakeItem(stack, x + 3, y + 3);
			if (!stack.isDamageableItem()) {
				continue;
			}
			float left = 1.0F - (float) stack.getDamageValue() / stack.getMaxDamage();
			int color = left > 0.5F ? 0xFF22D04A : left > 0.2F ? 0xFFFFD02A : 0xFFED1C24;
			graphics.fill(x + 2, y - 5, x + 20, y - 2, 0xFF000000);
			graphics.fill(x + 2, y - 5, x + 2 + Math.max(1, Math.round(18 * left)), y - 2, color);
			if (left <= 0.2F) {
				graphics.fill(x + 2, y + 5, x + 4, y + 14, 0xFFED1C24);
				graphics.fill(x + 2, y + 16, x + 4, y + 18, 0xFFED1C24);
			}
		}
	}
}
