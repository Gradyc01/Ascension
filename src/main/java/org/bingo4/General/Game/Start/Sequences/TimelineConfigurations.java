package org.bingo4.General.Game.Start.Sequences;

import org.bingo4.General.Game.GameLauncher;
import org.bingo4.General.Game.GameSequences;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Teams.TeamUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;

public class TimelineConfigurations extends GameSequences {
    public TimelineConfigurations() {

    }

    @Override
    public void run(GameLauncher game) {
        plugin.getSettingsUI().getSettings().getTimeline().generateLocationsForCamps();
        game.callback();
    }
}
