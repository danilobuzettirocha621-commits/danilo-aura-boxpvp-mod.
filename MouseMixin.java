package com.boxpvp.viewmodel.mixin;

import com.boxpvp.viewmodel.Cps;
import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {

	@Inject(method = "onMouseButton", at = @At("HEAD"), require = 0)
	private void boxpvp$countClick(long window, int button, int action, int mods, CallbackInfo ci) {
		// action 1 = botao apertado
		if (action == 1 && MinecraftClient.getInstance().currentScreen == null) {
			Cps.click(button);
		}
	}
}
