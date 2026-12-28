package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Module;
import com.universalclient.core.Setting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Attacks what your crosshair is on once the attack cooldown is full. */
public class TriggerBot extends Module {
	private final Setting playersOnly = add(Setting.bool("Players only", true));

	public TriggerBot() {
		super("Trigger Bot", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (mc().gui.screen() != null || mc().player.isUsingItem()) return;
		if (!(mc().hitResult instanceof EntityHitResult hit)) return;
		if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
		if (playersOnly.on() && !(target instanceof Player)) return;
		if (mc().player.getAttackStrengthScale(0.5f) < 1) return;
		mc().gameMode.attack(mc().player, target);
		mc().player.swing(InteractionHand.MAIN_HAND, mc().player.getMainHandItem().getAttackAnimation(), false);
	}
}
