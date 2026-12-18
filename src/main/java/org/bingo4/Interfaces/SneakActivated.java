package org.bingo4.Interfaces;


import org.bingo4.Player.Data.PlayerData;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public interface SneakActivated {

    /**
     * Checks whether a sneak activated *thing* can be activated
     * @param event The PlayerToggleSneakEvent that is triggered
     * @param playerData The PlayerData sneaking
     * @return -
     */
    boolean canActivateSneak(PlayerToggleSneakEvent event, PlayerData playerData);

    /**
     * What happens when a sneak activated *thing* is activated
     * @param event The PlayerToggleSneakEvent that is triggered
     * @param playerData The PlayerData sneaking
     * @return -
     */
    boolean uponSneak(PlayerToggleSneakEvent event, PlayerData playerData);
}
