package com.boxpvp.viewmodel.mixin;

import com.boxpvp.viewmodel.ViewmodelConfig;
import com.boxpvp.viewmodel.ViewmodelMod;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

	/** Zoom: segurando a tecla (padrao C) o FOV diminui. */
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
	private void boxpvp$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
		KeyBinding key = ViewmodelMod.zoomKey;
		float zoom = ViewmodelConfig.get().zoom;
		if (key != null && key.isPressed() && zoom > 1f) {
			cir.setReturnValue(cir.getReturnValue() / zoom);
		}
	}
}
