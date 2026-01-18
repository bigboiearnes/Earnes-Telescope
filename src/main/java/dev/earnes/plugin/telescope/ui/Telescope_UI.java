package dev.earnes.plugin.telescope.ui;

import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;

public class Telescope_UI extends CustomUIHud {
    public Telescope_UI(@Nonnull PlayerRef playerRef) { super(playerRef); }

    protected void build(@Nonnull UICommandBuilder uiCommandBuilder) {
        uiCommandBuilder.append("Telescope/Telescope.ui");
    }
}