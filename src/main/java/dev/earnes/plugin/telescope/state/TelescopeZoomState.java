package dev.earnes.plugin.telescope.state;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TelescopeZoomState {

    private TelescopeZoomState() {}

    private static final Map<UUID, Float> CURRENT_ZOOM = new ConcurrentHashMap<>();

    public static Float get(UUID playerId) {
        return CURRENT_ZOOM.get(playerId);
    }

    public static void set(UUID playerId, float distance) {
        CURRENT_ZOOM.put(playerId, distance);
    }

    public static void clear (UUID playerId) {
        CURRENT_ZOOM.remove(playerId);
    }

    public static boolean isZoomed(UUID playerId) {
        return CURRENT_ZOOM.containsKey(playerId);
    }
}
