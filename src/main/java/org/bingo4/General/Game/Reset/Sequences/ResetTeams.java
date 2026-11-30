package org.bingo4.General.Game.Reset.Sequences;

import org.bingo4.General.Game.GameLauncher;
import org.bingo4.General.Game.GameSequences;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Teams.TeamUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ResetTeams extends GameSequences {
    @Override
    public void run(GameLauncher game) {
        resetTeams();

        game.callback(10);
    }

    private void resetTeams() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            try {
                PlayerData pD = PlayerUtil.getPlayerData(p);
                TeamUtil.disbandTeam(p, pD.getPlayerTeam().getTeam());
            } catch (Exception ignored) {
                continue;
            }
        }
        TeamUtil.clearAllTeams();
    }
}
