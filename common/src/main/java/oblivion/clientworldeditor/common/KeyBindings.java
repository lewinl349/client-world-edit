package oblivion.clientworldeditor.common;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class KeyBindings {

    private static final String NAMESPACE = "client-world-editor";

    public static final KeyMapping.Category CATEGORY =
        new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(NAMESPACE, "general")
        );

    public static final KeyMapping FILL = new KeyMapping(
        "key." + NAMESPACE + ".fill",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_GRAVE,
        CATEGORY
    );

    public static final KeyMapping CLEAR_SELECTION = new KeyMapping(
        "key." + NAMESPACE + ".clear-selection",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_V,
        CATEGORY
    );

    public static void onClientTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            return;
        }

        if (FILL.consumeClick()) {
            FillCommand.executeFillCommand(client);
        }
        if (CLEAR_SELECTION.consumeClick()) {
            BlockSelection.clearSelection();
        }
    }
}
