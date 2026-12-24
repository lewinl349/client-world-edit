package oblivion.clientworldeditor.neoforge;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import oblivion.clientworldeditor.common.BlockSelection;
import oblivion.clientworldeditor.common.CoordinateHud;
import oblivion.clientworldeditor.common.KeyBindings;
import oblivion.clientworldeditor.common.SelectionRenderer;
import net.neoforged.fml.ModContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;

@Mod(value = "client_world_editor", dist = Dist.CLIENT)
public class ClientWorldEditor {
    public static final String MODID = "client_world_editor";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ClientWorldEditor(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::registerKeyMapping);
        modEventBus.addListener(this::registerHudLayers);

        NeoForge.EVENT_BUS.addListener(this::onLeftClick);
        NeoForge.EVENT_BUS.addListener(this::onRightClick);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onPreRenderFrameEvent);
    }

    private void registerKeyMapping(RegisterKeyMappingsEvent event) {
        event.register(KeyBindings.FILL);
        event.register(KeyBindings.CLEAR_SELECTION);
    }

    private void registerHudLayers(RegisterHudLayersEvent event) {
        event.registerAboveAll(Identifier.fromNamespaceAndPath(MODID, "hud"), CoordinateHud::extract);
    }

    private void onLeftClick(InputEvent.InteractionKeyMappingTriggered event) {

        Minecraft mc = Minecraft.getInstance();

        if (!event.isAttack()
            || mc.player == null
            || !mc.player.isCreative()
            || !mc.player.getMainHandItem().is(Items.STICK)) {
            return;
        }

        if (mc.hitResult instanceof BlockHitResult hit
            && hit.getType() == HitResult.Type.BLOCK) {

            BlockSelection.setPosition1(hit.getBlockPos());

            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    private void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide()
            || !event.getEntity().isCreative()
            || !event.getItemStack().is(Items.STICK)) {
            return;
        }

        BlockSelection.setPosition2(event.getPos());
    }

    private void onClientTick(ClientTickEvent.Post event) {
        KeyBindings.onClientTick(Minecraft.getInstance());
    }

    private void onPreRenderFrameEvent(RenderFrameEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        SelectionRenderer.render(mc.levelRenderer);
    }

    public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MODID, path);
	}
}
