package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Draw;
import com.universalclient.core.Module;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class PlayerEsp extends Module {
	public PlayerEsp() {
		super("Player ESP", Category.VISUAL);
	}

	@Override
	public void onRender() {
		for (Entity e : mc().level.entitiesForRendering()) {
			if (e instanceof Player && e != mc().player) Draw.box(e.getBoundingBox(), 0xFFB28DFF);
		}
	}
}
