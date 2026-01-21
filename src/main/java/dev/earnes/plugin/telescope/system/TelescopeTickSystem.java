package dev.earnes.plugin.telescope.system;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.entity.EntityUtils;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.entity.AllLegacyEntityTypesQuery;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.earnes.plugin.telescope.state.TelescopeZoomState;

import javax.annotation.Nonnull;
import java.util.UUID;

public class TelescopeTickSystem extends EntityTickingSystem<EntityStore> {

    @SuppressWarnings("deprecation")
    @Nonnull
    private final Query<EntityStore> query = AllLegacyEntityTypesQuery.INSTANCE;

    @Override
    public void tick(
            float dt,
            int index,
            @Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
            @Nonnull Store<EntityStore> store,
            @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        Player player = EntityUtils
                .toHolder(index, archetypeChunk)
                .getComponent(Player.getComponentType());

        if (player == null) return;

        PlayerRef playerRef = EntityUtils
                .toHolder(index, archetypeChunk)
                .getComponent(PlayerRef.getComponentType());

        if (playerRef == null) return;

        UUID playerId = playerRef.getUuid();

        if (TelescopeZoomState.isZoomed(playerId)) {

            if (!isEquipped(player)) {
                TelescopeActions.ResetZoom(playerRef, player);
                return;
            }

            Ref<EntityStore> entityRef = archetypeChunk.getReferenceTo(index);
            World world = (commandBuffer.getExternalData()).getWorld();

            TelescopeActions.updateZoom(
                    playerRef,
                    commandBuffer,
                    world,
                    entityRef
            );
        }
    }

    private boolean isEquipped(Player player) {
        ItemStack itemHotbar = player.getInventory().getItemInHand();
        ItemStack itemSecond = player.getInventory().getUtilityItem();
        return (
                (itemHotbar != null && "Tool_Telescope".equals(itemHotbar.getItemId()))
                || (itemSecond != null && "Tool_Telescope".equals(itemSecond.getItemId()))
        );
    }

    @Override
    public boolean isParallel(int archetypeChunkSize, int taskCount) {
        return false;
    }

    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return this.query;
    }
}
