package com.boxpvp.viewmodel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

import java.util.List;
import java.util.Locale;

/** Todos os elementos de HUD: info, armadura, pocoes, alvo, teclas e mira customizada. */
public final class Hud {

	/** Ultimo inimigo que voce bateu (usado no HUD de alvo). */
	public static LivingEntity lastTarget;
	public static long lastHitTime;

	private Hud() {
	}

	public static void render(DrawContext ctx, float tickDelta) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null || mc.options.hudHidden) {
			return;
		}
		ViewmodelConfig c = ViewmodelConfig.get();
		TextRenderer tr = mc.textRenderer;
		int width = mc.getWindow().getScaledWidth();
		int height = mc.getWindow().getScaledHeight();
		int accent = Palette.accent();

		int y = 4;
		if (!mc.options.debugEnabled) {
			if (c.showCps) {
				ctx.drawTextWithShadow(tr, "CPS: " + Cps.left() + " | " + Cps.right(), 4, y, accent);
				y += 10;
			}
			if (c.showFps) {
				ctx.drawTextWithShadow(tr, "FPS: " + mc.getCurrentFps(), 4, y, accent);
				y += 10;
			}
			if (c.showPing) {
				ctx.drawTextWithShadow(tr, "Ping: " + ping(mc) + " ms", 4, y, accent);
				y += 10;
			}
			if (c.potionHud) {
				renderPotions(ctx, mc, tr, y + 4);
			}
		}
		if (c.armorHud) {
			renderArmor(ctx, mc, tr, width, height);
		}
		if (c.targetHud) {
			renderTarget(ctx, mc, tr, width, height);
		}
		if (c.keystrokes) {
			renderKeystrokes(ctx, mc, tr, height, accent);
		}
		if (c.customCrosshair && mc.options.getPerspective().isFirstPerson()) {
			renderCrosshair(ctx, width, height, c);
		}
	}

	private static int ping(MinecraftClient mc) {
		if (mc.getNetworkHandler() == null || mc.player == null) {
			return 0;
		}
		PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
		return entry == null ? 0 : entry.getLatency();
	}

	// ------------------------------------------------------------------
	// Pocoes
	// ------------------------------------------------------------------
	private static void renderPotions(DrawContext ctx, MinecraftClient mc, TextRenderer tr, int startY) {
		int y = startY;
		for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
			String name = effect.getEffectType().getName().getString();
			String level = " " + (effect.getAmplifier() + 1);
			String time;
			if (effect.getDuration() < 0) {
				time = "**:**";
			} else {
				int seconds = effect.getDuration() / 20;
				time = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
			}
			int color = effect.getEffectType().getColor();
			ctx.drawTextWithShadow(tr, name + level + "  " + time, 4, y, color);
			y += 10;
		}
	}

	// ------------------------------------------------------------------
	// Armadura com durabilidade
	// ------------------------------------------------------------------
	private static void renderArmor(DrawContext ctx, MinecraftClient mc, TextRenderer tr, int width, int height) {
		int x = width - 22;
		int y = height / 2 - 36;
		// armor: 0 = botas ... 3 = capacete -> desenha do capacete pra baixo
		for (int i = 3; i >= 0; i--) {
			ItemStack stack = mc.player.getInventory().armor.get(i);
			if (!stack.isEmpty()) {
				ctx.drawItem(stack, x, y);
				ctx.drawItemInSlot(tr, stack, x, y);
				if (stack.isDamageable()) {
					int left = stack.getMaxDamage() - stack.getDamage();
					float percent = left / (float) stack.getMaxDamage();
					int color = percent > 0.6f ? 0x55FF55 : percent > 0.3f ? 0xFFFF55 : 0xFF5555;
					String text = String.valueOf(left);
					ctx.drawTextWithShadow(tr, text, x - tr.getWidth(text) - 3, y + 4, color);
				}
			}
			y += 18;
		}
	}

	// ------------------------------------------------------------------
	// Alvo: vida do inimigo na mira (ou do ultimo que voce bateu)
	// ------------------------------------------------------------------
	private static void renderTarget(DrawContext ctx, MinecraftClient mc, TextRenderer tr, int width, int height) {
		LivingEntity target = null;
		if (mc.targetedEntity instanceof LivingEntity living) {
			target = living;
		} else if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastHitTime < 4000L) {
			target = lastTarget;
		}
		if (target == null) {
			return;
		}

		float health = target.getHealth();
		float max = Math.max(1f, target.getMaxHealth());
		float percent = MathHelper.clamp(health / max, 0f, 1f);
		int color = percent > 0.6f ? 0x55FF55 : percent > 0.3f ? 0xFFFF55 : 0xFF5555;

		int boxWidth = 120;
		int x = width / 2 - boxWidth / 2;
		int y = height / 2 + 26;

		ctx.fill(x - 4, y - 4, x + boxWidth + 4, y + 34, 0x90000000);
		ctx.drawCenteredTextWithShadow(tr, target.getDisplayName(), width / 2, y, 0xFFFFFF);
		ctx.fill(x, y + 12, x + boxWidth, y + 18, 0xFF333333);
		ctx.fill(x, y + 12, x + (int) (boxWidth * percent), y + 18, 0xFF000000 | color);

		String text = "♥ " + fmt(health) + " / " + fmt(max);
		float absorption = target.getAbsorptionAmount();
		if (absorption > 0f) {
			text += "  +" + fmt(absorption);
		}
		ctx.drawCenteredTextWithShadow(tr, text, width / 2, y + 21, color);
	}

	private static String fmt(float value) {
		if (Math.abs(value - Math.round(value)) < 0.05f) {
			return String.valueOf(Math.round(value));
		}
		return String.format(Locale.ROOT, "%.1f", value);
	}

	// ------------------------------------------------------------------
	// Teclas (WASD + mouse com CPS)
	// ------------------------------------------------------------------
	private static void renderKeystrokes(DrawContext ctx, MinecraftClient mc, TextRenderer tr, int height, int accent) {
		int x = 8;
		int y = height / 2 - 30;
		key(ctx, tr, x + 22, y, 20, 20, "W", mc.options.forwardKey.isPressed(), accent);
		key(ctx, tr, x, y + 22, 20, 20, "A", mc.options.leftKey.isPressed(), accent);
		key(ctx, tr, x + 22, y + 22, 20, 20, "S", mc.options.backKey.isPressed(), accent);
		key(ctx, tr, x + 44, y + 22, 20, 20, "D", mc.options.rightKey.isPressed(), accent);
		key(ctx, tr, x, y + 44, 31, 20, "L " + Cps.left(), mc.options.attackKey.isPressed(), accent);
		key(ctx, tr, x + 33, y + 44, 31, 20, "R " + Cps.right(), mc.options.useKey.isPressed(), accent);
		key(ctx, tr, x, y + 66, 64, 14, "SPACE", mc.options.jumpKey.isPressed(), accent);
	}

	private static void key(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label, boolean down,
							int accent) {
		ctx.fill(x, y, x + w, y + h, down ? 0xB0FFFFFF : 0x80000000);
		int textColor = down ? 0x000000 : accent;
		ctx.drawCenteredTextWithShadow(tr, label, x + w / 2, y + (h - 8) / 2, textColor);
	}

	// ------------------------------------------------------------------
	// Mira customizada
	// ------------------------------------------------------------------
	private static void renderCrosshair(DrawContext ctx, int width, int height, ViewmodelConfig c) {
		int cx = width / 2;
		int cy = height / 2;
		int s = Math.max(1, Math.round(c.crosshairSize));
		int col = 0xFF000000 | Palette.color(c.crosshairColor);

		switch (Math.floorMod(c.crosshairStyle, 4)) {
			case 0 -> {
				int gap = 2;
				ctx.fill(cx - 1, cy - gap - s, cx + 1, cy - gap, col);
				ctx.fill(cx - 1, cy + gap, cx + 1, cy + gap + s, col);
				ctx.fill(cx - gap - s, cy - 1, cx - gap, cy + 1, col);
				ctx.fill(cx + gap, cy - 1, cx + gap + s, cy + 1, col);
			}
			case 1 -> ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, col);
			case 2 -> {
				ctx.fill(cx - s, cy - 1, cx + s, cy + 1, col);
				ctx.fill(cx - 1, cy - s, cx + 1, cy + s, col);
			}
			default -> {
				ctx.fill(cx - s, cy - s, cx + s, cy - s + 1, col);
				ctx.fill(cx - s, cy + s - 1, cx + s, cy + s, col);
				ctx.fill(cx - s, cy - s, cx - s + 1, cy + s, col);
				ctx.fill(cx + s - 1, cy - s, cx + s, cy + s, col);
			}
		}
	}
}
