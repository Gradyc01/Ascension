package org.bingo4.listeners.Combat;

import org.bingo4.Items.Uncraftable.Skulls.PlayerHead;
import org.bingo4.Player.Cooldowns.Death.PlayerDeath;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class onDeath extends PlayerCombat {
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        PlayerData victimData = PlayerUtil.getPlayerData(victim);
        String cause = "Unknown";
        if (victimData == null) return;

        victimData.getPlayerAbilities().processListener(ability -> ability.uponPlayerDeath(e, victimData));
        if (e.isCancelled()) return;

        e.setCancelled(true);
        PlayerDeath.getInstance().playerDied(victimData);
        if (plugin.getGameState().inGame()) {
            victimData.getPlayerStats().addDeaths(1);

            // Check the cause of damage when the player dies
            if (victim.hasMetadata(getDamageSourceKey())) {
                cause = victim.getMetadata(getDamageSourceKey()).getFirst().asString();
            }
            if (cause.equals(getPLAYER_DAMAGE())) {
                playerKillRewards(e, victimData);
                increaseKillCount(e);
            }
            List<ItemStack> droppedItems = deathDrops(e, victimData);
            showLostInventoryItemsMessage(victim, droppedItems);


            plugin.getServer().broadcast(e.deathMessage().color(TextUtil.DARK_RED));
            plugin.getLogger().info(victim.getName() + " died due to: " + cause);

//        victim.setExp(0);
            victim.setTotalExperience(0);
            ExperienceOrb entity = (ExperienceOrb) victim.getWorld().spawnEntity(victim.getLocation(), EntityType.EXPERIENCE_ORB);
            entity.setExperience((int) victim.getExp() / 2);
            // Remove the metadata after use

            victim.removeMetadata(getDamageSourceKey(), plugin);
        }
    }

    private void playerKillRewards(PlayerDeathEvent e, PlayerData victim) {
        Player v = victim.getPlayer();
        dropHead(e, v);
        ExperienceOrb entity = (ExperienceOrb) v.getWorld().spawnEntity(v.getLocation(), EntityType.EXPERIENCE_ORB);
        entity.setExperience(v.calculateTotalExperiencePoints() / 2);
        v.setExperienceLevelAndProgress(0);
    }

    private List<ItemStack> deathDrops(PlayerDeathEvent e, PlayerData victim) {
        Player v = victim.getPlayer();
        List<ItemStack> rewards = plugin.getSettingsUI().getSettings().getDeathDrops(e, victim);
        for (ItemStack item : rewards) {
            v.getWorld().dropItem(v.getLocation(), item);
        }
        return rewards;
    }

    private void increaseKillCount(PlayerDeathEvent e) {
        Entity entity = e.getDamageSource().getCausingEntity();
        if (entity instanceof Player) {
            PlayerData killer = PlayerUtil.getPlayerData((Player) entity);
            killer.getPlayerStats().addKill();
            addFinalAscensionTimer(killer, 60);
        }
    }

    private void dropHead(PlayerDeathEvent e, Player victim) {
        Entity entity = e.getDamageSource().getCausingEntity();
        ItemStack item = PlayerHead.getInstance().getResult(victim);
        ItemMeta meta = item.getItemMeta();
        if (entity instanceof Player) {
            Player p = (Player) entity;
            List<Component> lore = new ArrayList<>(List.of(
                    TextUtil.makeText("  Slain by " + p.getName(), TextUtil.RED, false, true)
            ));
            meta.lore(lore);
            item.setItemMeta(meta);
        }

        victim.getWorld().dropItem(victim.getLocation(), item);
    }

    private void showLostInventoryItemsMessage(Player victim, List<ItemStack> lostItems) {
        Component text = TextUtil.makeText("  Items lost: ", TextUtil.BLUE);
        for (ItemStack item : lostItems) {
            text = text.append(TextUtil.makeText("\n   ")
                    .append(TextUtil.displayNameNoBrackets(item))
                    .append(TextUtil.makeText(" x" + item.getAmount(), TextUtil.GRAY)));
        }
        victim.sendMessage(text);
    }
}
