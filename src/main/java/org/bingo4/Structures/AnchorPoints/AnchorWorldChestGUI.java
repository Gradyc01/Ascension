package org.bingo4.Structures.AnchorPoints;

import org.bingo4.Interfaces.AscensionBlockGUI;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Teams.Team;
import org.bingo4.Utility.TextUtil;
import org.bukkit.block.Block;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;

/** Management menu for an AnchorPoint. Travel selection now happens in the team's AnchorBox. */
public class AnchorWorldChestGUI extends AscensionBlockGUI {
//    private final ItemStack createAnchorPointItem;
    private final Team team;
    public AnchorWorldChestGUI(Team team, Block block) {
        super(block, 3, TextUtil.makeText(team.getName() + "'s Team Chest", TextUtil.DARK_PURPLE));
        this.team = team;
    }


    @Override
    public boolean interactWithBlock(PlayerData playerData, Block block, PlayerInteractEvent event) {
        playerData.getPlayerTeam().getTeam().getTeamBackpack().openInventory(playerData, block);
        return false;
    }


    @Override
    public void interactWithGUIButtons(InventoryClickEvent event) {
        //Hopefully nothing
    }
}
