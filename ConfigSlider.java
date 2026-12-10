package com.boxpvp.viewmodel;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.Locale;
import java.util.function.Consumer;

/** Slider com valor real (float) entre min e max. */
public class ConfigSlider extends SliderWidget {

	private final String label;
	private final float min;
	private final float max;
	private final int decimals;
	private final Consumer<Float> setter;

	public ConfigSlider(int x, int y, int width, int height, String label, float min, float max, int decimals,
						float current, Consumer<Float> setter) {
		super(x, y, width, height, Text.empty(), (MathHelper.clamp(current, min, max) - min) / (max - min));
		this.label = label;
		this.min = min;
		this.max = max;
		this.decimals = decimals;
		this.setter = setter;
		updateMessage();
	}

	private float realValue() {
		return (float) (min + (max - min) * this.value);
	}

	@Override
	protected void updateMessage() {
		setMessage(Text.literal(label + ": " + String.format(Locale.ROOT, "%." + decimals + "f", realValue())));
	}

	@Override
	protected void applyValue() {
		float factor = (float) Math.pow(10, decimals);
		setter.accept(Math.round(realValue() * factor) / factor);
	}
}
