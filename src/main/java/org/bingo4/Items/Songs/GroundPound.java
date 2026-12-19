package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Effects.GroundPoundEffects;
import org.bingo4.Interfaces.AbilityDamageHandler;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.List;
import java.util.Map;

import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.WHITE;
import static org.bingo4.Utility.TextUtil.parseLore;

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

    @Override
    public List<Component> getStoryLore() {
        return parseLore("Shock the ground");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "pull the ground in front of you, slamming it into your opponents.");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(12, Map.of());
    }
}
