package com.universalclient.modules;

import com.universalclient.core.Draw;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;

public class SpawnerFinder extends ChunkBlockEntities {
	public SpawnerFinder() {
		super("Spawner Finder");
	}

	@Override
	public void onRender() {
		forEach(be -> {
			if (be instanceof SpawnerBlockEntity || be instanceof TrialSpawnerBlockEntity) {
				Draw.block(be.getBlockPos(), 0xFF4DFFB8);
			}
		});
	}
}
