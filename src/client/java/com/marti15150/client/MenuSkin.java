package com.marti15150.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

public final class MenuSkin {
	public static final Identifier ID = Identifier.fromNamespaceAndPath("marti15150-launcher", "menu_skin");

	private static final Path DIR = FabricLoader.getInstance().getGameDir().resolve("marti15150-client/skins");
	private static final Path LOCAL = DIR.resolve("skin.png");
	private static final Path ACCOUNT = DIR.resolve("account.png");
	private static final Path ACCOUNT_MODEL = DIR.resolve("account.txt");

	public static boolean slim;
	public static boolean legacy;

	private static boolean loaded;
	private static boolean requested;
	private static long nextCheck;
	private static String current = "";

	private MenuSkin() {
	}

	public static boolean ready() {
		if (!requested) {
			requested = true;
			download(Minecraft.getInstance().getUser().getProfileId().toString().replace("-", ""));
		}
		long now = System.currentTimeMillis();
		if (now >= nextCheck) {
			nextCheck = now + 1000;
			reload();
		}
		return loaded;
	}

	private static void reload() {
		Path png = Files.exists(LOCAL) ? LOCAL : ACCOUNT;
		try {
			if (!Files.exists(png)) {
				loaded = false;
				current = "";
				return;
			}
			boolean thin = png == LOCAL ? localSlim()
					: Files.exists(ACCOUNT_MODEL) && Files.readString(ACCOUNT_MODEL).trim().equals("slim");
			slim = thin;
			String stamp = png + ":" + Files.getLastModifiedTime(png).toMillis();
			if (stamp.equals(current)) {
				return;
			}
			current = stamp;
			try (InputStream in = Files.newInputStream(png)) {
				NativeImage image = NativeImage.read(in);
				int height = image.getHeight();
				if (image.getWidth() != 64 || (height != 64 && height != 32)) {
					image.close();
					loaded = false;
					return;
				}
				legacy = height == 32;
				TextureResources resources = TextureResources.from2dImage(() -> "marti15150 menu skin", image);
				Minecraft.getInstance().getTextureManager().registerProvider(ID, new ExternalTextureProvider(resources));
				loaded = true;
			}
		} catch (IOException e) {
			loaded = false;
		}
	}

	private static boolean localSlim() {
		try {
			return JsonParser.parseString(Files.readString(DIR.resolve("skin.json")))
					.getAsJsonObject().get("model").getAsString().equals("slim");
		} catch (IOException | RuntimeException e) {
			return false;
		}
	}

	private static void download(String uuid) {
		Thread thread = new Thread(() -> {
			try (InputStream in = open("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid)) {
				String encoded = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
						.getAsJsonObject().getAsJsonArray("properties").get(0).getAsJsonObject()
						.get("value").getAsString();
				JsonObject skin = JsonParser.parseString(
								new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8))
						.getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN");
				String url = skin.get("url").getAsString().replace("http://", "https://");
				boolean thin = skin.has("metadata")
						&& skin.getAsJsonObject("metadata").get("model").getAsString().equals("slim");
				Files.createDirectories(DIR);
				Path temp = DIR.resolve("account.tmp");
				try (InputStream png = open(url)) {
					Files.copy(png, temp, StandardCopyOption.REPLACE_EXISTING);
				}
				Files.writeString(ACCOUNT_MODEL, thin ? "slim" : "wide");
				Files.move(temp, ACCOUNT, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException | RuntimeException ignored) {
			}
		}, "marti15150-skin");
		thread.setDaemon(true);
		thread.start();
	}

	private static InputStream open(String url) throws IOException {
		URLConnection connection = URI.create(url).toURL().openConnection();
		connection.setConnectTimeout(5000);
		connection.setReadTimeout(5000);
		return connection.getInputStream();
	}
}
