package org.bingo4.Items.Songs;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemEnchantments;
import net.kyori.adventure.text.Component;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Items.ItemKeyWord;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Map;

import static io.papermc.paper.datacomponent.DataComponentTypes.CUSTOM_NAME;
import static io.papermc.paper.datacomponent.DataComponentTypes.ENCHANTMENTS;
import static io.papermc.paper.datacomponent.DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE;
import static io.papermc.paper.datacomponent.item.ItemEnchantments.itemEnchantments;
import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Items.ItemKeyWord.BLOCKING;
import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.GRAY;
import static org.bingo4.Utility.TextUtil.PINK;
import static org.bingo4.Utility.TextUtil.RED;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.Material.SUGAR;
import static org.bukkit.enchantments.Enchantment.PROTECTION;
import static org.bukkit.potion.PotionEffectType.ABSORPTION;
import static org.bukkit.potion.PotionEffectType.BLINDNESS;
import static org.bukkit.potion.PotionEffectType.REGENERATION;


public class CounterFlash extends Passive {
    public CounterFlash() {
        super("Counter Flash", "counter_flash");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        player.addPotionEffect(new PotionEffect(ABSORPTION, 5 * 20, 2, true));
        player.addPotionEffect(new PotionEffect(REGENERATION, 10 * 20, 1, true));
    }

    @Override
    public void uponBlockingAttackFromEntity(EntityDamageByEntityEvent event, PlayerData blocker, LivingEntity attacker, AttackType attackType, boolean isPlayerAttacker) {
        TextUtil.debugText(attackType.name());
        if (attackType.equals(PROJECTILE) && blocker.getPlayerAbilities().tryUse(this)) {
            uponUse(blocker, getResult()); //Positive effects
            attacker.addPotionEffect(new PotionEffect(BLINDNESS, 4 * 20, 1, true));
        }
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 20 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("%cOut Dueled", RED);
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(BLOCKING, "a projectile, gain %c Absorption & Regeneration%c " +
                        "whilst%c blinding%c your opponent",
                PINK, DARK_PURPLE, GRAY, DARK_PURPLE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(20, Map.of());
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(SUGAR);
        item.setData(ENCHANTMENT_GLINT_OVERRIDE, true);
        item.setData(CUSTOM_NAME, TextUtil.makeText(getDisplayName(), AQUA));
        item.setData(ENCHANTMENTS, itemEnchantments(Map.of(PROTECTION, 1)));
        generateUniqueModelNumber(item);
        return item;
    }
}
