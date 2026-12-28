package com.universalclient.core;

/** A slider or an on/off switch shown under a module in the menu. */
public class Setting {
	public final String name;
	public final double min, max, step;
	public final boolean toggle;
	public double value;

	private Setting(String name, double value, double min, double max, double step, boolean toggle) {
		this.name = name;
		this.value = value;
		this.min = min;
		this.max = max;
		this.step = step;
		this.toggle = toggle;
	}

	public static Setting slider(String name, double value, double min, double max, double step) {
		return new Setting(name, value, min, max, step, false);
	}

	public static Setting bool(String name, boolean value) {
		return new Setting(name, value ? 1 : 0, 0, 1, 1, true);
	}

	public boolean on() {
		return value > 0.5;
	}

	public void set(double v) {
		double snapped = Math.round(v / step) * step;
		value = Math.max(min, Math.min(max, snapped));
	}
}
