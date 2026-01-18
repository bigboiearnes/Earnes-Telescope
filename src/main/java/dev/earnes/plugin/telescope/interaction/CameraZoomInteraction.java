package dev.earnes.plugin.telescope.interaction;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.ClientCameraView;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.packets.camera.SetServerCamera;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.earnes.plugin.telescope.camerasettings.CameraPresets;
import dev.earnes.plugin.telescope.state.TelescopeZoomState;
import dev.earnes.plugin.telescope.ui.Telescope_UI;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CameraZoomInteraction extends SimpleInstantInteraction {
    @Nonnull
    public static final BuilderCodec<CameraZoomInteraction> CODEC;
    @Nullable
    protected String effectId;
    protected int effectIndex = Integer.MIN_VALUE;
    protected float distance = 0.0f;
    private static final float MAX_ZOOM_DISTANCE = 40.0f;

    @Override
    protected void firstRun(
            @Nonnull InteractionType type,
            @Nonnull InteractionContext context,
            @Nonnull CooldownHandler cooldownHandler
    ) {

        Ref<EntityStore> ref = context.getEntity();
        CommandBuffer<EntityStore> commandBuffer = context.getCommandBuffer();

        if (commandBuffer == null) {
            return;
        }

        Player player = (Player)commandBuffer.getComponent(ref, Player.getComponentType());
        if (player == null) {
            return;
        }

        PlayerRef playerRef = commandBuffer.getComponent(ref, PlayerRef.getComponentType());
        if (playerRef == null) {
            return;
        }

        player.getHudManager().setCustomHud(playerRef, new Telescope_UI(playerRef));

        UUID playerId = playerRef.getUuid();

        float nextDistance = TelescopeZoomState.get(playerId) == null
                ? this.distance
                : Math.min(TelescopeZoomState.get(playerId) * 2.0f, MAX_ZOOM_DISTANCE);

        TelescopeZoomState.set(playerId, nextDistance);

        playerRef.getPacketHandler().writeNoCache(
                new SetServerCamera(
                        ClientCameraView.Custom,
                        true,
                        CameraPresets.cameraZoom(playerRef, nextDistance)
                )
        );
    }


    @Nonnull
    public String toString() {
        return "CameraZoomInteraction{effectId='" + this.effectId + "', effectIndex=" + this.effectIndex + "}";
    }

    static {
        CODEC =
            BuilderCodec.builder(
                            CameraZoomInteraction.class,
                            CameraZoomInteraction::new,
                            SimpleInstantInteraction.CODEC
                    )
                    .append(
                            new KeyedCodec<>("Distance", Codec.DOUBLE),
                            (interaction, value) -> interaction.distance = value.floatValue(),
                            interaction -> (double) interaction.distance
                    )
                    .add()
                    .documentation("Applies a zoomed server camera with variable distance when used.")
                    .build();
    }
}
