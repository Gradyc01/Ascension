package org.bingo4.Kits.GUIs;

import net.kyori.adventure.sound.Sound;
import org.bingo4.Interfaces.AscensionMenuGUI;
import org.bingo4.Kits.Heroes.Kit;
import org.bingo4.MainMenuUI.Kits.KitsGUI;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerKits;
import org.bingo4.Utility.SoundUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

import static net.kyori.adventure.sound.Sound.sound;
import static org.bukkit.Sound.BLOCK_CHEST_OPEN;

public class KitGUI extends AscensionMenuGUI {
    private final ItemStack selectButton;
    private final ItemStack editButton;
    private final Kit kit;

    public KitGUI(PlayerData playerData, Kit kit) {
        super(playerData, 6, TextUtil.makeText(kit.getFullDisplayName(), TextUtil.AQUA), true);
        this.kit = kit;
        this.selectButton = initSelectButton();
        this.editButton = initEditButton();
        inventory.setItem(13, kit.getIcon());
        inventory.setItem(22, selectButton);
        inventory.setItem(50, editButton);
        inventory.setItem(48, goBackItem());
        playerHeadButton(49);
    }

    private Map<ItemStack, Kit> renderKit(PlayerData playerData) {
//        PlayerKits playerKits = playerData.getPlayerKits();
//        Map<ItemStack, Kit> map = new HashMap<>();
//        for (Kit kit : playerKits.getKits()) {
//            map.put(kit.getIcon(), kit);
//            inventory.setItem(19, kit.getIcon());
//        }
//        return map;
        return null;
    }

    @Override
    public void interactWithGUIButtons(InventoryClickEvent event) {
        PlayerKits playerKits = playerData.getPlayerKits();
        ItemStack item = event.getCurrentItem();
        if (item == null) return;
        if (item.equals(goBackItem())) {
            new KitsGUI(playerData);
        } else if (item.equals(selectButton)) {
            playerKits.setCurrentlySelectedKit(kit);
            new KitsGUI(playerData);

            SoundUtil.playHighPitchPling(player);
            playerData.getPlayerScoreboard().update();
            player.sendMessage(TextUtil.makeText("You have selected the ", TextUtil.GREEN)
                    .append(TextUtil.makeText(kit.getFullDisplayName(), TextUtil.GOLD)));
        } else if (item.equals(editButton)) {
            new EditKitGUI(playerData, kit);
            player.playSound(sound(BLOCK_CHEST_OPEN, Sound.Source.MASTER, 1f, 1f), Sound.Emitter.self());
        }
    }

    private ItemStack initSelectButton() {
        return initExplainerItem(Material.GREEN_TERRACOTTA, List.of(), TextUtil.makeText("Select", TextUtil.GREEN));
    }

    private ItemStack initEditButton() {
        return initExplainerItem(Material.ANVIL, List.of(), TextUtil.makeText("Edit Songs", TextUtil.GREEN));
    }
}
