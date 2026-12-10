package com.boxpvp.viewmodel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Tela generica de configuracao: recebe uma lista de entradas (botoes, sliders...)
 * e distribui em colunas. Fundo transparente pra voce ver o jogo atras.
 */
public class ConfigScreen extends Screen {

	public interface Entry {
		ClickableWidget create(int x, int y, int w, int h, ConfigScreen self);
	}

	private static final Text WATERMARK = Text.literal("Danilo Rei");

	private final Screen parent;
	private final List<Entry> entries;

	public ConfigScreen(Screen parent, String title, List<Entry> entries) {
		super(Text.literal(title));
		this.parent = parent;
		this.entries = entries;
	}

	@Override
	protected void init() {
		final int w = 160;
		final int h = 20;
		final int step = 22;
		int rows = Math.max(1, (this.height - 30 - 34) / step);

		for (int i = 0; i < entries.size(); i++) {
			int col = i / rows;
			int row = i % rows;
			ClickableWidget widget = entries.get(i).create(10 + col * (w + 6), 30 + row * step, w, h, this);
			addDrawableChild(widget);
		}

		addDrawableChild(ButtonWidget.builder(Text.literal("Voltar"), button -> close())
				.dimensions(10, this.height - 26, w, h).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		// Sem renderBackground de proposito: o jogo continua visivel atras do menu.
		context.getMatrices().push();
		context.getMatrices().translate(this.width / 2f, this.height / 2f - 20f, 0f);
		context.getMatrices().scale(5f, 5f, 1f);
		context.drawCenteredTextWithShadow(textRenderer, WATERMARK, 0, 0, 0x60FFFFFF);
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

	// ------------------------------------------------------------------
	// Fabricas de entradas
	// ------------------------------------------------------------------

	private static Text onOff(String label, boolean on) {
		return Text.literal(label + ": ")
				.append(Text.literal(on ? "LIGADO" : "DESLIGADO").formatted(on ? Formatting.GREEN : Formatting.RED));
	}

	public static Entry toggle(String label, BooleanSupplier getter, Consumer<Boolean> setter) {
		return (x, y, w, h, self) -> ButtonWidget.builder(onOff(label, getter.getAsBoolean()), button -> {
			boolean value = !getter.getAsBoolean();
			setter.accept(value);
			button.setMessage(onOff(label, value));
		}).dimensions(x, y, w, h).build();
	}

	public static Entry cycle(String label, String[] names, IntSupplier getter, IntConsumer setter) {
		return (x, y, w, h, self) -> ButtonWidget.builder(
				Text.literal(label + ": " + names[Math.floorMod(getter.getAsInt(), names.length)]), button -> {
					int value = Math.floorMod(getter.getAsInt() + 1, names.length);
					setter.accept(value);
					button.setMessage(Text.literal(label + ": " + names[value]));
				}).dimensions(x, y, w, h).build();
	}

	public static Entry slider(String label, float min, float max, int decimals, Supplier<Float> getter,
							   Consumer<Float> setter) {
		return (x, y, w, h, self) -> new ConfigSlider(x, y, w, h, label, min, max, decimals, getter.get(), setter);
	}

	public static Entry nav(String label, Function<ConfigScreen, Screen> factory) {
		return (x, y, w, h, self) -> ButtonWidget.builder(Text.literal(label),
				button -> MinecraftClient.getInstance().setScreen(factory.apply(self))).dimensions(x, y, w, h).build();
	}
}
