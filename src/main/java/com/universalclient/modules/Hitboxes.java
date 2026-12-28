package com.universalclient.modules;

import com.universalclient.core.Category;
import com.universalclient.core.Module;
import com.universalclient.core.Setting;

/** Widens other entities' hitboxes on your screen. Applied by EntityMixin. */
public class Hitboxes extends Module {
	public final Setting expand = add(Setting.slider("Expand", 0.3, 0, 1, 0.05));
	public final Setting playersOnly = add(Setting.bool("Players only", true));

	public Hitboxes() {
		super("Hitboxes", Category.COMBAT);
	}
}
