package com.universalclient.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.universalclient.core.Module;
import com.universalclient.core.Modules;
import com.universalclient.ui.ClickGui;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void vesper$onKey(long handle, int action, KeyEvent event, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (action != InputConstants.PRESS || mc.player == null || mc.gui.screen() != null) return;
		if (event.key() == InputConstants.KEY_RSHIFT) {
			mc.gui.setScreen(new ClickGui());
			ci.cancel();
			return;
		}
		for (Module m : Modules.ALL) {
			if (m.key == event.key()) m.toggle();
		}
	}
}
