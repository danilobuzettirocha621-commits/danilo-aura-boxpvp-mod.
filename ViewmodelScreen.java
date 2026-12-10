package com.boxpvp.viewmodel;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Menu do viewmodel. O fundo fica transparente pra voce ver a mao mudando em tempo real.
 */
public class ViewmodelScreen extends Screen {

	private static final int WIDTH = 160;
	private static final int HEIGHT = 20;
	private static final int GAP = 2;
	private static final Text BACKGROUND_TEXT = Text.literal("Danilo Rei");

	private final Screen parent;
	private boolean editingMainHand = true;
	private final List<ValueSlider> sliders = new ArrayList<>();

	public ViewmodelScreen(Screen parent) {
		super(Text.literal("Danilo Aura BoxPvP Mod"));
		this.parent = parent;
	}

	private ViewmodelConfig.HandConfig hand() {
		ViewmodelConfig cfg = ViewmodelConfig.get();
		return editingMainHand ? cfg.mainHand : cfg.offHand;
	}

	@Override
	protected void init() {
		sliders.clear();
		ViewmodelConfig cfg = ViewmodelConfig.get();
		ViewmodelConfig.HandConfig h = hand();

		int x = 10;
		int y = 28;
		int step = HEIGHT + GAP;

		addDrawableChild(ButtonWidget.builder(
				Text.literal("Viewmodel: " + (cfg.enabled ? "LIGADO" : "DESLIGADO")),
				button -> {
					cfg.enabled = !cfg.enabled;
					button.setMessage(Text.literal("Viewmodel: " + (cfg.enabled ? "LIGADO" : "DESLIGADO")));
				}
		).dimensions(x, y, WIDTH, HEIGHT).build());
		y += step;

		addDrawableChild(ButtonWidget.builder(
				Text.literal("Editando: " + (editingMainHand ? "Mão principal" : "Mão secundária")),
				button -> {
					editingMainHand = !editingMainHand;
					clearChildren();
					init();
				}
		).dimensions(x, y, WIDTH, HEIGHT).build());
		y += step + 4;

		addSlider(x, y, "Posição X", -2f, 2f, () -> h.x, v -> h.x = v);
		y += step;
		addSlider(x, y, "Posição Y", -2f, 2f, () -> h.y, v -> h.y = v);
		y += step;
		addSlider(x, y, "Posição Z", -2f, 2f, () -> h.z, v -> h.z = v);
		y += step;
		addSlider(x, y, "Rotação X", -180f, 180f, () -> h.rotX, v -> h.rotX = v);
		y += step;
		addSlider(x, y, "Rotação Y", -180f, 180f, () -> h.rotY, v -> h.rotY = v);
		y += step;
		addSlider(x, y, "Rotação Z", -180f, 180f, () -> h.rotZ, v -> h.rotZ = v);
		y += step;
		addSlider(x, y, "Tamanho", 0.1f, 2f, () -> h.scale, v -> h.scale = v);
		y += step + 4;

		addDrawableChild(ButtonWidget.builder(Text.literal("Resetar esta mão"), button -> {
			h.reset();
			clearChildren();
			init();
		}).dimensions(x, y, WIDTH, HEIGHT).build());
		y += step;

		addDrawableChild(ButtonWidget.builder(Text.literal("Voltar"), button -> close())
				.dimensions(x, y, WIDTH, HEIGHT).build());
	}

	private void addSlider(int x, int y, String label, float min, float max, Supplier<Float> getter, Consumer<Float> setter) {
		ValueSlider slider = new ValueSlider(x, y, WIDTH, HEIGHT, label, min, max, getter.get(), setter);
		sliders.add(slider);
		addDrawableChild(slider);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		// Sem renderBackground de proposito: o jogo continua visivel atras do menu.

		// Texto grande e translucido de fundo (desenhado antes dos botoes, entao fica atras deles)
		float bgScale = 5f;
		context.getMatrices().push();
		context.getMatrices().translate(this.width / 2f, this.height / 2f - 20f, 0f);
		context.getMatrices().scale(bgScale, bgScale, 1f);
		context.drawCenteredTextWithShadow(textRenderer, BACKGROUND_TEXT, 0, 0, 0x60FFFFFF);
		context.getMatrices().pop();

		context.drawTextWithShadow(textRenderer, this.title, 10, 12, 0xFFFFFF);
		super.render(context, mouseX, mouseY, delta);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void close() {
		ViewmodelConfig.save();
		if (client != null) {
			client.setScreen(parent);
		}
	}

	/** Slider com valor real (float) entre min e max. */
	private static class ValueSlider extends SliderWidget {
		private final String label;
		private final float min;
		private final float max;
		private final Consumer<Float> setter;

		ValueSlider(int x, int y, int width, int height, String label, float min, float max, float current, Consumer<Float> setter) {
			super(x, y, width, height, Text.empty(), (MathHelper.clamp(current, min, max) - min) / (max - min));
			this.label = label;
			this.min = min;
			this.max = max;
			this.setter = setter;
			updateMessage();
		}

		private float realValue() {
			return (float) (min + (max - min) * this.value);
		}

		@Override
		protected void updateMessage() {
			setMessage(Text.literal(label + ": " + String.format(Locale.ROOT, "%.2f", realValue())));
		}

		@Override
		protected void applyValue() {
			// Arredonda em 0.01 pra ficar facil de ajustar e de ler no arquivo de config
			float v = Math.round(realValue() * 100f) / 100f;
			setter.accept(v);
		}
	}
}
