package org.bingo4.Teams;

import net.kyori.adventure.text.Component;
import org.bingo4.Player.Cooldowns.CombatTimer;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class TeamBackpack {
//    private final Inventory inventory;
    private final BackpackGUI backpackGUI;
    private final Team team;
    /*Creates a team backpack from the Team team*/
    public TeamBackpack(Team team) {
        this.team = team;
        backpackGUI = new BackpackGUI(team);
//        inventory = Bukkit.createInventory(this.team.getLeader(),
//                3 * 9,
//                TextUtil.makeText(" Team " + team.getLeader().getName() + "'s Backpack", TextUtil.AQUA));
    }

    /*Opens the team backpack for Player playerData
    * Returns True if it was opened successfully or False otherwise*/
    public boolean openInventory(PlayerData playerData, Block block) {
        Player p = playerData.getPlayer();
        if (CombatTimer.getInstance().isOnCooldown(p)) {
            return false;
        }
        if (block == null) {
            backpackGUI.open(playerData.getPlayer());
        } else {
            backpackGUI.open(playerData.getPlayer(), block);
        }
//            p.openInventory(inventory);
//            p.playSound(p.getLocation(), Sound.BLOCK_CHEST_OPEN, 1f, 1f);
        TextUtil.broadcastMessage(
                TextUtil.makeText(p.getName() + " opened the team backpack", TextUtil.AQUA),
                team.getOtherTeamMembers(p));

            return true;
    }

    public boolean openInventory(PlayerData playerData) {
        return openInventory(playerData, null);
    }

    /*Closes the backpack permanently giving all items to the team Leader*/
//    public void shutdownBackpack() {
//        List<ItemStack> items = deleteBackpack();
//        if (!items.isEmpty()) {
//            Player leader = team.getLeader();
//            PlayerUtil.giveItem(leader, items);
//            Component itemText = TextUtil.topBorder(TextUtil.DARK_GRAY);
//            itemText = itemText.append(TextUtil.makeText("All Backpack Items have been given to " + leader.getName(), TextUtil.DARK_GREEN));
//            for (ItemStack item : items) {
//                itemText = itemText.append(TextUtil.makeText("\n  -", TextUtil.GRAY).append(item.displayName()));
//            }
//            itemText = itemText.append(TextUtil.bottomBorder(TextUtil.DARK_GRAY));
//            TextUtil.broadcastMessage(itemText, team.getTeamMembers());
//        }
//
//    }
//
//    private List<ItemStack> deleteBackpack() {
//        List<ItemStack> items = Arrays.stream(inventory.getContents()).filter(Objects::nonNull).toList();
//        inventory.clear();
//        inventory.close();
//        return items;
//    }
}
