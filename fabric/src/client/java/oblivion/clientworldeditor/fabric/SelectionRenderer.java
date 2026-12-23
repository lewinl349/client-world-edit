package oblivion.clientworldeditor.fabric;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.Gizmos;
import oblivion.clientworldeditor.common.BlockSelection;

public class SelectionRenderer {
    public static void register() {
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
            Gizmo gizmo = BlockSelection.getGizmo();

            if (gizmo == null) {
                return;
            }

            try (var _ = context.levelRenderer()
                    .collectPerFrameRenderThreadGizmos()) {
                Gizmos.addGizmo(gizmo);
            }
        });
    }
}
