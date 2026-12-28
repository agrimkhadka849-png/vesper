package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Module;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/** Base for modules that look at chests, spawners and other block entities in loaded chunks. */
abstract class ChunkBlockEntities extends Module {
	private final Set<LevelChunk> chunks = new HashSet<>();

	ChunkBlockEntities(String name) {
		super(name, Category.BASE);
	}

	@Override
	public void onChunkLoad(LevelChunk chunk) {
		chunks.add(chunk);
	}

	@Override
	public void onChunkUnload(LevelChunk chunk) {
		chunks.remove(chunk);
	}

	protected void forEach(Consumer<BlockEntity> action) {
		for (LevelChunk chunk : chunks) {
			if (chunk.getLevel() != mc().level) continue;
			chunk.getBlockEntities().values().forEach(action);
		}
	}
}
