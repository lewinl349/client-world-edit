package oblivion.clientworldeditor.common;

import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.AABB;

public final class BlockSelection {
	private static BlockPos position1;
	private static BlockPos position2;
	private static Gizmo cachedGizmo;

	public static BlockPos getPosition1() {
		return position1 != null ? position1 : BlockPos.ZERO;
	}

	public static BlockPos getPosition2() {
		return position2 != null ? position2 : BlockPos.ZERO;
	}

	public static void setPosition1(BlockPos position) {
		position1 = position;
	}

	public static void setPosition2(BlockPos position) {
		position2 = position;
	}

	public static String[] getStringContent(String fillKeyName, String clearKeyString) {
		return new String[] {
			String.format("1: [L-Click] | 2: [R-Click] | Clear: [%s]", clearKeyString),
			String.format("Fill: [%s] | Hold the block you want", fillKeyName),
			String.format("1: %s", getPosition1().toShortString()),
			String.format("2: %s", getPosition2().toShortString())
		};
	}

	public static AABB getBoundingBox() {
		if (position1 == null || position2 == null) {
			return null;
		}

		return new AABB(
			Math.min(position1.getX(), position2.getX()),
			Math.min(position1.getY(), position2.getY()),
			Math.min(position1.getZ(), position2.getZ()),

			Math.max(position1.getX(), position2.getX()) + 1,
			Math.max(position1.getY(), position2.getY()) + 1,
			Math.max(position1.getZ(), position2.getZ()) + 1
		);
	}

	public static void updateSelection() {
		AABB box = getBoundingBox();

		if (box == null) {
			return;
		}

		cachedGizmo = new CuboidGizmo(
			box,
			GizmoStyle.strokeAndFill(
				0xFFFFFFFF,
				2.0f,
				0x2000FF00),
			false
		); 
	}

	public static void clearSelection() {
		position1 = null;
		position2 = null;
		cachedGizmo = null;
	}

	public static Gizmo getGizmo()
	{
		return cachedGizmo;
	}
}
