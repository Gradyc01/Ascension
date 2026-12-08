package org.bingo4.listeners;

import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.inventory.FurnaceStartSmeltEvent;

public class FastSmelt implements Listener {
    @EventHandler
    public void onFurnaceSmelt(FurnaceStartSmeltEvent event) {
        Furnace furnace = (Furnace) event.getBlock().getState();

        event.setTotalCookTime(event.getTotalCookTime() / 40);
    }

    @EventHandler
    public void onFurnaceBurn(FurnaceBurnEvent event) {
        Furnace furnace = (Furnace) event.getBlock().getState();

        event.setBurnTime(Math.max(10, event.getBurnTime() / 40));
    }
}
