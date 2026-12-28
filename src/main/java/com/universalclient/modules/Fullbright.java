package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Module;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Client-side night vision. */
public class Fullbright extends Module {
	public Fullbright() {
		super("Fullbright", Category.VISUAL);
	}

	@Override
	public void onTick() {
		if (!mc().player.hasEffect(MobEffects.NIGHT_VISION)) {
			mc().player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false), null);
		}
	}

	@Override
	public void onDisable() {
		mc().player.removeEffect(MobEffects.NIGHT_VISION);
	}
}
