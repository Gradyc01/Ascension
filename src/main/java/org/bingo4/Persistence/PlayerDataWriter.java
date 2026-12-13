package org.bingo4.Persistence;

import org.bingo4.Player.Data.PlayerData;

/**
 * @deprecated Kept only so existing callers still compile. PlayerStats now saves itself:
 *             use {@code playerData.getPlayerStats().save()}.
 */
@Deprecated
public class PlayerDataWriter {
    private final PlayerData playerData;

    public PlayerDataWriter(PlayerData playerData) {
        this.playerData = playerData;
    }

    public void writeNewData() {
        playerData.getPlayerStats().save();
    }
}
