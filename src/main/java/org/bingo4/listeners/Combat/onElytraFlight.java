package org.bingo4.listeners.Combat;

import org.bingo4.General.Game.GameStates;
import org.bingo4.Interfaces.SneakActivated;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;

import static org.bingo4.General.Game.GameStates.GAME_LOADING;
import static org.bingo4.Items.CustomItemTags.ARMOR_ID;
import static org.bingo4.Items.CustomItemTags.getTagValue;

public class onElytraFlight extends PlayerCombat {
    @EventHandler
    public void onPlayerElytra(EntityToggleGlideEvent event) {
        if (!event.isGliding() && event.getEntity() instanceof Player player && !plugin.getGameState().checkState(GAME_LOADING)) {
            ItemStack chestplate = player.getEquipment().getChestplate();
            PlayerData playerData = PlayerUtil.getPlayerData(player);
            if (playerData != null && chestplate.getType().equals(Material.ELYTRA)) {
                playerData.getPlayerArmor().removeArmorPiece(getTagValue(chestplate, ARMOR_ID));
            }
        }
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
