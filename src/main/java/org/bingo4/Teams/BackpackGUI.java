package org.bingo4.Teams;

import org.bingo4.Interfaces.AscensionGUI;
import org.bingo4.Structures.AnchorPoints.AnchorPoint;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Lidded;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Management menu for an AnchorPoint. Travel selection now happens in the team's AnchorBox. */
public class BackpackGUI extends AscensionGUI {
//    private final ItemStack createAnchorPointItem;
    private final Team team;
    private final Map<UUID, Block> chestMap;
    public BackpackGUI(Team team) {
        super(team.getLeader(), 3, TextUtil.makeText(team.getName() + "'s Team Chest", TextUtil.DARK_PURPLE));
        this.team = team;
        this.chestMap = new HashMap<>();
    }

    @Override
    public void open(Player p) {
        super.open(p);
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_COPPER_CHEST_OPEN, 4F, 1F);

    }

    public void open(Player player, Block block) {
        open(player);
        chestMap.put(player.getUniqueId(), block);
        if (block.getState() instanceof Lidded lidded) {
            lidded.open();
        }
    }

    @Override
    public void interactWithGUIButtons(InventoryClickEvent event) {

    }

    @Override
    public boolean runWhenCloseGUI(InventoryCloseEvent event) {
        Block block = chestMap.get(event.getPlayer().getUniqueId());
        if (block != null && block.getState() instanceof Lidded lidded) {
            lidded.close();
        }
        return super.runWhenCloseGUI(event);
    }
}
