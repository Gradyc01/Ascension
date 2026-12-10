package org.bingo4.General.Game.Start.Sequences;

import org.bingo4.General.Game.GameLauncher;
import org.bingo4.General.Game.GameSequences;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class MapConfigurations extends GameSequences {
    public MapConfigurations() {

    }

    @Override
    public void run(GameLauncher game) {
        new BukkitRunnable() {
            final List<PlayerData> players = PlayerUtil.getAllPlayingPlayers();
            @Override
            public void run() {
                if (players.isEmpty()) {
                    cancel();
                    game.callback();
                    return;
                }
                PlayerData pD = players.removeFirst();
                pD.getPlayerMapData().updateMapCenter();
            }
        }.runTaskTimer(plugin, 10, 10);
    }
}
