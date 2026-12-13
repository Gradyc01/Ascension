package org.bingo4.listeners;

import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Structures.AnchorPoints.AnchorBox;
import org.bingo4.Structures.AnchorPoints.AnchorWorld;
import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

/** Routes precise right-clicks on AnchorBox map frames to their owning AnchorBox. */
public final class AnchorMapInteractionListener implements Listener {

    private final Bingo4 plugin = Bingo4.getInstance();

    @EventHandler
    public void onAnchorMapClick(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame frame)) return;

        AnchorWorld anchorWorld = plugin.getAnchorWorld();
        if (anchorWorld == null) return;

        AnchorBox anchorBox = anchorWorld.getAnchorBox(frame);
        if (anchorBox == null) return;

        // Never let vanilla take, rotate, or remove a map managed by an AnchorBox.
        event.setCancelled(true);
        PlayerData playerData = PlayerUtil.getPlayerData(event.getPlayer());
        anchorBox.handleMapClick(event, playerData);
    }

//    @EventHandler
//    public void onChestClick(PlayerInteractEvent event) {
//        if (event.getClickedBlock() == null || !event.getClickedBlock().getType().equals(Material.COPPER_CHEST)) return;
//
//        AnchorWorld anchorWorld = plugin.getAnchorWorld();
//        if (anchorWorld == null || event.getPlayer().getWorld().equals(anchorWorld.getWorld())) return;
//
//        PlayerData playerData = PlayerUtil.getPlayerData(event.getPlayer());
//        if (playerData == null) return;
//        event.setCancelled(true);
//        playerData.getPlayerTeam().getTeam().getTeamBackpack().openInventory(playerData);
//    }

    @EventHandler
    public void protectAnchorWorldBlocks(BlockBreakEvent event) {
        AnchorWorld anchorWorld = plugin.getAnchorWorld();
        if (anchorWorld != null && event.getBlock().getWorld().equals(anchorWorld.getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void protectAnchorWorldPlacement(BlockPlaceEvent event) {
        AnchorWorld anchorWorld = plugin.getAnchorWorld();
        if (anchorWorld != null && event.getBlock().getWorld().equals(anchorWorld.getWorld())) {
            event.setCancelled(true);
        }
    }

}
