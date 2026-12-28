package com.universalclient.mixin;

import com.universalclient.core.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "getPickRadius", at = @At("HEAD"), cancellable = true)
	private void vesper$hitbox(CallbackInfoReturnable<Float> cir) {
		if (Modules.hitboxes == null || !Modules.hitboxes.enabled) return;
		Entity self = (Entity) (Object) this;
		if (self == Minecraft.getInstance().player) return;
		if (Modules.hitboxes.playersOnly.on() && !(self instanceof Player)) return;
		cir.setReturnValue((float) Modules.hitboxes.expand.value);
	}
}
