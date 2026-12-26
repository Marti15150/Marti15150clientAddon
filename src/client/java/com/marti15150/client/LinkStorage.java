package com.marti15150.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class LinkStorage {
	private static final Path DIR = FabricLoader.getInstance().getGameDir().resolve("marti15150-client");
	private static final Path CODE = DIR.resolve("link.json");
	private static final Path LINKED = DIR.resolve("linked.json");

	private LinkStorage() {
	}

	public static boolean isLinked() {
		return Files.exists(LINKED);
	}

	public static boolean hasKey() {
		return Files.exists(DIR.resolve("key.json"));
	}

	public static String readCode() {
		try {
			JsonObject json = JsonParser.parseString(Files.readString(CODE)).getAsJsonObject();
			if (json.has("expires") && json.get("expires").getAsLong() < System.currentTimeMillis()) {
				return null;
			}
			return json.get("code").getAsString();
		} catch (IOException | RuntimeException e) {
			return null;
		}
	}

	public static boolean link() {
		try {
			Files.createDirectories(DIR);
			JsonObject json = new JsonObject();
			json.addProperty("linked", true);
			json.addProperty("name", Minecraft.getInstance().getUser().getName());
			Files.writeString(LINKED, json.toString());
			Files.deleteIfExists(CODE);
			return true;
		} catch (IOException e) {
			return false;
		}
	}
}
