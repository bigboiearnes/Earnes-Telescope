package dev.earnes.plugin.telescope.state;

import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TelescopeZoomState {

    private TelescopeZoomState() {}

    private static final Map<UUID, Float> DESIRED_ZOOM = new ConcurrentHashMap<>();

    public static Float get(UUID playerId) {
        return DESIRED_ZOOM.get(playerId);
    }

    public static void set(UUID playerId, float distance) {
        DESIRED_ZOOM.put(playerId, distance);
    }

    public static void clear (UUID playerId) {
        DESIRED_ZOOM.remove(playerId);
    }

    public static boolean isZoomed(UUID playerId) {
        return DESIRED_ZOOM.containsKey(playerId);
    }

}
