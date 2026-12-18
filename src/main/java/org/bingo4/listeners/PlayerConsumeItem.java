package org.bingo4.listeners;

import org.bingo4.Interfaces.ConsumableHandler;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public class PlayerConsumeItem implements Listener {
    public PlayerConsumeItem() {

    }

    @EventHandler
    public void onPlayerConsume(PlayerItemConsumeEvent event) {
        if (event.getItem().getType().equals(Material.GOLDEN_APPLE)) {
            event.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 13 * 20, 1, true, true));
            return;
        }
        PlayerData playerData = PlayerUtil.getPlayerData(event.getPlayer());
        if (playerData == null) return;
        Set<ConsumableHandler> consumableHandlers = ConsumableHandler.findConsumable(event.getItem());
        if (consumableHandlers != null && !consumableHandlers.isEmpty()) {
            for (ConsumableHandler handler : consumableHandlers) {
                handler.uponEat(event, event.getItem(), playerData);
            }
        }
    }
}
