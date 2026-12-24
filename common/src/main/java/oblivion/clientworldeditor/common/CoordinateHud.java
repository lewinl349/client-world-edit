package oblivion.clientworldeditor.common;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class CoordinateHud {
    public static boolean isActive() {
        return BlockSelection.getPosition1() != null
            || BlockSelection.getPosition2() != null;
    }

    public static void extract(GuiGraphicsExtractor graphics) {
        if (!isActive()) return;

		Minecraft mc = Minecraft.getInstance();
		int height = mc.getWindow().getGuiScaledHeight();

		int x = 0;
		int y = (height / 2) - 20;

		for (String text : getStringContent()) {
			graphics.text(mc.font, text, x, y, 0xFFFFFFFF, false);
			y += 10;
		}
	}

    public static String[] getStringContent() {
        String fillKeyName = KeyBindings.FILL.getTranslatedKeyMessage().getString();
		String clearKeyName = KeyBindings.CLEAR_SELECTION.getTranslatedKeyMessage().getString();

		return new String[] {
			String.format("1: [L-Click] | 2: [R-Click] | Clear UI: [%s]", clearKeyName),
			String.format("Fill: [%s] => Hold the block (Or empty hand)", fillKeyName),
			String.format("1: %s", BlockSelection.getPosition1().toShortString()),
			String.format("2: %s", BlockSelection.getPosition2().toShortString())
		};
	}
}
