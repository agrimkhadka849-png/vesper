package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Draw;
import com.universalclient.core.Module;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Tracers extends Module {
	public Tracers() {
		super("Tracers", Category.VISUAL);
	}

	@Override
	public void onRender() {
		float pt = mc().getDeltaTracker().getGameTimeDeltaPartialTick(true);
		// Start just in front of the camera so the line is visible.
		Vec3 start = mc().gameRenderer.mainCamera().position().add(mc().player.getViewVector(pt));
		for (Entity e : mc().level.entitiesForRendering()) {
			if (e instanceof Player && e != mc().player) {
				Draw.line(start, e.getPosition(pt).add(0, e.getBbHeight() / 2, 0), 0xFF8DD8FF);
			}
		}
	}
}
