package dev.earnes.plugin.telescope.system;

import com.buuz135.mhud.MultipleHUD;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.ClientCameraView;
import com.hypixel.hytale.protocol.packets.camera.SetServerCamera;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import dev.earnes.plugin.telescope.camerasettings.CameraPresets;
import dev.earnes.plugin.telescope.state.TelescopeZoomState;
import dev.earnes.plugin.telescope.ui.Clear_UI;
import dev.earnes.plugin.telescope.ui.Telescope_UI;

import javax.annotation.Nonnull;
import java.util.UUID;

public class TelescopeActions {

    private TelescopeActions() {}

    public static void Zoom(Player player, PlayerRef playerRef, float distance, float maxDistance, float stepMultiplier, boolean hudOverlay) {
        // get the uuid
        UUID playerId = playerRef.getUuid();

        // determine the next camera distance
        float nextDistance = (TelescopeZoomState.get(playerId) == null || TelescopeZoomState.get(playerId) == maxDistance)
                ? Math.min(distance, maxDistance)
                : Math.min(TelescopeZoomState.get(playerId) * stepMultiplier, maxDistance);

        // set the zoom state as the new distance
        TelescopeZoomState.set(playerId, nextDistance);

        // set the server camera
        playerRef.getPacketHandler().writeNoCache(
                new SetServerCamera(
                        ClientCameraView.Custom,
                        true,
                        CameraPresets.cameraZoom(playerRef, nextDistance)
                )
        );

        // set the ui overlay
        if (hudOverlay) {
            MultipleHUD.getInstance().setCustomHud(player, playerRef, "Telescope_Zoom", new Telescope_UI(playerRef));
        }
    }

    public static void updateZoom(
            @Nonnull PlayerRef playerRef,
            @Nonnull CommandBuffer<EntityStore> commandBuffer,
            @Nonnull World world,
            @Nonnull Ref<EntityStore> entityStoreRef
            ) {
        UUID playerId = playerRef.getUuid();

        Float desired = TelescopeZoomState.get(playerId);
        if (desired == null) return;

        float safeDistance = calculateSafeDistance(
                commandBuffer,
                world,
                entityStoreRef,
                desired
        );

        playerRef.getPacketHandler().writeNoCache(
                new SetServerCamera(
                        ClientCameraView.Custom,
                        true,
                        CameraPresets.cameraZoom(playerRef, safeDistance)
                )
        );
    }

    public static void ResetZoom(PlayerRef playerRef, Player player) {
        // get the uuid
        UUID playerId = playerRef.getUuid();

        // reset camera
        playerRef.getPacketHandler().writeNoCache(
                new SetServerCamera(
                        ClientCameraView.FirstPerson,
                        false,
                        CameraPresets.defaultCamera()
                )
        );

        // clear zoom state
        TelescopeZoomState.clear(playerId);

        // clear HUD
        MultipleHUD.getInstance().setCustomHud(player, playerRef, "Telescope_Zoom", new Clear_UI(playerRef));



    }

    private static float calculateSafeDistance(
            @Nonnull CommandBuffer<EntityStore> commandBuffer,
            @Nonnull World world,
            @Nonnull Ref<EntityStore> entityStoreRef,
            float maxDistance
    ) {
        Transform transform = TargetUtil.getLook(entityStoreRef, commandBuffer);
        Vector3d position = transform.getPosition();
        Vector3d direction = transform.getDirection();

        Vector3i hitBlock = TargetUtil.getTargetBlock(
                world,
                (blockId, _) -> blockId != 0,
                position.x, position.y, position.z,
                direction.x, direction.y, direction.z,
                maxDistance
        );

        if (hitBlock == null) {
            return maxDistance;
        }

        double dx = hitBlock.x + 0.5d - position.x;
        double dy = hitBlock.y + 0.5d - position.y;
        double dz = hitBlock.z + 0.5d - position.z;

        float distanceToBlock = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        final float MIN_DISTANCE = 1.0f;
        float baseClearance = 3.0f;
        float extra = 0.05f * maxDistance;
        float clearance = Math.min(4.0f, baseClearance + extra);
        float safeDistance = distanceToBlock - clearance;

        return Math.clamp(safeDistance, MIN_DISTANCE, maxDistance);

    }
}
