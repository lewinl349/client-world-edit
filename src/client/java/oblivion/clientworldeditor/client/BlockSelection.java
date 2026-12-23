package oblivion.clientworldeditor.client;

import net.minecraft.core.BlockPos;

public final class BlockSelection {
	private static BlockPos position1;
	private static BlockPos position2;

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
}
