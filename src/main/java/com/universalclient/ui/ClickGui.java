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

/** Draggable category panels. Left click toggles, right click opens settings, middle click binds a key. */
public class ClickGui extends Screen {
	private static final int W = 110, H = 15;
	private static final Map<Category, int[]> pos = new EnumMap<>(Category.class);
	private static final Set<Module> open = new HashSet<>();

	private Category dragging;
	private int dragX, dragY;
	private Setting sliding;
	private int slideX;
	private Module binding;

	public ClickGui() {
		super(Component.literal("Vesper"));
		int i = 0;
		for (Category c : Category.values()) {
			int x = 12 + i++ * (W + 8);
			pos.putIfAbsent(c, new int[]{x, 24});
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, this.width, this.height, 0x90080610);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		if (dragging != null) {
			pos.get(dragging)[0] = mouseX - dragX;
			pos.get(dragging)[1] = mouseY - dragY;
		}
		if (sliding != null) slide(mouseX);

		int i = 0;
		for (Category c : Category.values()) {
			int x = pos.get(c)[0], y = pos.get(c)[1];
			g.fill(x, y, x + W, y + H + 2, Theme.PANEL);
			g.fill(x, y + H, x + W, y + H + 2, Theme.accent(i));
			g.text(font, c.title, x + (W - font.width(c.title)) / 2, y + 4, Theme.TEXT, true);
			y += H + 2;

			for (Module m : Modules.ALL) {
				if (m.category != c) continue;
				g.fill(x, y, x + W, y + H, Theme.PANEL);
				if (hover(mouseX, mouseY, x, y)) g.fill(x, y, x + W, y + H, Theme.ROW_HOVER);
				if (m.enabled) g.fill(x, y, x + 2, y + H, Theme.accent(i));
				g.text(font, m.name, x + 7, y + 4, m.enabled ? Theme.accent(i) : Theme.MUTED, true);
				String tag = binding == m ? "..." : m.keyName;
				g.text(font, tag, x + W - font.width(tag) - 4, y + 4, Theme.MUTED, true);
				y += H;
				i++;

				if (!open.contains(m)) continue;
				for (Setting s : m.settings) {
					g.fill(x, y, x + W, y + H, Theme.SETTING_BG);
					String value;
					if (s.toggle) value = s.on() ? "on" : "off";
					else value = s.step >= 1 ? String.valueOf((int) s.value) : String.format(Locale.ROOT, "%.2f", s.value);
					if (!s.toggle) {
						int fill = (int) ((s.value - s.min) / (s.max - s.min) * W);
						g.fill(x, y + H - 2, x + fill, y + H, Theme.accent(i));
					}
					g.text(font, s.name, x + 7, y + 4, Theme.TEXT, false);
					g.text(font, value, x + W - font.width(value) - 4, y + 4, s.toggle && s.on() ? Theme.accent(i) : Theme.MUTED, false);
					y += H;
				}
			}
		}
		String help = "left: toggle   right: settings   middle: bind (Delete clears)   Right Shift / Esc: close";
		g.text(font, help, (this.width - font.width(help)) / 2, this.height - 12, Theme.MUTED, true);
	}

	private boolean hover(double mx, double my, int x, int y) {
		return mx >= x && mx < x + W && my >= y && my < y + H;
	}

	private void slide(double mouseX) {
		double t = Math.max(0, Math.min(1, (mouseX - slideX) / W));
		sliding.set(sliding.min + t * (sliding.max - sliding.min));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		double mx = click.x(), my = click.y();
		int button = click.button();
		for (Category c : Category.values()) {
			int x = pos.get(c)[0], y = pos.get(c)[1];
			if (hover(mx, my, x, y)) {
				dragging = c;
				dragX = (int) mx - x;
				dragY = (int) my - y;
				return true;
			}
			y += H + 2;
			for (Module m : Modules.ALL) {
				if (m.category != c) continue;
				if (hover(mx, my, x, y)) {
					if (button == InputConstants.MOUSE_BUTTON_LEFT) m.toggle();
					else if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
						if (!open.remove(m)) open.add(m);
					} else if (button == InputConstants.MOUSE_BUTTON_MIDDLE) binding = m;
					return true;
				}
				y += H;
				if (!open.contains(m)) continue;
				for (Setting s : m.settings) {
					if (hover(mx, my, x, y)) {
						if (s.toggle) s.value = s.on() ? 0 : 1;
						else {
							sliding = s;
							slideX = x;
							slide(mx);
						}
						return true;
					}
					y += H;
				}
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent click) {
		dragging = null;
		sliding = null;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		// Scroll moves all panels, for small screens or long settings lists.
		for (int[] p : pos.values()) p[1] += (int) (vertical * 12);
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
