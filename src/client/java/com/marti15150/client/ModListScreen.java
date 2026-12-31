package com.marti15150.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ModListScreen extends Screen {
	private final Screen parent;
	private List<String> mods;
	private int page;

	public ModListScreen(Screen parent) {
		super(Component.literal("Mods"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		mods = FabricLoader.getInstance().getAllMods().stream()
				.filter(mod -> mod.getContainingMod().isEmpty())
				.map(mod -> mod.getMetadata().getName() + " " + mod.getMetadata().getVersion().getFriendlyString())
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList();
		addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
				.bounds(width / 2 - 100, height - 28, 98, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Next page"), b -> page++)
				.bounds(width / 2 + 2, height - 28, 98, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		int perPage = Math.max(1, (height - 70) / 12);
		int start = page * perPage;
		if (start >= mods.size()) {
			page = 0;
			start = 0;
		}
		for (int i = start; i < Math.min(mods.size(), start + perPage); i++) {
			graphics.text(font, mods.get(i), width / 2 - 120, 30 + (i - start) * 12, 0xFFFFFFFF, true);
		}
		graphics.text(font, "Mods: " + mods.size(), width / 2 - 120, 12, 0xFFFFFFFF, true);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
