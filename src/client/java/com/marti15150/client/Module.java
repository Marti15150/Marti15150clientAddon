package com.marti15150.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public enum Module {
	KEYSTROKES("keystrokes", 95, 58, "Keystrokes"),
	ARMOR("armor", 61, 58, "Armor Hud"),
	FPS("fps", 86, 42, "Show FPS"),
	PING("ping", 68, 39, "Show Ping"),
	SCOREBOARD("scoreboard", 70, 50, "Hide Scoreboard"),
	CHAT("chat", 94, 40, "Hide Chat"),
	FULLBRIGHT("fullbright", 41, 53, "Fullbright"),
	CPS("cps", 86, 42, "CPS"),
	COORDS("coords", 90, 65, "Coordinates"),
	PERSPECTIVE("perspective", 90, 65, "Perspective"),
	CHATHEADS("chatheads", 90, 65, "Chat Heads"),
	NOEXPLOSIONS("noexplosions", 90, 65, "No Explosive Particles"),
	NOPARTICLES("noparticles", 90, 65, "No Particles");

	private static final Path FILE = FabricLoader.getInstance().getGameDir().resolve("marti15150-client/modules.properties");
	private static Properties saved;

	public final String icon;
	public final int iconWidth;
	public final int iconHeight;
	public final String title;

	Module(String icon, int iconWidth, int iconHeight, String title) {
		this.icon = "mod_" + icon;
		this.iconWidth = iconWidth;
		this.iconHeight = iconHeight;
		this.title = title;
	}

	private static Properties saved() {
		if (saved == null) {
			saved = new Properties();
			try (InputStream in = Files.newInputStream(FILE)) {
				saved.load(in);
			} catch (IOException ignored) {
			}
		}
		return saved;
	}

	public boolean enabled() {
		return Boolean.parseBoolean(saved().getProperty(name()));
	}

	public void toggle() {
		saved().setProperty(name(), Boolean.toString(!enabled()));
		try {
			Files.createDirectories(FILE.getParent());
			try (OutputStream out = Files.newOutputStream(FILE)) {
				saved().store(out, null);
			}
		} catch (IOException ignored) {
		}
	}
}
