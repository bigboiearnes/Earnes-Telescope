package dev.earnes.plugin;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import dev.earnes.plugin.telescope.command.ServerCameraReset;
import dev.earnes.plugin.telescope.command.ServerCameraZoom;
import dev.earnes.plugin.telescope.interaction.CameraZoomInteraction;
import dev.earnes.plugin.telescope.interaction.ResetServerCameraInteraction;
import dev.earnes.plugin.telescope.system.TelescopeActions;
import dev.earnes.plugin.telescope.system.TelescopeTickSystem;

import javax.annotation.Nonnull;

/**
 * This class serves as the entrypoint for your plugin. Use the setup method to register into game registries or add
 * event listeners.
 */
public class TelescopePlugin extends JavaPlugin {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public TelescopePlugin(@Nonnull JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Hello from " + this.getName() + " version " + this.getManifest().getVersion().toString());

    }

    @Override
    protected void setup() {
        LOGGER.atInfo().log("Setting up plugin " + this.getName());

        this.getCodecRegistry(Interaction.CODEC).register(
                "CameraZoom",
                CameraZoomInteraction.class,
                CameraZoomInteraction.CODEC
        );
        this.getCodecRegistry(Interaction.CODEC).register(
                "ResetServerCamera",
                ResetServerCameraInteraction.class,
                ResetServerCameraInteraction.CODEC
        );

        this.getEntityStoreRegistry().registerSystem(new TelescopeTickSystem());


        this.getCommandRegistry().registerCommand(new ServerCameraZoom());
        this.getCommandRegistry().registerCommand(new ServerCameraReset());

    }
}