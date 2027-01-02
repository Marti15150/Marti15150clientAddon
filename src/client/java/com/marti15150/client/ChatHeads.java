package com.marti15150.client;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.UUID;

public final class ChatHeads {
	private ChatHeads() {
	}

	public static void register() {
		ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> overlay ? message : byName(message));
	}

	public static Component byName(Component message) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!Module.CHATHEADS.enabled() || minecraft.getConnection() == null) {
			return message;
		}
		String text = message.getString();
		PlayerInfo first = null;
		int best = Integer.MAX_VALUE;
		for (PlayerInfo info : minecraft.getConnection().getOnlinePlayers()) {
			String name = info.getProfile().name();
			if (name.length() < 3) {
				continue;
			}
			int at = text.indexOf(name);
			while (at >= 0 && (part(text, at - 1) || part(text, at + name.length()))) {
				at = text.indexOf(name, at + 1);
			}
			if (at >= 0 && at < best) {
				best = at;
				first = info;
			}
		}
		return first == null ? message : withHead(first, message);
	}

	public static Component withSender(UUID sender, Component name) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!Module.CHATHEADS.enabled() || minecraft.getConnection() == null) {
			return name;
		}
		PlayerInfo info = minecraft.getConnection().getPlayerInfo(sender);
		return info == null ? name : withHead(info, name);
	}

	private static boolean part(String text, int index) {
		if (index < 0 || index >= text.length()) {
			return false;
		}
		char c = text.charAt(index);
		return Character.isLetterOrDigit(c) || c == '_';
	}

	private static Component withHead(PlayerInfo info, Component message) {
		return Component.empty()
				.append(Component.object(new PlayerSprite(ResolvableProfile.createResolved(info.getProfile()), true)))
				.append(" ")
				.append(message);
	}
}
