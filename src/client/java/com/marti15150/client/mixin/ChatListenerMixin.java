package com.marti15150.client.mixin;

import com.marti15150.client.ChatHeads;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.time.Instant;

@Mixin(ChatListener.class)
public class ChatListenerMixin {
	@ModifyVariable(method = "showMessageToPlayer", at = @At("HEAD"), argsOnly = true, require = 0)
	private ChatType.Bound marti15150$chatHead(ChatType.Bound value, ChatType.Bound bound, PlayerChatMessage message,
			Component content, GameProfile sender, boolean secureOnly, Instant time) {
		if (sender == null) {
			return value;
		}
		return new ChatType.Bound(value.chatType(), ChatHeads.withSender(sender.id(), value.name()), value.targetName());
	}

	@ModifyVariable(method = "handleDisguisedChatMessage", at = @At("HEAD"), argsOnly = true, require = 0)
	private Component marti15150$disguisedHead(Component content) {
		return ChatHeads.byName(content);
	}
}
