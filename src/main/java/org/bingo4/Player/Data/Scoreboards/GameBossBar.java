package org.bingo4.Player.Data.Scoreboards;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Teams.TeamStats;
import org.bingo4.Utility.TextUtil;
import org.bukkit.entity.Player;

public class GameBossBar {

    private final PlayerData playerData;
    private BossBar bossBar;

    public GameBossBar(PlayerData playerData) {
        this.playerData = playerData;
    }

    public void make() {
        Player player = playerData.getPlayer();

        if (bossBar != null) {
            delete();
        }

        bossBar = BossBar.bossBar(
                TextUtil.makeText(""),
                1.0f,
                BossBar.Color.BLUE,
                BossBar.Overlay.PROGRESS
        );

        Audience.audience(player).showBossBar(bossBar);
    }

    public void update(Component title, float progress) {
        if (bossBar == null) return;

        bossBar.name(title);
        bossBar.progress(Math.clamp(progress, 0.0f, 1.0f));
    }

    public void delete() {
        if (bossBar == null) return;

        Audience.audience(playerData.getPlayer()).hideBossBar(bossBar);
        bossBar = null;
    }
}