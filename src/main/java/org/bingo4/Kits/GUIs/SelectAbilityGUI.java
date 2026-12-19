package org.bingo4.Kits.GUIs;

import io.papermc.paper.datacomponent.DataComponentTypes;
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

public class SelectAbilityGUI extends AscensionMenuGUI {

    private final int abilityNumber;
    private final Ability selectedAbility;
    private final List<Ability> abilityList;
    private final Map<ItemStack, Ability> abilityMap;
    private final Kit kit;
    private static final int[] indices = {22, 21, 23, 31, 30, 32, 20, 24, 29, 33};

    public SelectAbilityGUI(PlayerData playerData, Kit kit, int abilityNumber) {
        super(playerData, 6, TextUtil.makeText("Choose a Song"), true);
        this.abilityNumber = abilityNumber;
        this.abilityList = kit.getAllAbilities(abilityNumber);
        this.selectedAbility = kit.getSelectedAbility(abilityNumber).getAbility();
        this.kit = kit;
        this.abilityMap = renderAbilities();
        inventory.setItem(48, goBackItem());
        playerHeadButton(49);
    }

    private Map<ItemStack, Ability> renderAbilities() {
        List<Ability> abilities = new ArrayList<>(abilityList);
        Map<ItemStack, Ability> map = new HashMap<>();
        for (int index : indices) {
            if (abilities.isEmpty()) {
                return map;
            }
            Ability ability = abilities.removeFirst();
            ItemStack item = ability.getResult();
            item.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, ability.equals(selectedAbility));

            inventory.setItem(index, item);
            if (!ability.equals(selectedAbility)) map.put(item, ability);

        }
        return map;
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
            new KitGUI(playerData, kit);
            SoundUtil.playHighPitchPling(player);
        }
    }
}
