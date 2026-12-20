package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Effects.DeusExMachinaEffects;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Interfaces.ConsumableHandler;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.awt.*;
import java.util.List;
import java.util.Map;

import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.GOLD;
import static org.bingo4.Utility.TextUtil.parseLore;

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

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (isPlayerVictim) {
            adjustCooldownByPercentageToTotal(attacker, 8);
        }
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        if (event.getEntity() instanceof Monster) {
            adjustCooldownByPercentageToTotal(playerData, 1);
        };
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("Embrace fear");
    }

    @Override
    public List<Component> getUsageLore() {
        return parseLore("Upon %c [Consumption] %c become invincible to damage and knockback for 15s", GOLD, DARK_PURPLE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(-1, Map.of(
                "Attacking Player", "+8%",
                "Killing Mob", "+1%"
        ));
    }

    @Override
    public boolean progressesWithTime() {
        return false;
    }
}
