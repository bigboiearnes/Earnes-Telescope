package dev.earnes.plugin.telescope.camerasettings;

import com.hypixel.hytale.protocol.*;
import com.hypixel.hytale.server.core.universe.PlayerRef;

public final class CameraPresets {

    private CameraPresets() {

    }

    public static ServerCameraSettings cameraZoom(PlayerRef playerRef, float distance) {
        ServerCameraSettings cameraSettings = new ServerCameraSettings();

        cameraSettings.distance = -distance;
        cameraSettings.eyeOffset = true;
        cameraSettings.positionLerpSpeed = 0.2F;
        cameraSettings.rotationLerpSpeed = 0.1F;
        cameraSettings.isFirstPerson = false;
        cameraSettings.movementMultiplier = new Vector3f(0f, 1f, 0f);
        cameraSettings.positionDistanceOffsetType =
                PositionDistanceOffsetType.DistanceOffset;

        return cameraSettings;
    }

    public static ServerCameraSettings defaultCamera() {
        ServerCameraSettings cameraSettings = new ServerCameraSettings();
        cameraSettings.distance = 0f;
        cameraSettings.eyeOffset = true;
        cameraSettings.positionLerpSpeed = 1.0F;
        cameraSettings.rotationLerpSpeed = 1.0F;
        cameraSettings.isFirstPerson = true;
        cameraSettings.movementMultiplier = new Vector3f(1f, 1f, 1f);
        cameraSettings.positionDistanceOffsetType =
                PositionDistanceOffsetType.DistanceOffset;

        return cameraSettings;
    }
}
