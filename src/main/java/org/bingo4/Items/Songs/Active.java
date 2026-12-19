package org.bingo4.Items.Songs;

import org.bingo4.Interfaces.ItemClick;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public abstract class Active extends Ability implements ItemClick {
    public Active(String displayName, String key, int maxCharges) {
        super(displayName, key, maxCharges);
        registerItem();
    }

    public Active(String displayName, String key) {
        this(displayName, key, 1);
    }


    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        ItemStack item = e.getItem();
        if (item == null) return false;
        if (!e.getAction().isRightClick()) return false;
        // PlayerAbilities validates ownership + charges, spends the charge, starts the
        // recharge cooldown and updates the item.
        if (!pD.getPlayerAbilities().tryUse(this, item, true)) return false;
        uponUse(pD, item);
        return true;
    }

    @Override
    public ItemStack getItem() {
        return getResult();
    }

    @Override
    public void registerItem() {
        addItem(getItem(), this);
    }



}
