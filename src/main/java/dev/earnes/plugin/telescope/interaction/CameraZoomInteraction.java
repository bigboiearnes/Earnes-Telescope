package dev.earnes.plugin.telescope.interaction;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.ClientCameraView;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.packets.camera.SetServerCamera;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.earnes.plugin.telescope.camerasettings.CameraPresets;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CameraZoomInteraction extends SimpleInstantInteraction {
    @Nonnull
    public static final BuilderCodec<CameraZoomInteraction> CODEC;
    @Nullable
    protected String effectId;
    protected int effectIndex = Integer.MIN_VALUE;

    @Override
    protected void firstRun(
            @Nonnull InteractionType type,
            @Nonnull InteractionContext context,
            @Nonnull CooldownHandler cooldownHandler
    ) {
        final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
        LOGGER.atInfo().log("Zoom called");


        Ref<EntityStore> ref = context.getEntity();
        CommandBuffer<EntityStore> commandBuffer = context.getCommandBuffer();

        if (commandBuffer == null) {
            return;
        }

        PlayerRef playerRef = commandBuffer.getComponent(ref, PlayerRef.getComponentType());
        if (playerRef == null) {
            return;
        }


        playerRef.getPacketHandler().writeNoCache(
                new SetServerCamera(
                        ClientCameraView.Custom,
                        true,
                        CameraPresets.cameraZoom(playerRef)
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
                    .documentation("Applies a zoomed server camera when used.")
                    .build();
    }
}
