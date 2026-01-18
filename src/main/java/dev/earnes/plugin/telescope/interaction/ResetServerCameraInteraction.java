package dev.earnes.plugin.telescope.interaction;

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
import dev.earnes.plugin.telescope.ui.Clear_UI;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;

public class ResetServerCameraInteraction extends SimpleInstantInteraction {
    @Nonnull
    public static final BuilderCodec<ResetServerCameraInteraction> CODEC;
    @Nullable
    protected String effectId;
    protected int effectIndex = Integer.MIN_VALUE;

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

        PlayerRef playerRef = commandBuffer.getComponent(ref, PlayerRef.getComponentType());
        if (playerRef == null) {
            return;
        }

        Player player = (Player)commandBuffer.getComponent(ref, Player.getComponentType());
        if (player == null) {
            return;
        }

        UUID playerId = playerRef.getUuid();

        // Reset camera
        playerRef.getPacketHandler().writeNoCache(
                new SetServerCamera(
                        ClientCameraView.FirstPerson,
                        false,
                        CameraPresets.defaultCamera()
                )
        );

        // Clear zoom state
        TelescopeZoomState.clear(playerId);

        // Clear HUD
        player.getHudManager().setCustomHud(playerRef, new Clear_UI(playerRef));
    }


    @Nonnull
    public String toString() {
        return "ResetServerCameraInteraction{effectId='" + this.effectId + "', effectIndex=" + this.effectIndex + "}";
    }

    static {
        CODEC =
            BuilderCodec.builder(
                            ResetServerCameraInteraction.class,
                            ResetServerCameraInteraction::new,
                            SimpleInstantInteraction.CODEC
                    )
                    .documentation("Resets the server camera when used.")
                    .build();
    }
}
