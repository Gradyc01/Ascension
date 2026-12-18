package org.bingo4.listeners;

import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;

/**
 * Safety net: falling blocks tagged with TAG are purely visual and must never turn into real blocks.
 * Register this once in your plugin's onEnable.
 */
public class VisualBlockListener implements Listener {
    public static final String TAG = "bingo4_visual_block";

    @EventHandler(ignoreCancelled = true)
    public void onChangeBlock(EntityChangeBlockEvent event) {
        if (event.getEntity() instanceof FallingBlock fb && fb.getScoreboardTags().contains(TAG)) {
            event.setCancelled(true);
            if (!event.getTo().isAir()) fb.remove(); // landing attempt (not the spawn-time block removal)
        }
    }
}
