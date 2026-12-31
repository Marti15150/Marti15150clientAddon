package com.marti15150.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

public class MartiPauseScreen extends MartiScreen {
	private record Row(String name, int width, int height, Runnable action) {
	}

	private final Screen vanilla;
	private final List<Row> rows = new ArrayList<>();
	private String cpu = "0% CPU";
	private long nextCpu;

	public MartiPauseScreen(Screen vanilla) {
		this.vanilla = vanilla;
	}

	@Override
	protected void init() {
		super.init();
		rows.clear();
		vanillaRow("options", 192, 39, "menu.options");
		vanillaRow("advancements", 319, 35, "gui.advancements");
		vanillaRow("statistics", 241, 34, "gui.stats");
		rows.add(new Row("mods", 140, 36, this::openMods));
		rows.add(new Row("more", 139, 26, () -> Marti15150LauncherClient.showVanilla(vanilla)));
		vanillaRow("lan", 260, 26, "menu.shareToLan");

		int right = designWidth - 1920;
		area(right + 1095, 255, 734, 159, this::onClose);
		for (int i = 0; i < rows.size(); i++) {
			area(right + 1110, rowY(i), 360, 37, rows.get(i).action());
		}
		area(right + 1098, 755, 739, 87,
				() -> Menus.press(Menus.find(vanilla, "menu.returnToMenu", "menu.disconnect")));
		area(15, designHeight - 87, 70, 72, () -> {
			Menus.toggle();
			Marti15150LauncherClient.showVanilla(vanilla);
		});
	}

	private void vanillaRow(String name, int w, int h, String key) {
		AbstractButton button = Menus.find(vanilla, key);
		if (button != null && button.active) {
			rows.add(new Row(name, w, h, () -> Menus.press(button)));
		}
	}

	private int rowY(int index) {
		return 429 + index * 38;
	}

	private void openMods() {
		try {
			Object screen = Class.forName("com.terraformersmc.modmenu.api.ModMenuApi")
					.getMethod("createModsScreen", Screen.class)
					.invoke(null, this);
			minecraft.gui.setScreen((Screen) screen);
		} catch (ReflectiveOperationException e) {
			minecraft.gui.setScreen(new ModListScreen(this));
		}
	}

	private String cpuText() {
		long now = System.currentTimeMillis();
		if (now >= nextCpu) {
			nextCpu = now + 1000;
			try {
				double load = ManagementFactory
						.getPlatformMXBean(com.sun.management.OperatingSystemMXBean.class)
						.getProcessCpuLoad();
				cpu = Math.max(0, Math.round(load * 100)) + "% CPU";
			} catch (Throwable e) {
				cpu = "-% CPU";
			}
		}
		return cpu;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale, scale);
		int right = designWidth - 1920;

		image(graphics, "character", (designWidth - 888) * 445 / 1032 - 236, designHeight - 969, 473, 802);
		graphics.fill(right + 1032, 0, designWidth, designHeight, 0x55000000);

		rounded(graphics, 31, 15, 300, 91, 28, 0x99000000);
		graphics.pose().pushMatrix();
		graphics.pose().translate(62, 28);
		graphics.pose().scale(0.35F, 0.35F);
		image(graphics, "badge_logo", 0, 0, 116, 200);
		graphics.pose().popMatrix();
		image(graphics, "badge_text", 129, 33, 189, 59);

		drawStatus(graphics, right + 1040);

		rounded(graphics, right + 1095, 255, 734, 159, 34,
				hover(graphics, right + 1095, 255, 734, 159) ? 0xFF3DFF75 : 0xFF00FF47);
		image(graphics, "back_to_game", right + 1156, 305, 616, 73);

		for (int i = 0; i < rows.size(); i++) {
			Row row = rows.get(i);
			int x = right + 1117 + (hover(graphics, right + 1110, rowY(i), 360, 37) ? 14 : 0);
			image(graphics, row.name(), x, rowY(i) + (37 - row.height()) / 2, row.width(), row.height());
		}

		rounded(graphics, right + 1098, 755, 739, 87, 34,
				hover(graphics, right + 1098, 755, 739, 87) ? 0xFFFF3A42 : 0xFFED1C24);
		image(graphics, "main_menu", right + 1290, 784, 338, 30);

		rounded(graphics, designWidth - 378, designHeight - 116, 359, 106, 28, 0x66000000);
		word(graphics, minecraft.getFps() + " FPS", designWidth - 355, designHeight - 76);
		String usage = cpuText();
		word(graphics, usage, designWidth - 42 - textWidth(usage), designHeight - 76);

		switchButton(graphics, 15, designHeight - 87);
		graphics.pose().popMatrix();
	}

	private void drawStatus(GuiGraphicsExtractor graphics, int x) {
		boolean single = minecraft.getSingleplayerServer() != null;
		int y = 46;
		word(graphics, single ? "SINGLEPLAYER" : "MULTIPLAYER", x, 10);
		if (single) {
			word(graphics, minecraft.getSingleplayerServer().getWorldData().getLevelName(), x, y);
		} else {
			ServerData server = minecraft.getCurrentServer();
			word(graphics, server == null ? "SERVER" : server.name, x, y);
			if (minecraft.getConnection() != null && minecraft.player != null) {
				PlayerInfo info = minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID());
				String ping = info == null ? "" : "  " + info.getLatency() + " MS";
				y += 38;
				word(graphics, minecraft.getConnection().getOnlinePlayers().size() + " ONLINE" + ping, x, y);
			}
		}
		y += 40;
		rounded(graphics, x + 4, y + 4, 20, 20, 10, 0xFF00FF47);
		word(graphics, single ? "PAUSED" : "PLAYING", x + 30, y);
	}
}
