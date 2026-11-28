package org.bingo4.Items.Uncraftable.HadesBook;

import org.bingo4.Mobs.ItemDisplayDetection;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class HadesBookItemDetection extends ItemDisplayDetection {
    public HadesBookItemDetection(Location location) {
        super(location, HadesBook.getInstance().getResult());
    }

    @Override
    protected void uponPlayerWalkIn(Player player) {
        PlayerData playerData = PlayerUtil.getPlayerData(player);
        if (playerData == null) return;
        PlayerUtil.giveItem(player, HadesBook.getInstance().getResult(playerData));
        this.remove(RemovalReason.KILLED);
    }
}
