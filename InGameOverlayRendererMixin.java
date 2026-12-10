package com.boxpvp.viewmodel.mixin;

import com.boxpvp.viewmodel.ViewmodelConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {

	/** Esconde o fogo que cobre a tela quando voce esta pegando fogo. */
	@Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true, require = 0)
	private static void boxpvp$noFire(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
		if (ViewmodelConfig.get().noFire) {
			ci.cancel();
		}
	}
}
