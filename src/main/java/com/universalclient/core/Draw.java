package com.universalclient.core;

import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** World drawing that shows through walls. Only call from Module.onRender(). */
public final class Draw {
	public static void box(AABB box, int argb) {
		Gizmos.cuboid(box, GizmoStyle.stroke(argb)).setAlwaysOnTop();
	}

	public static void block(BlockPos pos, int argb) {
		box(new AABB(pos), argb);
	}

	public static void line(Vec3 from, Vec3 to, int argb) {
		Gizmos.line(from, to, argb).setAlwaysOnTop();
	}
}
