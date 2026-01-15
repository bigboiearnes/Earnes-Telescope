package dev.earnes.plugin.telescope.camerasettings;

import com.hypixel.hytale.protocol.*;
import com.hypixel.hytale.server.core.universe.PlayerRef;

public final class CameraPresets {

    private CameraPresets() {

    }

    public static ServerCameraSettings cameraZoom(PlayerRef playerRef) {
        ServerCameraSettings cameraSettings = new ServerCameraSettings();
        cameraSettings.distance = -10f;
        cameraSettings.eyeOffset = true;
        cameraSettings.positionLerpSpeed = 0.2F;
        cameraSettings.rotationLerpSpeed = 0.01F;
        cameraSettings.isFirstPerson = false;
        cameraSettings.movementMultiplier = new Vector3f(0f, 0f, 0f);
        cameraSettings.positionDistanceOffsetType =
                PositionDistanceOffsetType.DistanceOffset;

        //cameraSettings.rotationType = RotationType.Custom;

        //com.hypixel.hytale.math.vector.Vector3f headRot = playerRef.getHeadRotation();

        //cameraSettings.allowPitchControls = false;

        //float yaw = headRot.y + (float) Math.PI;
        //float pitch = headRot.x + (float) Math.PI;
        //float roll = headRot.z;

        //cameraSettings.rotation = new Direction(yaw, pitch, roll);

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
