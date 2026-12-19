package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Effects.IronVortexEffects;
import org.bingo4.Interfaces.AbilityDamageHandler;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.WHITE;
import static org.bingo4.Utility.TextUtil.parseLore;

public class IronVortex extends Active implements AbilityDamageHandler {
    public IronVortex() {
        super("Iron Vortex", "iron_vortex");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        new IronVortexEffects(playerData, 10, 3, 5);
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 21 * 20;
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.ANVIL);
        ItemMeta meta = item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.AQUA));
        meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }


    @Override
    public double setAbilityDamage(LivingEntity attacker, LivingEntity victim, boolean isPlayerVictim, boolean isPlayerAttacker) {
        if (isPlayerVictim) {
            return 5;
        }
        return 8;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("Get Over Here!!!");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "Pulled everyone to you giving them%c blindness%c and%c weakness%c for %c21 seconds%c.",
                WHITE, DARK_PURPLE, WHITE, DARK_PURPLE, AQUA, DARK_PURPLE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(21, Map.of());
    }

}
