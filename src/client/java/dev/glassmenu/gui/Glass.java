package dev.glassmenu.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Drawing helpers for the "Liquid Glass" look: rounded translucent surfaces with a bright specular rim.
 * Minecraft has no rounded-rectangle primitive, so every shape is drawn as horizontal scanlines.
 */
public final class Glass {
	/** Global opacity multiplier, used for the open/close fade. */
	public static float alphaMul = 1.0F;

	private Glass() {}

	public static int argb(int a, int r, int g, int b) {
		return (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | (b & 0xFF);
	}

	private static int mulAlpha(int color) {
		int a = Math.round(((color >>> 24) & 0xFF) * alphaMul);
		return (a << 24) | (color & 0x00FFFFFF);
	}

	public static int lerpColor(int from, int to, float t) {
		t = Math.max(0F, Math.min(1F, t));
		int a = Math.round(((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * t);
		int r = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
		int g = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
		int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
		return argb(a, r, g, b);
	}

	/** Horizontal inset (in pixels) of a rounded corner of radius r on the given row (0 = outermost row). */
	private static int inset(int r, int row) {
		double dy = r - row - 0.5;
		double dx = Math.sqrt(Math.max(0.0, (double) r * r - dy * dy));
		return (int) Math.round(r - dx);
	}

	private static int fit(int r, int w, int h) {
		return Math.max(0, Math.min(r, Math.min(w, h) / 2));
	}

	/** Filled rounded rectangle with a vertical gradient from topColor to bottomColor. */
	public static void roundRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int topColor, int bottomColor) {
		int r = fit(radius, w, h);
		for (int row = 0; row < h; row++) {
			int edge = Math.min(row, h - 1 - row);
			int ins = edge < r ? inset(r, edge) : 0;
			float t = h <= 1 ? 0F : (float) row / (h - 1);
			g.fill(x + ins, y + row, x + w - ins, y + row + 1, mulAlpha(lerpColor(topColor, bottomColor, t)));
		}
	}

	public static void roundRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int color) {
		roundRect(g, x, y, w, h, radius, color, color);
	}

	/** 1px rounded outline with a vertical gradient. */
	public static void roundStroke(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int topColor, int bottomColor) {
		int r = fit(radius, w, h);
		for (int row = 0; row < h; row++) {
			int edge = Math.min(row, h - 1 - row);
			float t = h <= 1 ? 0F : (float) row / (h - 1);
			int color = mulAlpha(lerpColor(topColor, bottomColor, t));

			if (edge == 0) {
				int ins = r > 0 ? inset(r, 0) : 0;
				g.fill(x + ins, y + row, x + w - ins, y + row + 1, color);
			} else if (edge < r) {
				int ins = inset(r, edge);
				int prev = inset(r, edge - 1);
				int span = Math.max(ins + 1, prev);
				g.fill(x + ins, y + row, x + span, y + row + 1, color);
				g.fill(x + w - span, y + row, x + w - ins, y + row + 1, color);
			} else {
				g.fill(x, y + row, x + 1, y + row + 1, color);
				g.fill(x + w - 1, y + row, x + w, y + row + 1, color);
			}
		}
	}

	/** A full glass surface: soft shadow, frosted body, top gloss and a bright specular rim. */
	public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius) {
		// Soft drop shadow
		for (int i = 5; i >= 1; i--) {
			roundRect(g, x - i, y - i + 5, w + i * 2, h + i * 2, radius + i, argb(7, 0, 0, 0));
		}
		// Frosted body (slightly cool, brighter at the top like light hitting glass)
		roundRect(g, x, y, w, h, radius, argb(0x4A, 0xE9, 0xF1, 0xFF), argb(0x26, 0xB4, 0xC6, 0xE6));
		// Gloss band across the upper third
		roundRect(g, x + 2, y + 2, w - 4, Math.max(4, h / 3), Math.max(2, radius - 2), argb(0x2E, 255, 255, 255), argb(0x00, 255, 255, 255));
		// Specular rim: bright on top, faint underneath
		roundStroke(g, x, y, w, h, radius, argb(0xC8, 255, 255, 255), argb(0x38, 255, 255, 255));
	}

	/** A smaller glass card used for each row. */
	public static void card(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, float hover) {
		int top = lerpColor(argb(0x22, 255, 255, 255), argb(0x40, 255, 255, 255), hover);
		int bottom = lerpColor(argb(0x10, 255, 255, 255), argb(0x24, 255, 255, 255), hover);
		roundRect(g, x, y, w, h, radius, top, bottom);
		roundStroke(g, x, y, w, h, radius, argb(0x70, 255, 255, 255), argb(0x1C, 255, 255, 255));
	}

	/** iOS-style switch. t is 0 (off) .. 1 (on). */
	public static void toggle(GuiGraphicsExtractor g, int x, int y, float t) {
		final int w = 40, h = 24;
		int trackOff = argb(0x70, 0x78, 0x78, 0x80);
		int trackOn = argb(0xFF, 0x34, 0xC7, 0x59);
		roundRect(g, x, y, w, h, h / 2, lerpColor(trackOff, trackOn, t));
		roundStroke(g, x, y, w, h, h / 2, argb(0x50, 255, 255, 255), argb(0x14, 255, 255, 255));

		int knob = 20;
		int kx = x + 2 + Math.round((w - 4 - knob) * t);
		int ky = y + 2;
		roundRect(g, kx, ky + 1, knob, knob, knob / 2, argb(0x30, 0, 0, 0)); // knob shadow
		roundRect(g, kx, ky, knob, knob, knob / 2, argb(0xFF, 255, 255, 255), argb(0xFF, 0xEC, 0xEE, 0xF2));
	}
}
