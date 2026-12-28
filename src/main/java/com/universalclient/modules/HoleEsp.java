package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Draw;
import com.universalclient.core.Module;
import com.universalclient.core.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.util.ArrayList;
import java.util.List;

/** Marks one-block holes that protect you from crystals: green is bedrock, yellow has obsidian. */
public class HoleEsp extends Module {
	private final Setting radius = add(Setting.slider("Radius", 8, 3, 16, 1));
	private final List<Hole> holes = new ArrayList<>();
	private int timer;

	private record Hole(BlockPos pos, int color) {}

	public HoleEsp() {
		super("Hole ESP", Category.BASE);
	}

	@Override
	public void onTick() {
		if (timer-- > 0) return;
		timer = 10;
		holes.clear();
		int r = (int) radius.value;
		BlockPos me = mc().player.blockPosition();
		for (BlockPos pos : BlockPos.betweenClosed(me.offset(-r, -r, -r), me.offset(r, r, r))) {
			int color = check(pos);
			if (color != 0) holes.add(new Hole(pos.immutable(), color));
		}
	}

	private int check(BlockPos pos) {
		if (!mc().level.getBlockState(pos).isAir() || !mc().level.getBlockState(pos.above()).isAir()) return 0;
		boolean allBedrock = true;
		for (Direction dir : Direction.values()) {
			if (dir == Direction.UP) continue;
			BlockState s = mc().level.getBlockState(pos.relative(dir));
			if (s.is(Blocks.BEDROCK)) continue;
			if (!s.is(Blocks.OBSIDIAN)) return 0;
			allBedrock = false;
		}
		return allBedrock ? 0xFF55FF7F : 0xFFFFE066;
	}

	@Override
	public void onRender() {
		for (Hole h : holes) {
			BlockPos p = h.pos();
			Draw.box(new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 0.1, p.getZ() + 1), h.color());
		}
	}
}
