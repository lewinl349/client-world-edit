package oblivion.clientworldeditor.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Items;
import oblivion.clientworldeditor.ClientWorldEditor;

public class ClientWorldEditorClient implements ClientModInitializer {
	private static final int COORDINATE_HUD_DISPLAY_DURATION_MS = 10000;
	private static boolean coordinateHudActive;
	private static double coordinateHudStartTime;

	private static KeyMapping fillKey;
	private static FillCommand fillCommand;
	private static KeyMapping.Category CATEGORY;

	@Override
	public void onInitializeClient() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, 
			ClientWorldEditor.id("coordinate_hud"), 
			ClientWorldEditorClient::extract);

		CATEGORY = KeyMapping.Category.register(ClientWorldEditor.id("keys"));

		fillKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping(
				"key.client-world-editor.fill", 
				InputConstants.Type.KEYBOARD, 
				InputConstants.KEY_GRAVE,
				CATEGORY));

		fillCommand = new FillCommand();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (fillKey.consumeClick()) {
				fillCommand.executeFillCommand(client);
			}
		});

		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (!level.isClientSide() ||
				player.isSpectator() ||
				!(player.getItemInHand(hand).is(Items.STICK))) {
				return InteractionResult.PASS;
			}

			if (player.getPose() == Pose.CROUCHING) {
				BlockSelection.setPosition2(hitResult.getBlockPos());
			} else {
				BlockSelection.setPosition1(hitResult.getBlockPos());
			}

			coordinateHudStartTime = Util.getMillis();
			coordinateHudActive = true;
			return InteractionResult.PASS;
		});
	}

	public static void extract(GuiGraphicsExtractor graphics) {
		if (!coordinateHudActive) {
			return;
		}

		if (Util.getMillis() - coordinateHudStartTime >= COORDINATE_HUD_DISPLAY_DURATION_MS) {
			coordinateHudActive = false;
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		//int width = mc.getWindow().getGuiScaledWidth();
		int height = mc.getWindow().getGuiScaledHeight();

		String fillKeyName = fillKey.getTranslatedKeyMessage().getString();
		String title = String.format("1: [R-Click Stick] | 2: [Crouch + R-Click Stick]");
		String title2 = String.format("Fill: [%s] | Hold the block you want", fillKeyName);
		String line1 = String.format("1: %s", BlockSelection.getPosition1().toString());
		String line2 = String.format("2: %s", BlockSelection.getPosition2().toString());

		int x = 0;
		int y = height / 2;

		graphics.text(mc.font, title, x, y - 20, 0xFFFFFFFF, false);
		graphics.text(mc.font, title2, x, y - 10, 0xFFFFFFFF, false);
		graphics.text(mc.font, line1, x, y, 0xFFFFFFFF, false);
		graphics.text(mc.font, line2, x, y + 10, 0xFFFFFFFF, false);
	}
}