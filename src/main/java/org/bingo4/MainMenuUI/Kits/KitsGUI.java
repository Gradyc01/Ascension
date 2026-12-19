package org.bingo4.MainMenuUI.Kits;

import org.bingo4.Interfaces.AscensionMenuGUI;
import org.bingo4.Kits.GUIs.KitGUI;
import org.bingo4.Kits.Kits.Kit;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerKits;
import org.bingo4.Utility.TextUtil;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

import static io.papermc.paper.datacomponent.DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE;

public class KitsGUI extends AscensionMenuGUI {

    private final Map<ItemStack, Kit> kitMap;
    private static final int[] indices = {22, 21, 23, 31, 30, 32, 20, 24, 29, 33};

    public KitsGUI(PlayerData playerData) {
        super(playerData, 6, TextUtil.makeText("Songs of Legends", TextUtil.AQUA), true);
        kitMap = renderKits(playerData);
    }

    private Map<ItemStack, Kit> renderKits(PlayerData playerData) {
        PlayerKits playerKits = playerData.getPlayerKits();
        Map<ItemStack, Kit> map = new HashMap<>();
        int index = 0;
        for (Kit kit : playerKits.getKits()) {
            ItemStack icon = kit.getIcon();
            if (playerKits.getCurrentlySelectedKit().equals(kit)) {
                icon.setData(ENCHANTMENT_GLINT_OVERRIDE, true);
            }
            map.put(icon, kit);
            inventory.setItem(indices[index++], icon);
        }
        return map;
    }

    @Override
    public void interactWithGUIButtons(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        if (item == null) return;
        if (kitMap.containsKey(item)) {
            new KitGUI(playerData, kitMap.get(item));
        }
    }
}
