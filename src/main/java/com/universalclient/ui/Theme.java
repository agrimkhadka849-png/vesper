package com.universalclient.ui;

/** Change the colours of the whole client here. Format is 0xAARRGGBB. */
public final class Theme {
	public static final int PANEL = 0xE0121019;
	public static final int ROW_HOVER = 0x30FFFFFF;
	public static final int SETTING_BG = 0xE01B1826;
	public static final int TEXT = 0xFFECE8F5;
	public static final int MUTED = 0xFF8B849C;
	private static final int FROM = 0xB28DFF; // lavender
	private static final int TO = 0xFF8AC1;   // pink

	/** Slowly moving lavender-to-pink gradient. */
	public static int accent(int offset) {
		double t = (Math.sin(System.currentTimeMillis() / 900.0 + offset * 0.45) + 1) / 2;
		int r = mix(FROM >> 16 & 0xFF, TO >> 16 & 0xFF, t);
		int g = mix(FROM >> 8 & 0xFF, TO >> 8 & 0xFF, t);
		int b = mix(FROM & 0xFF, TO & 0xFF, t);
		return 0xFF000000 | r << 16 | g << 8 | b;
	}

	private static int mix(int a, int b, double t) {
		return (int) (a + (b - a) * t);
	}
}
