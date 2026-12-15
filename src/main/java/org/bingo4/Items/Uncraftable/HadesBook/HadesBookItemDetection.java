package org.bingo4.Items.Uncraftable.HadesBook;

import org.bingo4.Mobs.ItemDisplayDetection;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import static org.bingo4.Items.ItemList.HADES_BOOK;

public class HadesBookItemDetection extends ItemDisplayDetection {
    public HadesBookItemDetection(Location location) {
        super(location, HADES_BOOK.item().getResult());
    }

    @Override
    protected void uponPlayerWalkIn(Player player) {
        PlayerData playerData = PlayerUtil.getPlayerData(player);
        if (playerData == null) return;
        PlayerUtil.giveItem(player, HADES_BOOK.item().getResult(playerData));
        this.remove(RemovalReason.KILLED);
    }
}
