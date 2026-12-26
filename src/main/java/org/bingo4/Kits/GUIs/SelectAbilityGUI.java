package org.bingo4.Kits.GUIs;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import org.bingo4.Interfaces.AscensionMenuGUI;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Kits.Kits.Kit;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.SoundUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.bingo4.Utility.TextUtil.emptyText;
import static org.bukkit.Material.BLACK_STAINED_GLASS_PANE;

public class SelectAbilityGUI extends AscensionMenuGUI {

    private final int abilityNumber;
    private final Ability selectedAbility;
    private final List<Ability> abilityList;
    private final Map<ItemStack, Ability> abilityMap;
    private final Kit kit;
    private static final int[] indices = {31, 30, 32, 40, 39, 41, 29, 33, 38, 42, 28, 34};
    private static final int[] poolIndices = {18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 35, 36, 44, 45, 46, 47,
            48, 49, 50, 51, 52, 53};

    public SelectAbilityGUI(PlayerData playerData, Kit kit, int abilityNumber) {
        super(playerData, 6, TextUtil.makeText("Choose a Song"), true);
        this.abilityNumber = abilityNumber;
        this.abilityList = kit.getAllAbilities(abilityNumber);
        this.selectedAbility = kit.getSelectedAbility(abilityNumber).getAbility();
        this.kit = kit;
        this.abilityMap = renderAbilities();
        renderAbilityPool();
        inventory.setItem(48, goBackItem());
        playerHeadButton(49);
    }

    private Map<ItemStack, Ability> renderAbilities() {
        inventory.setItem(13, selectedAbility.getResult());
        List<Ability> abilities = new ArrayList<>(abilityList);
        Map<ItemStack, Ability> map = new HashMap<>();
        for (int index : indices) {
            if (abilities.isEmpty()) {
                return map;
            }
            Ability ability = abilities.removeFirst();
            ItemStack item = ability.getResult();
            item.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, ability.equals(selectedAbility));
            item.setData(DataComponentTypes.LORE, ItemLore.lore(ability.getUsageLore()));

            inventory.setItem(index, item);
            if (!ability.equals(selectedAbility)) map.put(item, ability);

        }
        return map;
    }

    private void renderAbilityPool() {
        ItemStack item = initExplainerItem(BLACK_STAINED_GLASS_PANE, List.of(), emptyText());
        for (int index : poolIndices) {
            inventory.setItem(index, item);
        }
    }



    @Override
    public void interactWithGUIButtons(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        if (item == null) return;
        if (item.equals(goBackItem())) {
            new KitGUI(playerData, kit);
        } else if (abilityMap.containsKey(item)) {
            Ability ability = abilityMap.get(item);
            kit.setSelectedAbilities(abilityNumber, ability);
            new EditKitGUI(playerData, kit);
            SoundUtil.playHighPitchPling(player);
        }
    }
}
