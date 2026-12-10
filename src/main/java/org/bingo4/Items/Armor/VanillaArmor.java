package org.bingo4.Items.Armor;

import org.bingo4.Items.CustomItem;

public abstract class VanillaArmor extends CustomItem {
    public VanillaArmor(String displayName, String key) {
        this(displayName, key, true);
    }

    public VanillaArmor(String displayName, String key, boolean removeVanillaRecipe) {
        super(displayName, key, false, removeVanillaRecipe);
    }
}
