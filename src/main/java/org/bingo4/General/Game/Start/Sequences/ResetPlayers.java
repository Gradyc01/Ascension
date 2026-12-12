package org.bingo4.General.Game.Start.Sequences;

import org.bingo4.General.Game.GameLauncher;
import org.bingo4.General.Game.GameSequences;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Structures.AnchorPoints.AnchorWorld;
import org.bingo4.Teams.TeamUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.logging.Level;

public class ResetPlayers extends GameSequences {

    @Override
    public void run(GameLauncher game) {
        plugin.getBingoData().resetPlayers();
        TeamUtil.createTeamsForEveryone();
        initializeAnchorBoxes(game);
    }

    /** Teams are created immediately above, so this is the correct point to build their boxes. */
    private void initializeAnchorBoxes(GameLauncher game) {
        AnchorWorld anchorWorld = plugin.getAnchorWorld();
        if (anchorWorld != null) {
            buildBoxesAndResetPlayers(anchorWorld, game);
            return;
        }

        AnchorWorld.load().whenComplete((loaded, error) -> Bukkit.getScheduler().runTask(plugin, () -> {
            if (error != null) {
                TextUtil.debugText("Unable to initialize AnchorWorld: " + error, Level.SEVERE);
                TextUtil.broadcastMessage(TextUtil.makeText(
                        "Game start stopped: AnchorWorld could not be loaded.", TextUtil.RED));
                return;
            }
            buildBoxesAndResetPlayers(loaded, game);
        }));
    }

    private void buildBoxesAndResetPlayers(AnchorWorld anchorWorld, GameLauncher game) {
        try {
            anchorWorld.createAnchorBoxesForAllTeams();
        } catch (Exception exception) {
            TextUtil.debugText("Unable to build team AnchorBoxes: " + exception, Level.SEVERE);
            TextUtil.broadcastMessage(TextUtil.makeText(
                    "Game start stopped: team AnchorBoxes could not be created.", TextUtil.RED));
            return;
        }

        new BukkitRunnable() {
            private final ArrayList<Player> players = new ArrayList<>(plugin.getServer().getOnlinePlayers());

            @Override
            public void run() {
                if (players.isEmpty()) {
                    cancel();
                    game.callback();
                    return;
                }

                Player player = players.removeFirst();
                PlayerData playerData = PlayerUtil.getPlayerData(player);
                if (playerData == null) {
                    TextUtil.debugText("PlayerData was null while resetting " + player.getName(), Level.SEVERE);
                    return;
                }

                playerData.resetBeforeStartGame();
                TextUtil.sendActionBar(player,
                        TextUtil.makeText("Starting Game Please Be Patient", TextUtil.RED, true, false), 30 * 20);
                playerData.getPlayerScoreboard().makeGameBoard();
            }
        }.runTaskTimer(plugin, 10, 10);
    }
}
