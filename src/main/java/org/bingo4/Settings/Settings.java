package org.bingo4.Settings;

import org.bingo4.General.Game.GameSequences;
import org.bingo4.General.Game.Start.Sequences.*;
import org.bingo4.Items.CustomItemTags;
import org.bingo4.Items.Uncraftable.ShardOfTheFallen;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Timeline.Timeline;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.List;

import static org.bingo4.Items.CustomItemTags.LOCKED_INVENTORY;
import static org.bingo4.Items.CustomItemTags.LOCKED_SLOT;

public abstract class Settings {
    private final int worldBorderSize;
    private final Timeline timeline;
    private final List<GameSequences> sequence;
    private final List<Integer> itemDistribution; // Easy | Medium | Hard | Custom
    private final String name;
    private final int startingAscensionTimer;
    private final int bingoLinesRequirement;
    private final int teamSize;
    private final boolean countsTowardLeaderboards;
    private final int ascensionsBeforeFinal;
    /*Settings controls the settings of the Game
    * This includes:
    *   World Border Size
    *   The timeline
    *   The Starting Sequence
    *   The itemDistribution
    *   The Name of this particular setting
    *   How much the Bingo4 Requirement and Timer are
    *   Team Size*/
    public Settings(String name,
                    int worldBorderSize,
                    int bingoLinesRequirement,
                    Timeline timeline,
                    boolean countsTowardLeaderboards) {
        this(name, worldBorderSize, bingoLinesRequirement, timeline, 300, 5, countsTowardLeaderboards);
    }

    public Settings(String name,
                    int worldBorderSize,
                    int bingoLinesRequirement,
                    Timeline timeline,
                    int startingAscensionTimer,
                    int teamSize,
                    boolean countsTowardLeaderboards) {
        this.name = name;
        this.worldBorderSize = worldBorderSize;
        this.timeline = timeline;
        this.itemDistribution = initItemDistribution();
        this.bingoLinesRequirement = bingoLinesRequirement;
        this.startingAscensionTimer = startingAscensionTimer;
        this.teamSize = teamSize;
        this.sequence = initSequence();
        this.countsTowardLeaderboards = countsTowardLeaderboards;
        this.ascensionsBeforeFinal = 4;
    }

    protected Settings(String name,
                       int worldBorderSize,
                       int bingoLinesRequirement,
                       Timeline timeline,
                       int startingAscensionTimer,
                       List<Integer> itemDistribution,
                       int teamSize,
                       boolean countsTowardLeaderboards) {
        this.name = name;
        this.worldBorderSize = worldBorderSize;
        this.timeline = timeline;
        this.itemDistribution = itemDistribution;
        this.startingAscensionTimer = startingAscensionTimer;
        this.bingoLinesRequirement = bingoLinesRequirement;
        this.teamSize = teamSize;
        this.countsTowardLeaderboards = countsTowardLeaderboards;
        this.ascensionsBeforeFinal = 4;

        this.sequence = initSequence();
    }

    /*Returns the default initial starting sequence*/
    protected List<GameSequences> initSequence() {
        return new ArrayList<>(List.of(
                new ResetPlayers(),
                new SetWorldBorder(worldBorderSize),
                new SpreadPlayers(worldBorderSize),
                new InitBingoBoard(itemDistribution),
                new TimelineConfigurations(),
                new MapConfigurations(),
                new TextSequence(),
                new ResetWorld(),
                new LaunchSequence()
        ));
    }

    /*Returns the default item distribution
    * List of Integers must be size of 4 and sums up to 25*/
    protected List<Integer> initItemDistribution() {
        return new ArrayList<>(List.of(
                25,
                25,
                15,
                0
        ));
    }

    /**
     * What a player victim drops to the floor when killed.
     * Drops the base rewards plus 10% (rounded up) of every item that isn't protected
     * by a custom item tag. The dropped amount is also removed from the victim's inventory.
     * Returns a list of ItemStacks
     * @param e - PlayerDeathEvent
     * @param victim - The victim
     * @return - A list of ItemStack that is the "reward"
     */
    public List<ItemStack> getDeathDrops(PlayerDeathEvent e, PlayerData victim) {
        List<ItemStack> drops = new ArrayList<>();

        PlayerInventory inv = victim.getPlayer().getInventory();
        ItemStack[] contents = inv.getContents();

        // Same for every item, so check it once
        boolean dropEverything = victim.checkState(PlayerData.STATE_DEAD, PlayerData.STATE_SPECTATING);

        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack item = contents[slot];
            if (item == null || item.getType().isAir()) continue;

            // Protected items are never dropped
            if (CustomItemTags.hasTag(item, LOCKED_INVENTORY, LOCKED_SLOT)) continue;

            // Full drop: vanishing curse items, or everything if the victim is dead/spectating
            if (dropEverything || item.getEnchantments().get(Enchantment.VANISHING_CURSE) != null ) {
                drops.add(item.clone());
                inv.setItem(slot, null);
                continue;
            }

            int amount = item.getAmount();

            // A lone item is only dropped if it's stackable
            if (amount <= 1 /*&& item.getMaxStackSize() == 1*/) continue;

            int dropAmount = Math.floorDiv(amount, 10);

            if (dropAmount <= 0) continue;

            ItemStack drop = item.clone();
            drop.setAmount(dropAmount);
            drops.add(drop);

            int remaining = amount - dropAmount;
            if (remaining <= 0) {
                inv.setItem(slot, null);
            } else {
                ItemStack left = item.clone();
                left.setAmount(remaining);
                inv.setItem(slot, left);
            }
        }
        return drops;
    }

    public boolean isCountTowardsLeaderboards() {
        return countsTowardLeaderboards;
    }

    public int getWorldBorderSize() {
        return worldBorderSize;
    };

    public Timeline getTimeline() {
        return timeline;
    }

    public int getStartingAscensionTimer() {
        return startingAscensionTimer;
    }

    public List<GameSequences> getSequence() {
        return sequence;
    }

    public List<Integer> getItemDistribution() {
        return itemDistribution;
    }

    public String getName() {
        return name;
    }

    public int getAscensionsBeforeFinal() {
        return ascensionsBeforeFinal;
    }

    public int getBingoLinesRequirement() {
        return bingoLinesRequirement;
    }

    public int getTeamSize() {
        return teamSize;
    }

    public boolean isReseedAfterGame() {
        return true;
    }
}
