package org.bingo4.Kits.Heroes;

import org.bingo4.Kits.ArmorItem;
import org.bingo4.Kits.KitItem;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.List;

public abstract class Kit {
    private final PlayerData playerData;
    private final List<ArmorItem> armorItems;
    private final List<KitItem> kitItems;
    private final String displayName;
    private final String key;
    private final ItemStack icon;

    public Kit(PlayerData playerData, List<KitItem> kitItems, List<ArmorItem> armorItems) {
        this.playerData = playerData;
        this.kitItems = Collections.unmodifiableList(kitItems);
        this.armorItems = Collections.unmodifiableList(armorItems);
        this.displayName = initDisplayName();
        this.key = initKey();
        this.icon = initIcon();
    }

    protected abstract ItemStack initIcon();
    protected abstract String initDisplayName();
    protected abstract String initKey();

    public PlayerData getPlayerData() {
        return playerData;
    }

    public List<ArmorItem> getArmorItems() {
        return armorItems;
    }

    public List<KitItem> getKitItems() {
        return kitItems;
    }

    public ItemStack getIcon() {
        return icon.clone();
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getKey() {
        return key;
    }
}
