package dev.earnes.plugin.telescope.interaction;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.earnes.plugin.telescope.system.TelescopeActions;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CameraZoomInteraction extends SimpleInstantInteraction {
    @Nonnull
    public static final BuilderCodec<CameraZoomInteraction> CODEC;
    @Nullable
    protected String effectId;
    protected int effectIndex = Integer.MIN_VALUE;
    protected float distance = 5.0f;
    protected float maxDistance = 40.0f;
    protected float stepMultiplier = 2.0f;
    protected boolean hudOverlay = true;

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

        Player player = commandBuffer.getComponent(ref, Player.getComponentType());
        if (player == null) {
            return;
        }

        PlayerRef playerRef = commandBuffer.getComponent(ref, PlayerRef.getComponentType());
        if (playerRef == null) {
            return;
        }

        TelescopeActions.Zoom(player, playerRef, distance, maxDistance, stepMultiplier, hudOverlay);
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
                    .append(new KeyedCodec<>("MaxDistance", Codec.DOUBLE),
                            (interaction, value) -> interaction.maxDistance = value.floatValue(),
                            interaction -> (double) interaction.maxDistance)
                    .add()
                    .append(new KeyedCodec<>("StepMultiplier", Codec.DOUBLE),
                            (interaction, value) -> interaction.stepMultiplier = value.floatValue(),
                            interaction -> (double) interaction.stepMultiplier)
                    .add()
                    .append(new KeyedCodec<>("HudOverlay", Codec.BOOLEAN),
                            (interaction, value) -> interaction.hudOverlay = value,
                            interaction -> interaction.hudOverlay)
                    .add()
                    .documentation("Applies a zoomed server camera with variable distance when used.")
                    .build();
    }
}
