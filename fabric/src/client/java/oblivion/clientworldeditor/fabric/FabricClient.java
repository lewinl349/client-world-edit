package oblivion.clientworldeditor.fabric;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import oblivion.clientworldeditor.common.ClientWorldEditor;
import oblivion.clientworldeditor.common.FillCommand;
import oblivion.clientworldeditor.common.BlockSelection;

public class FabricClient implements ClientModInitializer {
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
			FabricClient::extract);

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

			BlockSelection.setPosition2(hitResult.getBlockPos());

			coordinateHudStartTime = Util.getMillis();
			coordinateHudActive = true;
			return InteractionResult.PASS;
		});

		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			// Handle block hit here
			if (!level.isClientSide() ||
				player.isSpectator() ||
				!(player.getItemInHand(hand).is(Items.STICK))) {
				return InteractionResult.PASS;
			}

			BlockSelection.setPosition1(pos);

			coordinateHudStartTime = Util.getMillis();
			coordinateHudActive = true;
			return InteractionResult.FAIL;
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
		int height = mc.getWindow().getGuiScaledHeight();

		String fillKeyName = fillKey.getTranslatedKeyMessage().getString();

		int x = 0;
		int y = (height / 2) - 20;

		for (String text : BlockSelection.getStringContent(fillKeyName)) {
			graphics.text(mc.font, text, x, y, 0xFFFFFFFF, false);
			y += 10;
		}
	}
}