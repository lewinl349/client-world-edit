package oblivion.clientworldeditor.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import oblivion.clientworldeditor.common.KeyBindings;
import oblivion.clientworldeditor.common.SelectionRenderer;
import oblivion.clientworldeditor.common.BlockSelection;
import oblivion.clientworldeditor.common.CoordinateHud;

public class FabricClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, 
			ClientWorldEditor.id("coordinate_hud"), 
			CoordinateHud::extract);

		registerCallbacks();

		registerGizmo();
	}

	private void registerCallbacks() {
		ClientTickEvents.END_CLIENT_TICK.register(KeyBindings::onClientTick);

		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (!level.isClientSide() ||
				!player.isCreative() ||
				!(player.getItemInHand(hand).is(Items.STICK))) {
				return InteractionResult.PASS;
			}

			BlockSelection.setPosition2(hitResult.getBlockPos());

			return InteractionResult.PASS;
		});

		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			if (!level.isClientSide() ||
				!player.isCreative() ||
				!(player.getItemInHand(hand).is(Items.STICK))) {
				return InteractionResult.PASS;
			}

			BlockSelection.setPosition1(pos);
			
			return InteractionResult.FAIL;
		});
	}

	private void registerGizmo() {
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
            SelectionRenderer.render(context.levelRenderer());
        });
    }
}