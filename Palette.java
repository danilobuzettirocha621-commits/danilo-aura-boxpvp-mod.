package com.boxpvp.viewmodel;

import net.minecraft.util.math.MathHelper;

/** Cores usadas nos menus, HUD e hitbox. */
public final class Palette {

	public static final String[] NAMES = {
			"Vermelho", "Laranja", "Amarelo", "Verde", "Ciano", "Azul", "Roxo", "Rosa", "Branco"
	};

	public static final int[] COLORS = {
			0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5555FF, 0xB05CFF, 0xFF55FF, 0xFFFFFF
	};

	private Palette() {
	}

	/** Cor RGB (sem alpha) pelo indice. */
	public static int color(int index) {
		return COLORS[Math.floorMod(index, COLORS.length)];
	}

	public static int rainbow() {
		float hue = (System.currentTimeMillis() % 4000L) / 4000f;
		return MathHelper.hsvToRgb(hue, 0.7f, 1f);
	}

	/** Cor de destaque do HUD (respeita a opcao arco-iris). */
	public static int accent() {
		ViewmodelConfig c = ViewmodelConfig.get();
		return c.rainbow ? rainbow() : color(c.accentColor);
	}
}
