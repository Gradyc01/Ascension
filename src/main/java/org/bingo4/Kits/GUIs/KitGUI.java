package org.bingo4.Kits.GUIs;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import org.bingo4.Interfaces.AscensionMenuGUI;
import org.bingo4.Kits.AbilityItem;
import org.bingo4.Kits.Kits.Kit;
import org.bingo4.MainMenuUI.Kits.KitsGUI;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerKits;
import org.bingo4.Utility.SoundUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Arrays.stream;
import static net.kyori.adventure.sound.Sound.sound;
import static org.bukkit.Sound.BLOCK_CHEST_OPEN;

public class KitGUI extends AscensionMenuGUI {
    private final ItemStack selectButton;
    private final ItemStack editButton;
    private final Map<ItemStack, AbilityItem> abilityMap;
    private final Kit kit;
    private static final int[] indices = {31, 30, 32, 40, 39, 41, 29, 33, 38, 42};

    public KitGUI(PlayerData playerData, Kit kit) {
        super(playerData, 6, TextUtil.makeText(kit.getFullDisplayName(), TextUtil.AQUA), true);
        this.kit = kit;
        this.selectButton = initSelectButton();
        this.editButton = initEditButton();
        inventory.setItem(13, kit.getIcon());
        if (!playerData.getPlayerKits().getCurrentlySelectedKit().equals(kit)) {
            inventory.setItem(22, selectButton);
        }
        inventory.setItem(50, editButton);
        inventory.setItem(48, goBackItem());
        abilityMap = renderKit(playerData);
        playerHeadButton(49);
    }

    private Map<ItemStack, AbilityItem> renderKit(PlayerData playerData) {
        Map<ItemStack, AbilityItem> map = new HashMap<>();
        int index = 0;
        int[] indices = java.util.Arrays.copyOfRange(KitGUI.indices, 0, kit.getSelectedAbilities().size());
        indices = stream(indices).sorted().toArray();
        for (AbilityItem ability : kit.getSelectedAbilities()) {
            ItemStack item = ability.getAbilityItem(true, true, true);
            List<Component> lore = item.getItemMeta().lore() == null ? new ArrayList<>() : item.getItemMeta().lore();
            lore.add(TextUtil.emptyText());
            lore.add(TextUtil.makeText("CLICK TO CHANGE ABILITY", TextUtil.YELLOW, true, false));
            item.setData(DataComponentTypes.LORE, ItemLore.lore(lore));

            map.put(item, ability);
            inventory.setItem(indices[index++], item);
        }
        return map;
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
        } else if (abilityMap.containsKey(item)) {
            new SelectAbilityGUI(playerData, kit, abilityMap.get(item).getAbilityNumber());
        }
    }

    private ItemStack initSelectButton() {
        return initExplainerItem(Material.GREEN_TERRACOTTA, List.of(), TextUtil.makeText("Select", TextUtil.GREEN));
    }

    private ItemStack initEditButton() {
        return initExplainerItem(Material.ANVIL, List.of(), TextUtil.makeText("Edit Songs", TextUtil.GREEN));
    }
}
