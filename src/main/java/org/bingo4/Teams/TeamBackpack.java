package org.bingo4.Teams;

import org.bingo4.Bingo4;
import org.bingo4.General.Game.GameStates;
import org.bingo4.Player.Cooldowns.CombatTimer;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class TeamBackpack {
    private final Inventory inventory;
    private final Team team;
    /*Creates a team backpack from the Team team*/
    public TeamBackpack(Team team) {
        this.team = team;
        inventory = Bukkit.createInventory(this.team.getLeader(),
                3 * 9,
                TextUtil.makeText(" Team " + team.getLeader().getName() + "'s Backpack", TextUtil.AQUA));
    }

    /*Opens the team backpack for Player playerData
    * Returns True if it was opened successfully or False otherwise*/
    public boolean openInventory(PlayerData playerData) {
        Player p = playerData.getPlayer();
//        if (Bingo4.getInstance().getGameState().checkState(GameStates.GAME_BEFORE_GRACE)) {
            if (CombatTimer.getInstance().isOnCooldown(p)) {
                return false;
            }
            p.openInventory(inventory);
            p.playSound(p.getLocation(), Sound.BLOCK_CHEST_OPEN, 1f, 1f);
            TextUtil.broadcastMessage(
                    TextUtil.makeText(p.getName() + " opened the team backpack", TextUtil.AQUA),
                    team.getOtherTeamMembers(p));
            return true;
//        }
//        TextUtil.errorMessage(p, "You can not use the team backpack at this moment");
//        return false;
    }

    /*Closes the backpack permanently giving all items to the team Leader*/
    public void shutdownBackpack() {
        List<ItemStack> items = deleteBackpack();
        if (!items.isEmpty()) {
            Player leader = team.getLeader();
            PlayerUtil.giveItem(leader, items);
            Component itemText = TextUtil.topBorder(TextUtil.DARK_GRAY);
            itemText = itemText.append(TextUtil.makeText("All Backpack Items have been given to " + leader.getName(), TextUtil.DARK_GREEN));
            for (ItemStack item : items) {
                itemText = itemText.append(TextUtil.makeText("\n  -", TextUtil.GRAY).append(item.displayName()));
            }
            itemText = itemText.append(TextUtil.bottomBorder(TextUtil.DARK_GRAY));
            TextUtil.broadcastMessage(itemText, team.getTeamMembers());
        }

    }

    private List<ItemStack> deleteBackpack() {
        List<ItemStack> items = Arrays.stream(inventory.getContents()).filter(Objects::nonNull).toList();
        inventory.clear();
        inventory.close();
        return items;
    }
}
