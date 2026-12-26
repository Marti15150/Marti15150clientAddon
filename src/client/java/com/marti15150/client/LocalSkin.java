package com.marti15150.client;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class LocalSkin {
	private static final Path DIR = FabricLoader.getInstance().getGameDir().resolve("marti15150-client/skins");
	private static final Identifier ID = Identifier.fromNamespaceAndPath("marti15150-launcher", "skin");

	private static ClientAsset.Texture texture;
	private static PlayerModelType model = PlayerModelType.WIDE;
	private static long nextCheck;
	private static long lastModified;

	private LocalSkin() {
	}

	public static PlayerSkin apply(PlayerSkin original) {
		reload();
		if (texture == null) {
			return original;
		}
		return new PlayerSkin(texture, original.cape(), original.elytra(), model, original.secure());
	}

	private static void reload() {
		long now = System.currentTimeMillis();
		if (now < nextCheck) {
			return;
		}
		nextCheck = now + 1000;

		Path png = DIR.resolve("skin.png");
		if (!Files.exists(png)) {
			texture = null;
			lastModified = 0;
			return;
		}
		model = readModel();

		try {
			long modified = Files.getLastModifiedTime(png).toMillis();
			if (modified == lastModified) {
				return;
			}
			lastModified = modified;
			try (InputStream in = Files.newInputStream(png)) {
				NativeImage image = NativeImage.read(in);
				if (image.getWidth() != 64 || image.getHeight() != 64) {
					image.close();
					texture = null;
					return;
				}

				TextureResources resources = TextureResources.from2dImage(() -> "marti15150 skin", image);
				Minecraft.getInstance().getTextureManager().registerProvider(
						ID,
						new ExternalTextureProvider(resources)
				);
				texture = new ClientAsset.ResourceTexture(ID, ID);
			}
		} catch (IOException e) {
			texture = null;
		}
	}

	private static PlayerModelType readModel() {
		try {
			String value = JsonParser.parseString(Files.readString(DIR.resolve("skin.json")))
					.getAsJsonObject().get("model").getAsString();
			return value.equals("slim") ? PlayerModelType.SLIM : PlayerModelType.WIDE;
		} catch (IOException | RuntimeException e) {
			return PlayerModelType.WIDE;
		}
	}
}
