package com.boxpvp.viewmodel;

import java.util.List;

import static com.boxpvp.viewmodel.ConfigScreen.cycle;
import static com.boxpvp.viewmodel.ConfigScreen.nav;
import static com.boxpvp.viewmodel.ConfigScreen.slider;
import static com.boxpvp.viewmodel.ConfigScreen.toggle;

/** Define o conteudo de cada menu. */
public final class Menus {

	private Menus() {
	}

	private static ViewmodelConfig c() {
		return ViewmodelConfig.get();
	}

	public static ConfigScreen main() {
		return new ConfigScreen(null, "Danilo Aura BoxPvP Mod", List.of(
				nav("Viewmodel (mão)", self -> new ViewmodelScreen(self)),
				toggle("Viewmodel", () -> c().enabled, v -> c().enabled = v),
				nav("Visual / Box PvP", self -> visual(self)),
				nav("HUD", self -> hud(self)),
				nav("Cosméticos", self -> cosmetics(self))
		));
	}

	private static ConfigScreen visual(ConfigScreen parent) {
		return new ConfigScreen(parent, "Visual / Box PvP", List.of(
				toggle("Vida na cabeça", () -> c().healthTag, v -> c().healthTag = v),
				toggle("Vida em mobs", () -> c().healthTagMobs, v -> c().healthTagMobs = v),
				toggle("Hitbox grossa", () -> c().hitboxEnabled, v -> c().hitboxEnabled = v),
				slider("Espessura hitbox", 1f, 12f, 1, () -> c().hitboxThickness, v -> c().hitboxThickness = v),
				cycle("Cor da hitbox", Palette.NAMES, () -> c().hitboxColor, v -> c().hitboxColor = v),
				toggle("Hitbox de tudo", () -> c().hitboxAll, v -> c().hitboxAll = v),
				toggle("Esconder fogo na tela", () -> c().noFire, v -> c().noFire = v),
				toggle("Partículas de crítico", () -> c().critParticles, v -> c().critParticles = v),
				toggle("Partículas encantadas", () -> c().sharpParticles, v -> c().sharpParticles = v)
		));
	}

	private static ConfigScreen hud(ConfigScreen parent) {
		return new ConfigScreen(parent, "HUD", List.of(
				toggle("CPS", () -> c().showCps, v -> c().showCps = v),
				toggle("FPS", () -> c().showFps, v -> c().showFps = v),
				toggle("Ping", () -> c().showPing, v -> c().showPing = v),
				toggle("Armadura", () -> c().armorHud, v -> c().armorHud = v),
				toggle("Poções", () -> c().potionHud, v -> c().potionHud = v),
				toggle("Alvo (vida do inimigo)", () -> c().targetHud, v -> c().targetHud = v),
				toggle("Teclas (WASD)", () -> c().keystrokes, v -> c().keystrokes = v),
				cycle("Cor do HUD", Palette.NAMES, () -> c().accentColor, v -> c().accentColor = v),
				toggle("HUD arco-íris", () -> c().rainbow, v -> c().rainbow = v)
		));
	}

	private static ConfigScreen cosmetics(ConfigScreen parent) {
		return new ConfigScreen(parent, "Cosméticos", List.of(
				toggle("Mira customizada", () -> c().customCrosshair, v -> c().customCrosshair = v),
				cycle("Estilo da mira", new String[]{"Cruz com espaço", "Ponto", "Cruz", "Quadrado"},
						() -> c().crosshairStyle, v -> c().crosshairStyle = v),
				cycle("Cor da mira", Palette.NAMES, () -> c().crosshairColor, v -> c().crosshairColor = v),
				slider("Tamanho da mira", 2f, 12f, 0, () -> c().crosshairSize, v -> c().crosshairSize = v),
				toggle("Hora fixa", () -> c().fixedTime, v -> c().fixedTime = v),
				slider("Hora (0 = amanhecer, 6000 = meio-dia)", 0f, 24000f, 0, () -> c().timeOfDay,
						v -> c().timeOfDay = v),
				slider("Zoom (tecla C)", 1.5f, 10f, 1, () -> c().zoom, v -> c().zoom = v)
		));
	}
}
