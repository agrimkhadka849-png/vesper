package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Module;
import com.universalclient.core.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Places end crystals near the closest enemy and breaks them. */
public class AutoCrystal extends Module {
	private final Setting range = add(Setting.slider("Range", 4.5, 2, 6, 0.1));
	private final Setting delay = add(Setting.slider("Delay ticks", 2, 0, 20, 1));
	private final Setting selfDist = add(Setting.slider("Min self dist", 3, 0, 6, 0.5));
	private final Setting place = add(Setting.bool("Place", true));
	private final Setting explode = add(Setting.bool("Break", true));
	private int cooldown;

	public AutoCrystal() {
		super("Auto Crystal", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (mc().gui.screen() != null || cooldown-- > 0) return;
		Player target = closestEnemy();
		if (target == null) return;

		if (explode.on() && breakCrystal(target)) cooldown = (int) delay.value;
		else if (place.on() && placeCrystal(target)) cooldown = (int) delay.value;
	}

	private Player closestEnemy() {
		Player best = null;
		for (Entity e : mc().level.entitiesForRendering()) {
			if (!(e instanceof Player p) || p == mc().player || !p.isAlive() || p.isSpectator()) continue;
			if (mc().player.distanceTo(p) > 10) continue;
			if (best == null || mc().player.distanceTo(p) < mc().player.distanceTo(best)) best = p;
		}
		return best;
	}

	private boolean breakCrystal(Player target) {
		for (Entity e : mc().level.entitiesForRendering()) {
			if (!(e instanceof EndCrystal) || !e.isAlive()) continue;
			if (mc().player.getEyePosition().distanceTo(e.position()) > range.value) continue;
			if (e.distanceTo(target) > 6 || e.distanceTo(mc().player) < selfDist.value) continue;
			mc().gameMode.attack(mc().player, e);
			swing(InteractionHand.MAIN_HAND);
			return true;
		}
		return false;
	}

	private boolean placeCrystal(Player target) {
		InteractionHand hand;
		if (mc().player.getOffhandItem().is(Items.END_CRYSTAL)) hand = InteractionHand.OFF_HAND;
		else if (mc().player.getMainHandItem().is(Items.END_CRYSTAL)) hand = InteractionHand.MAIN_HAND;
		else return false; // hold crystals in either hand

		BlockPos center = target.blockPosition();
		BlockPos best = null;
		double bestDist = 36;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, -3, -4), center.offset(4, 1, 4))) {
			BlockState state = mc().level.getBlockState(pos);
			if (!state.is(Blocks.OBSIDIAN) && !state.is(Blocks.BEDROCK)) continue;
			BlockPos above = pos.above();
			if (!mc().level.getBlockState(above).isAir()) continue;
			Vec3 crystal = Vec3.atBottomCenterOf(above);
			if (mc().player.getEyePosition().distanceTo(Vec3.atCenterOf(pos)) > range.value) continue;
			if (mc().player.position().distanceTo(crystal) < selfDist.value) continue;
			double d = target.position().distanceToSqr(crystal);
			if (d >= bestDist || occupied(new AABB(above).expandTowards(0, 1, 0))) continue;
			best = pos.immutable();
			bestDist = d;
		}
		if (best == null) return false;

		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(best).add(0, 0.5, 0), Direction.UP, best, false);
		mc().gameMode.useItemOn(mc().player, hand, hit);
		swing(hand);
		return true;
	}

	private boolean occupied(AABB box) {
		for (Entity e : mc().level.entitiesForRendering()) {
			if (e.getBoundingBox().intersects(box)) return true;
		}
		return false;
	}

	private void swing(InteractionHand hand) {
		mc().player.swing(hand, mc().player.getItemInHand(hand).getAttackAnimation(), false);
	}
}
