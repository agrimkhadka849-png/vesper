package com.universalclient.ui;

import com.mojang.blaze3d.platform.InputConstants;
import com.universalclient.core.*;
import com.universalclient.core.Module;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;

public class ClickGui extends Screen {
	private static final int WIN_W = 440, WIN_H = 270, SIDE = 92, HEAD = 30, PAD = 10;
	private static final int ROW = 16, CARD_HEAD = 20;
	private static final int BG = 0xF2050408, SIDE_BG = 0xFF0A0810, CARD = 0xFF100D18;
	private static final int PURPLE = 0xFF9B5CFF, WHITE = 0xFFFFFFFF, MUTED = 0xFF8B849C;

	private static Category tab = Category.values()[0];
	private static final Set<Module> open = new HashSet<>();
	private static int scroll = 0;

	private Setting sliding;
	private int slideX, slideW;
	private Module binding;

	private interface Visitor {
		boolean visit(Module m, Setting s, int x, int y, int w, int h);
	}

	public ClickGui() {
		super(Component.literal("Vesper"));
	}

	private int wx() { return (this.width - WIN_W) / 2; }
	private int wy() { return (this.height - WIN_H) / 2; }

	/** Walks every row of the selected tab. Stops early if the visitor returns true. */
	private void walk(Visitor v) {
		int left = wx() + SIDE + PAD;
		int colW = (WIN_W - SIDE - PAD * 3) / 2;
		int[] colY = {wy() + HEAD + PAD + scroll, wy() + HEAD + PAD + scroll};
		for (Module m : Modules.ALL) {
			if (m.category != tab) continue;
			int c = colY[0] <= colY[1] ? 0 : 1;
			int x = left + c * (colW + PAD);
			int y = colY[c];
			if (v.visit(m, null, x, y, colW, CARD_HEAD)) return;
			y += CARD_HEAD;
			if (open.contains(m)) {
				for (Setting s : m.settings) {
					if (v.visit(m, s, x, y, colW, ROW)) return;
					y += ROW;
				}
			}
			colY[c] = y + PAD;
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, this.width, this.height, 0xB0000000);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		if (sliding != null) slide(mouseX);

		int x0 = wx(), y0 = wy();
		// window and border
		g.fill(x0 - 1, y0 - 1, x0 + WIN_W + 1, y0 + WIN_H + 1, 0xFF2A1450);
		g.fill(x0, y0, x0 + WIN_W, y0 + WIN_H, BG);
		g.fill(x0, y0, x0 + SIDE, y0 + WIN_H, SIDE_BG);

		// logo: white text with a purple glow
		String logo = "V  Vesper";
		int lx = x0 + 12, ly = y0 + 11;
		int glow = 0x669B5CFF;
		g.text(font, logo, lx - 1, ly, glow, false);
		g.text(font, logo, lx + 1, ly, glow, false);
		g.text(font, logo, lx, ly - 1, glow, false);
		g.text(font, logo, lx, ly + 1, glow, false);
		g.text(font, logo, lx, ly, WHITE, false);

		// tabs
		int ty = y0 + HEAD + PAD;
		for (Category c : Category.values()) {
			boolean sel = c == tab;
			if (sel) {
				g.fill(x0 + 6, ty, x0 + SIDE - 6, ty + 20, 0xFF1A1428);
				g.fill(x0 + 6, ty, x0 + 8, ty + 20, PURPLE);
			}
			g.text(font, c.title, x0 + 16, ty + 6, sel ? WHITE : MUTED, false);
			ty += 24;
		}

		// cards, clipped to the window
		int top = y0 + HEAD, bottom = y0 + WIN_H - 2;
		walk((m, s, x, y, w, h) -> {
			if (y + h < top || y > bottom) return false;
			if (s == null) {
				g.fill(x, y, x + w, y + h, CARD);
				if (m.enabled) g.fill(x, y, x + 2, y + h, PURPLE);
				g.text(font, m.name, x + 8, y + 6, m.enabled ? WHITE : MUTED, false);
				String tag = binding == m ? "..." : m.keyName;
				int pillX = x + w - 26;
				if (!tag.isEmpty()) g.text(font, tag, pillX - font.width(tag) - 6, y + 6, MUTED, false);
				g.fill(pillX, y + 6, pillX + 18, y + 14, m.enabled ? PURPLE : 0xFF2A2536);
				int knob = m.enabled ? pillX + 11 : pillX + 1;
				g.fill(knob, y + 7, knob + 6, y + 13, WHITE);
			} else {
				g.fill(x, y, x + w, y + h, 0xFF0C0A12);
				String value;
				if (s.toggle) value = s.on() ? "on" : "off";
				else value = s.step >= 1 ? String.valueOf((int) s.value) : String.format(Locale.ROOT, "%.2f", s.value);
				if (!s.toggle) {
					int fill = (int) ((s.value - s.min) / (s.max - s.min) * w);
					g.fill(x, y + h - 2, x + fill, y + h, PURPLE);
				}
				g.text(font, s.name, x + 8, y + 4, WHITE, false);
				g.text(font, value, x + w - font.width(value) - 6, y + 4, s.toggle && s.on() ? PURPLE : MUTED, false);
			}
			return false;
		});

		String help = "left: toggle   right: settings   middle: bind   scroll: move   Esc: close";
		g.text(font, help, (this.width - font.width(help)) / 2, y0 + WIN_H + 6, MUTED, true);
	}

	private void slide(double mouseX) {
		double t = Math.max(0, Math.min(1, (mouseX - slideX) / slideW));
		sliding.set(sliding.min + t * (sliding.max - sliding.min));
	}

	private boolean in(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		double mx = click.x(), my = click.y();
		int button = click.button();
		int x0 = wx(), y0 = wy();

		// tabs
		int ty = y0 + HEAD + PAD;
		for (Category c : Category.values()) {
			if (in(mx, my, x0 + 6, ty, SIDE - 12, 20)) {
				tab = c;
				scroll = 0;
				return true;
			}
			ty += 24;
		}

		// cards
		boolean[] handled = {false};
		walk((m, s, x, y, w, h) -> {
			if (!in(mx, my, x, y, w, h)) return false;
			handled[0] = true;
			if (s == null) {
				if (button == InputConstants.MOUSE_BUTTON_LEFT) m.toggle();
				else if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
					if (!open.remove(m)) open.add(m);
				} else if (button == InputConstants.MOUSE_BUTTON_MIDDLE) binding = m;
			} else if (s.toggle) {
				s.value = s.on() ? 0 : 1;
			} else {
				sliding = s;
				slideX = x;
				slideW = w;
				slide(mx);
			}
			return true;
		});
		if (handled[0]) return true;
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent click) {
		sliding = null;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.min(0, scroll + (int) (vertical * 14));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		if (binding != null) {
			if (input.key() == InputConstants.KEY_DELETE || input.key() == InputConstants.KEY_ESCAPE) {
				binding.key = -1;
				binding.keyName = "";
			} else {
				binding.key = input.key();
				binding.keyName = InputConstants.getKey(input).getDisplayName().getString();
			}
			binding = null;
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public void onClose() {
		Config.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
