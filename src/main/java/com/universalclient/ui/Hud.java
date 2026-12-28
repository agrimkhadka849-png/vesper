package com.universalclient.ui;

import com.universalclient.UniversalClient;
import com.universalclient.core.Module;
import com.universalclient.core.Modules;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Hud {
	private static final List<Note> notes = new ArrayList<>();

	private record Note(String text, long until) {}

	public static void notify(String text) {
		notes.add(new Note(text, System.currentTimeMillis() + 8000));
		if (notes.size() > 5) notes.removeFirst();
	}

	public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.gui.screen() instanceof ClickGui) return;

		g.fill(4, 4, 12 + mc.font.width(UniversalClient.NAME), 18, Theme.PANEL);
		g.fill(4, 4, 6, 18, Theme.accent(0));
		g.text(mc.font, UniversalClient.NAME, 9, 7, Theme.accent(0), true);

		List<Module> on = Modules.ALL.stream().filter(m -> m.enabled)
			.sorted(Comparator.comparingInt((Module m) -> mc.font.width(m.name)).reversed()).toList();
		int y = 4, i = 0;
		for (Module m : on) {
			int w = mc.font.width(m.name);
			int x = g.guiWidth() - w - 8;
			g.fill(x - 4, y, g.guiWidth() - 4, y + 12, Theme.PANEL);
			g.fill(g.guiWidth() - 4, y, g.guiWidth() - 2, y + 12, Theme.accent(i));
			g.text(mc.font, m.name, x, y + 2, Theme.accent(i), true);
			y += 12;
			i++;
		}

		notes.removeIf(n -> n.until() < System.currentTimeMillis());
		int ny = 24;
		for (Note n : notes) {
			g.fill(4, ny, 12 + mc.font.width(n.text()), ny + 13, Theme.PANEL);
			g.text(mc.font, n.text(), 8, ny + 3, Theme.TEXT, true);
			ny += 15;
		}
	}
}
