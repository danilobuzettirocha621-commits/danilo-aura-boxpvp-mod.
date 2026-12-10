package com.boxpvp.viewmodel.mixin;

import com.boxpvp.viewmodel.ViewmodelConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

	/** Quando a mira customizada esta ligada, a mira do jogo nao e desenhada. */
	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
	private void boxpvp$hideVanillaCrosshair(DrawContext context, CallbackInfo ci) {
		if (ViewmodelConfig.get().customCrosshair) {
			ci.cancel();
		}
	}
}
