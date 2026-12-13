package org.bingo4.Player.Data;

import org.bingo4.Kits.Heroes.Default;
import org.bingo4.Kits.Heroes.Kit;

import java.util.ArrayList;
import java.util.List;

public class PlayerKits {

    private final List<Kit> kits;
    private Kit currentlySelectedKit;

    public PlayerKits(PlayerData playerData) {
        kits = getKitsForPlayer(playerData);
        currentlySelectedKit = kits.getFirst();
    }

    public List<Kit> getKits() {
        return kits;
    }

    public Kit getCurrentlySelectedKit() {
        return currentlySelectedKit;
    }

    public void setCurrentlySelectedKit(Kit currentlySelectedKit) {
        this.currentlySelectedKit = currentlySelectedKit;
    }

    //    private static String getCurrentlySelectedKit(PlayerData playerData) {
//        return "default";
//    }

    private static List<Kit> getKitsForPlayer(PlayerData playerData) {
        return new ArrayList<>(List.of(
                new Default(playerData)
        ));
    }

}
