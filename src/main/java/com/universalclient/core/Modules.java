package com.universalclient.core;

import com.universalclient.modules.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.ArrayList;
import java.util.List;

public final class Modules {
	public static final List<Module> ALL = new ArrayList<>();
	public static Hitboxes hitboxes;

	public static void init() {
		ALL.add(new AutoCrystal());
		ALL.add(hitboxes = new Hitboxes());
		ALL.add(new AutoTotem());
		ALL.add(new TriggerBot());

		ALL.add(new BaseFinder());
		ALL.add(new StorageEsp());
		ALL.add(new SpawnerFinder());
		ALL.add(new HoleEsp());

		ALL.add(new PlayerEsp());
		ALL.add(new Tracers());
		ALL.add(new Fullbright());

		ALL.add(new Sprint());
	}

	private static boolean inWorld() {
		Minecraft mc = Minecraft.getInstance();
		return mc.player != null && mc.level != null && mc.gameMode != null;
	}

	public static void tick() {
		if (!inWorld()) return;
		for (Module m : ALL) if (m.enabled) m.onTick();
	}

	public static void render() {
		if (!inWorld()) return;
		for (Module m : ALL) if (m.enabled) m.onRender();
	}

	// Chunk events go to every module, so results are ready when you switch one on.
	public static void chunkLoad(LevelChunk chunk) {
		for (Module m : ALL) m.onChunkLoad(chunk);
	}

	public static void chunkUnload(LevelChunk chunk) {
		for (Module m : ALL) m.onChunkUnload(chunk);
	}
}
