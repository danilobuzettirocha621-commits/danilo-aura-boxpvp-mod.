package com.boxpvp.viewmodel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ViewmodelMod implements ClientModInitializer {

	public static final String MOD_ID = "boxpvpviewmodel";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static KeyBinding openMenuKey;
	public static KeyBinding zoomKey;

	@Override
	public void onInitializeClient() {
		ViewmodelConfig.load();

		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.boxpvpviewmodel.open",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_RIGHT_SHIFT,
				"category.boxpvpviewmodel"
		));

		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.boxpvpviewmodel.zoom",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_C,
				"category.boxpvpviewmodel"
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(Menus.main());
				}
			}

			// Hora fixa (so no seu cliente)
			ViewmodelConfig cfg = ViewmodelConfig.get();
			if (cfg.fixedTime && client.world != null) {
				client.world.setTimeOfDay((long) cfg.timeOfDay);
			}
		});

		HudRenderCallback.EVENT.register(Hud::render);

		WorldRenderEvents.AFTER_ENTITIES.register(WorldVisuals::render);

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (world.isClient() && entity instanceof LivingEntity living) {
				Hud.lastTarget = living;
				Hud.lastHitTime = System.currentTimeMillis();

				ViewmodelConfig cfg = ViewmodelConfig.get();
				if (cfg.critParticles) {
					player.addCritParticles(entity);
				}
				if (cfg.sharpParticles) {
					player.addEnchantedHitParticles(entity);
				}
			}
			return ActionResult.PASS;
		});
	}
}
