package com.universalclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.ArrayList;
import java.util.List;

public class Module {
	public final String name;
	public final Category category;
	public final List<Setting> settings = new ArrayList<>();
	public boolean enabled;
	public int key = -1;
	public String keyName = "";

	protected Module(String name, Category category) {
		this.name = name;
		this.category = category;
	}

	protected Setting add(Setting s) {
		settings.add(s);
		return s;
	}

	protected static Minecraft mc() {
		return Minecraft.getInstance();
	}

	public void toggle() {
		enabled = !enabled;
		if (mc().player == null) return;
		if (enabled) onEnable();
		else onDisable();
	}

	public void onEnable() {}
	public void onDisable() {}
	/** Called every client tick while enabled and in a world. */
	public void onTick() {}
	/** Called every frame while enabled and in a world. Draw world boxes here. */
	public void onRender() {}
	public void onChunkLoad(LevelChunk chunk) {}
	public void onChunkUnload(LevelChunk chunk) {}
}
