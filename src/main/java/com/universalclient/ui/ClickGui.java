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
	// Change this one colour to recolour the whole menu. Format 0xAARRGGBB.
	public static int ACCENT = 0xFFE5415A;

	private static final int WIN_W = 460, WIN_H = 280, SIDE = 104, HEAD = 30, PAD = 10;
	private static final int CARD_H = 28, ROW_H = 16, GAP = 5;
	private static final int BG = 0xF2060408, SIDE_BG = 0xFF0B070A, CARD = 0xD0150C10, SUB = 0xE00E080B;
	private static final int WHITE = 0xFFFFFFFF, MUTED = 0xFF9A8E94, OFF = 0xFF2E2529;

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

	/** Walks every row of the selected tab, top to bottom. Stops if the visitor returns true. */
	private void walk(Visitor v) {
		int x = wx() + SIDE + PAD;
		int w = WIN_W - SIDE - PAD * 2;
		int y = wy() + HEAD + PAD + scroll;
		for (Module m : Modules.ALL) {
			if (m.category != tab) continue;
			if (v.visit(m, null, x, y, w, CARD_H)) return;
			y += CARD_H;
			if (open.contains(m)) {
				for (Setting s : m.settings) {
					if (v.visit(m, s, x, y, w, ROW_H)) return;
					y += ROW_H;
				}
			}
			y += GAP;
		}
	}

	private int contentHeight() {
		int h = 0;
		for (Module m : Modules.ALL) {
			if (m.category != tab) continue;
			h += CARD_H + GAP;
			if (open.contains(m)) h += ROW_H * m.settings.size();
		}
		return h;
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
		// window with a thin accent border
		g.fill(x0 - 1, y0 - 1, x0 + WIN_W + 1, y0 + WIN_H + 1, (ACCENT & 0x00FFFFFF) | 0x66000000);
		g.fill(x0, y0, x0 + WIN_W, y0 + WIN_H, BG);
		g.fill(x0, y0, x0 + SIDE, y0 + WIN_H, SIDE_BG);

		// floating dots
		long t = System.currentTimeMillis();
		for (int i = 0; i < 26; i++) {
			int px = x0 + (int) ((i * 73L + t / (30 + (i % 3) * 15)) % WIN_W);
			int py = y0 + (int) ((i * 41L + t / (45 + (i % 2) * 20)) % WIN_H);
			g.fill(px, py, px + 2, py + 2, 0x55FFFFFF);
		}

		// logo
		g.fill(x0 + 8, y0 + 7, x0 + 24, y0 + 23, ACCENT);
		g.text(font, "V", x0 + 13, y0 + 11, WHITE, false);
		g.text(font, "Vesper", x0 + 30, y0 + 7, WHITE, false);
		g.text(font, "Minecraft client", x0 + 30, y0 + 17, MUTED, false);

		// header
		g.text(font, "Vesper  >  Modules  >  " + tab.title, x0 + SIDE + PAD, y0 + 11, MUTED, false);

		// tabs with a count of switched-on modules
		int ty = y0 + HEAD + PAD;
		for (Category c : Category.values()) {
			boolean sel = c == tab;
			if (sel) {
				g.fill(x0 + 6, ty, x0 + SIDE - 6, ty + 22, (ACCENT & 0x00FFFFFF) | 0x40000000);
				g.fill(x0 + 6, ty, x0 + 8, ty + 22, ACCENT);
			}
			g.text(font, c.title, x0 + 16, ty + 7, sel ? WHITE : MUTED, false);
			int on = 0;
			for (Module m : Modules.ALL) if (m.category == c && m.enabled) on++;
			String n = String.valueOf(on);
			int bx = x0 + SIDE - 26;
			g.fill(bx, ty + 5, bx + 14, ty + 17, on > 0 ? ACCENT : OFF);
			g.text(font, n, bx + 7 - font.width(n) / 2, ty + 7, WHITE, false);
			ty += 26;
		}

		// module cards; rows only partly in view are hidden
		int top = y0 + HEAD, bottom = y0 + WIN_H - 4;
		walk((m, s, x, y, w, h) -> {
			if (y < top || y + h > bottom) return false;
			if (s == null) {
				g.fill(x, y, x + w, y + h, CARD);
				if (m.enabled) {
					g.fill(x, y, x + w, y + h, (ACCENT & 0x00FFFFFF) | 0x30000000);
					g.fill(x, y, x + w, y + 1, ACCENT);
					g.fill(x, y + h - 1, x + w, y + h, ACCENT);
				}
				g.text(font, m.name, x + 10, y + 10, WHITE, false);
				int pillX = x + w - 30;
				String tag = binding == m ? "..." : m.keyName;
				if (!tag.isEmpty()) g.text(font, tag, pillX - font.width(tag) - 8, y + 10, MUTED, false);
				g.fill(pillX, y + 9, pillX + 22, y + 19, m.enabled ? ACCENT : OFF);
				int knob = m.enabled ? pillX + 13 : pillX + 1;
				g.fill(knob, y + 10, knob + 8, y + 18, WHITE);
			} else {
				g.fill(x + 4, y, x + w - 4, y + h, SUB);
				String value;
				if (s.toggle) value = s.on() ? "on" : "off";
				else value = s.step >= 1 ? String.valueOf((int) s.value) : String.format(Locale.ROOT, "%.2f", s.value);
				if (!s.toggle) {
					int fill = (int) ((s.value - s.min) / (s.max - s.min) * (w - 8));
					g.fill(x + 4, y + h - 2, x + 4 + fill, y + h, ACCENT);
				}
				g.text(font, s.name, x + 12, y + 4, WHITE, false);
				g.text(font, value, x + w - font.width(value) - 12, y + 4, s.toggle && s.on() ? ACCENT : MUTED, false);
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

		int ty = y0 + HEAD + PAD;
		for (Category c : Category.values()) {
			if (in(mx, my, x0 + 6, ty, SIDE - 12, 22)) {
				tab = c;
				scroll = 0;
				return true;
			}
			ty += 26;
		}

		int top = y0 + HEAD, bottom = y0 + WIN_H - 4;
		boolean[] handled = {false};
		walk((m, s, x, y, w, h) -> {
			if (y < top || y + h > bottom) return false;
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
				slideX = x + 4;
				slideW = w - 8;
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
		int view = WIN_H - HEAD - PAD * 2;
		int min = -Math.max(0, contentHeight() - view);
		scroll = Math.max(min, Math.min(0, scroll + (int) (vertical * 16)));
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
		if (input.key() == InputConstants.KEY_RSHIFT) {
			onClose();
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
