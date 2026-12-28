package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Module;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;

/** Keeps a totem of undying in your off hand. */
public class AutoTotem extends Module {
	public AutoTotem() {
		super("Auto Totem", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (mc().player.containerMenu != mc().player.inventoryMenu) return;
		if (mc().player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
		for (int i = 0; i < 36; i++) {
			if (!mc().player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) continue;
			int slot = i < 9 ? 36 + i : i;
			// Button 40 swaps with the off hand.
			mc().gameMode.handleContainerInput(mc().player.inventoryMenu.containerId, slot, 40, ContainerInput.SWAP, mc().player);
			return;
		}
	}
}
