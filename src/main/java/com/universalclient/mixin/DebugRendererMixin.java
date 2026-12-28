package com.universalclient.mixin;

import com.universalclient.core.Modules;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla collects its world gizmos here each frame, so ours are added at the same point. */
@Mixin(DebugRenderer.class)
public class DebugRendererMixin {
	@Inject(method = "emitGizmos", at = @At("HEAD"))
	private void vesper$draw(CallbackInfo ci) {
		Modules.render();
	}
}
