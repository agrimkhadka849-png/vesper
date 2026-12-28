package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Draw;
import com.universalclient.core.Module;
import com.universalclient.core.Setting;
import com.universalclient.ui.Hud;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Scores each loaded chunk by blocks and containers that players usually leave behind. */
public class BaseFinder extends Module {
	private final Setting threshold = add(Setting.slider("Min score", 12, 3, 60, 1));
	private final Map<Long, Hit> scores = new HashMap<>();

	private Object lastLevel;

	private record Hit(int x, int z, int score) {}

	// Villages and other structures can contain some of these, so the score has a threshold.
	private Set<Block> strong;

	public BaseFinder() {
		super("Base Finder", Category.BASE);
	}

	@Override
	public void onChunkLoad(LevelChunk chunk) {
		if (strong == null) {
			strong = Set.of(Blocks.ENCHANTING_TABLE, Blocks.ANVIL, Blocks.BEACON, Blocks.ENDER_CHEST,
				Blocks.DIAMOND_BLOCK, Blocks.EMERALD_BLOCK, Blocks.NETHERITE_BLOCK, Blocks.RESPAWN_ANCHOR,
				Blocks.HOPPER, Blocks.OBSERVER, Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.REDSTONE_WIRE);
		}

		int score = chunk.getBlockEntities().size();
		LevelChunkSection[] sections = chunk.getSections();
		for (LevelChunkSection section : sections) {
			if (section.hasOnlyAir()) continue;
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						if (strong.contains(section.getBlockState(x, y, z).getBlock())) score += 3;
					}
				}
			}
		}

		// Results belong to one world or dimension, so drop them when it changes.
		if (lastLevel != chunk.getLevel()) {
			scores.clear();
			lastLevel = chunk.getLevel();
		}

		ChunkPos pos = chunk.getPos();
		long key = ChunkPos.pack(pos.x(), pos.z());
		if (score < 3) {
			scores.remove(key);
			return;
		}
		Hit old = scores.put(key, new Hit(pos.x(), pos.z(), score));
		if (enabled && score >= threshold.value && (old == null || old.score() < threshold.value)) {
			Hud.notify("Possible base near " + (pos.x() * 16 + 8) + ", " + (pos.z() * 16 + 8) + " (score " + score + ")");
		}
	}

	@Override
	public void onRender() {
		double y = mc().player.getY() - 1;
		// Keeps results after chunks unload, so you can fly back to them.
		for (Hit h : scores.values()) {
			if (h.score() < threshold.value) continue;
			double x = h.x() * 16, z = h.z() * 16;
			Draw.box(new AABB(x, y, z, x + 16, y + 0.1, z + 16), 0xFFFF5C8A);
		}
	}
}
