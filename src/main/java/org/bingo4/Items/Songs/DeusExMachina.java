package org.bingo4.Items.Songs;

import org.bingo4.Effects.DeusExMachinaEffects;
import org.bingo4.Interfaces.ConsumableHandler;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.awt.*;

public class DeusExMachina extends Ability implements ConsumableHandler {
    public DeusExMachina() {
        super("Deus Ex Machina", "deus_ex_machina");
        registerItem();
    }

    @Override
    public ItemStack getItem() {
        return getResult();
    }

    @Override
    public boolean uponEat(PlayerItemConsumeEvent event, ItemStack item, PlayerData pD) {
        if (!pD.getPlayerAbilities().tryUse(this, item, true)) return false;
        uponUse(pD, item);
        return true;
    }

    @Override
    public void registerItem() {
        addItem(getItem(), this);
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        new DeusExMachinaEffects(playerData, 15);
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 100;
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.OMINOUS_BOTTLE);
        ItemMeta meta = item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.GOLD));
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }
}
