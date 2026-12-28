package com.universalclient;

import com.mojang.blaze3d.platform.InputConstants;
import com.universalclient.core.Config;
import com.universalclient.core.Modules;
import com.universalclient.ui.ClickGui;
import com.universalclient.ui.Hud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class UniversalClient implements ClientModInitializer {
	public static final String MOD_ID = "universal-client";
	public static final String NAME = "Vesper";
	public static KeyMapping openGui;

	@Override
	public void onInitializeClient() {
		openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.vesper.open_gui",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_RSHIFT,
			KeyMapping.Category.register(id("vesper"))
		));

		Modules.init();
		Config.load();

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (openGui.consumeClick()) {
				if (mc.player != null && mc.gui.screen() == null) mc.gui.setScreen(new ClickGui());
			}
			Modules.tick();
		});
		ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> Modules.chunkLoad(chunk));
		ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> Modules.chunkUnload(chunk));
		HudElementRegistry.addLast(id("hud"), Hud::render);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
