package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Module;

public class Sprint extends Module {
	public Sprint() {
		super("Auto Sprint", Category.UTILITY);
	}

	@Override
	public void onTick() {
		if (mc().options.keyUp.isDown() && !mc().player.horizontalCollision && !mc().player.isShiftKeyDown()) {
			mc().player.setSprinting(true);
		}
	}
}
