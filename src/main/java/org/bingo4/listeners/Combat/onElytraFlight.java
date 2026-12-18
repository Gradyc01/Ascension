package org.bingo4.listeners.Combat;

import org.bingo4.Interfaces.SneakActivated;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class onElytraFlight extends PlayerCombat {
    @EventHandler
    public void onPlayerElytra(EntityToggleGlideEvent event) {
//        if (event.getEntity() instanceof Player && plugin.getGameState().inGame()) {
//            Player p = (Player) event.getEntity();
////            PlayerData pD = PlayerUtil.getPlayerData(p);
//            if (CombatTimer.getInstance().isOnCooldown(p)) {
//                TextUtil.debugText("Set Gliding false and cancelled");
//                p.setGliding(false);
//                event.setCancelled(true);
//            }
//        }
    }

    @EventHandler
    public void onPlayerSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = PlayerUtil.getPlayerData(player);
        if (playerData == null || !event.isSneaking()) return;
        for (Ability ability : playerData.getPlayerAbilities().getRegisteredAbilities()) {
            if (ability instanceof SneakActivated sneakActivated) {
                if (sneakActivated.canActivateSneak(event, playerData)
                        && playerData.getPlayerAbilities().tryUse(ability)) {
                    sneakActivated.uponSneak(event, playerData);
                }
            }
        }
    }
}
