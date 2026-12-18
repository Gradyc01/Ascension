package org.bingo4.Items.Songs;

import org.bingo4.Effects.GroundPoundEffects;
import org.bingo4.Interfaces.AbilityDamageHandler;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class GroundPound extends Active implements AbilityDamageHandler {
    public GroundPound() {
        super("Ground Pound", "ground_pound");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        new GroundPoundEffects(playerData, 8, 5, 0.7, 1);
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 12 * 20;
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.STONE_SHOVEL);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.AQUA));
        meta.setEnchantmentGlintOverride(true);
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }


    @Override
    public double setAbilityDamage(LivingEntity attacker, LivingEntity victim, boolean isPlayerVictim, boolean isPlayerAttacker) {
        if (isPlayerVictim) {
            return 8;
        }
        return 12;
    }
}
