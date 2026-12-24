package oblivion.clientworldeditor.common;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.Gizmos;

public final class SelectionRenderer {
    public static void render(LevelRenderer renderer) {
        Gizmo gizmo = BlockSelection.getGizmo();

        if (gizmo == null) {
            return;
        }

        try (var _ = renderer.collectPerFrameRenderThreadGizmos()) {
            Gizmos.addGizmo(gizmo);
        }
    }
}
