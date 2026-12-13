package org.bingo4.Kits;

import org.bingo4.Kits.Heroes.Default;
import org.bingo4.Kits.Heroes.Kit;
import org.bingo4.Player.Data.PlayerData;

public enum KitList {
    KIT("default");


    private final String name;
    KitList(String kitName) {
        this.name = kitName;
    }

    public String getName() {
        return name;
    }

    public static Kit createKit(PlayerData playerData, KitList kit) {
        return switch (kit) {
            case KIT -> new Default(playerData);
        };
    }

}
