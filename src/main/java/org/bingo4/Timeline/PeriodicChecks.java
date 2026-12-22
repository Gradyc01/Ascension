package org.bingo4.Timeline;

import org.bingo4.Bingo4;
import org.bingo4.General.Game.GameStates;
import org.bingo4.Items.CustomItemTags;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.bingo4.Items.CustomItemTags.ARMOR_ID;
import static org.bingo4.Items.CustomItemTags.getTagValue;

public class PeriodicChecks {
    private BukkitTask periodicTasks;
    private final Bingo4 plugin;
    private final int heightLimit = 75;
    private final Set<PlayerData> elytraCleared;
    private List<PlayerData> allPlayingPlayers;
    public PeriodicChecks() {
        plugin = Bingo4.getInstance();
        elytraCleared = new HashSet<>();
        allPlayingPlayers = new ArrayList<>();
    }

    public void start() {
        elytraCleared.clear();
        allPlayingPlayers = PlayerUtil.getAllPlayingPlayers();
        new BukkitRunnable() {
            @Override
            public void run() {
                startPeriodChecks();
            }
        }.runTaskLater(plugin, 5 * 20);
    }

    public void stop() {
        if (periodicTasks != null) periodicTasks.cancel();
    }

    private void startPeriodChecks() {
        if (periodicTasks != null) periodicTasks.cancel();
        if (!plugin.getGameState().inGame()) return;
//        int delay = switch (plugin.getGameState().getCurrentState()) {
//            case GameStates.GAME_ASCENSION, GameStates.GAME_FINAL_ASCENSION -> 5;
//            default -> 5;
//        };
        int delay = 5;
//        if (elytraCleared.size() != allPlayingPlayers.size()) {
//            delay = 1;
//        }
        periodicTasks = new BukkitRunnable() {
            @Override
            public void run() {
                TextUtil.debugText("Running Periodic Checks...");
                List<PlayerData> players = new ArrayList<>(allPlayingPlayers);
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (players.isEmpty()) {
                            cancel();
                            startPeriodChecks();
                            return;
                        }

                        PlayerData pD = players.getFirst();
                        if (pD.checkState(PlayerData.STATE_ALIVE)) {
//                            checkPlayerHeight(pD, false);
                            refreshPlayerMap(pD);
//                            if (!elytraCleared.contains(pD)) {
//                                removeStartingPlayerElytra(pD);
//                            }
                        }
                        players.remove(pD);
                    }
                }.runTaskTimer(plugin, 0, 10);

            }
        }.runTaskLater(plugin,  delay * 20);
    }

    private void checkPlayerHeight(PlayerData playerData, boolean warned) {
        Player player = playerData.getPlayer();
        Location loc = player.getLocation();
        int maxHeight = Integer.min(loc.getWorld().getHighestBlockAt(loc).getLocation().getBlockY() + heightLimit, 300);
        int delay = 1;
        if (player.getLocation().getY() > maxHeight && playerData.checkState(PlayerData.STATE_ALIVE)) {
            if (warned) {
                player.damage(2, DamageSource.builder(DamageType.OUT_OF_WORLD).build());
                TextUtil.debugText("Height of player is too high taking damage " +  player.getName());
                TextUtil.sendActionBar(player,
                        TextUtil.makeText("You are over the height limit!", TextUtil.RED),
                        20);
            } else {
                TextUtil.debugText("Height of player is too high warning being given " +  player.getName());
                player.sendMessage(TextUtil.makeText("You are over the height limit, you start taking damage in 15 seconds", TextUtil.RED));
                delay = 15;
            }
            new BukkitRunnable() {
                @Override
                public void run() {
                    checkPlayerHeight(playerData, true);
                }
            }.runTaskLater(plugin, delay * 20);
        } else if (warned) {
            player.sendMessage(TextUtil.makeText("You are now below the height limit", TextUtil.GREEN));
        }

    }

    private void refreshPlayerMap(PlayerData playerData) {
        playerData.getPlayerMapData().updateMapCenter();
    }

    private void removeStartingPlayerElytra(PlayerData playerData) {
        Player player = playerData.getPlayer();
        ItemStack chestplate = player.getEquipment().getChestplate();
        if (!player.getLocation().add(0, -1, 0).getBlock().getType().isAir() || playerData.getPlayerStats().getDeaths() > 0) {
            if (chestplate.getType().equals(Material.ELYTRA)) {
                playerData.getPlayerArmor().removeArmorPiece(getTagValue(chestplate, ARMOR_ID));
            }
            elytraCleared.add(playerData);
        }
    }

}
