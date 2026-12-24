package oblivion.clientworldeditor.common;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;

public class FillCommand {
    public static void executeFillCommand(Minecraft client) {
        if (client.player == null || client.getConnection() == null) {
            return;
        }

        BlockPos first = BlockSelection.getPosition1();
        BlockPos second = BlockSelection.getPosition2();

        Item itemHeld = client.player.getMainHandItem().getItem();
        String itemId = "";

        if (client.player.getMainHandItem().isEmpty()) {
            itemId = BuiltInRegistries.BLOCK.getKey(Blocks.AIR).toString();
        }
        else if (itemHeld instanceof BlockItem blockItem) {
            itemId = BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()).toString();
        }
        else {
            return;
        }

        String command = String.format(
            "fill %d %d %d %d %d %d %s",
            first.getX(), first.getY(), first.getZ(),
            second.getX(), second.getY(), second.getZ(),
            itemId
        );

        client.getConnection().sendCommand(command);
    }
}
