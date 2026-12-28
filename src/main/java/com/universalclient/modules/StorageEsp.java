package com.universalclient.modules;

import com.universalclient.core.Draw;
import com.universalclient.core.Setting;
import net.minecraft.world.level.block.entity.*;

public class StorageEsp extends ChunkBlockEntities {
	private final Setting chests = add(Setting.bool("Chests", true));
	private final Setting shulkers = add(Setting.bool("Shulkers", true));
	private final Setting enderChests = add(Setting.bool("Ender chests", true));
	private final Setting other = add(Setting.bool("Furnaces etc", false));

	public StorageEsp() {
		super("Storage ESP");
	}

	@Override
	public void onRender() {
		forEach(be -> {
			int color = colorFor(be);
			if (color != 0) Draw.block(be.getBlockPos(), color);
		});
	}

	private int colorFor(BlockEntity be) {
		if (be instanceof ShulkerBoxBlockEntity) return shulkers.on() ? 0xFFD77BFF : 0;
		if (be instanceof EnderChestBlockEntity) return enderChests.on() ? 0xFF7C4DFF : 0;
		if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) return chests.on() ? 0xFFFFB454 : 0;
		if (be instanceof HopperBlockEntity || be instanceof AbstractFurnaceBlockEntity || be instanceof DispenserBlockEntity) {
			return other.on() ? 0xFF9AA5B1 : 0;
		}
		return 0;
	}
}
