package org.bingo4.Items.Songs;

import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static net.kyori.adventure.sound.Sound.Source.MASTER;
import static net.kyori.adventure.sound.Sound.sound;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.GOLD;
import static org.bingo4.Utility.TextUtil.YELLOW;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.Sound.ENTITY_PLAYER_BURP;

public class Cornucopia extends Active {
    public Cornucopia() {
        super("Cornucopia", "cornucopia", 3);
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.GOLDEN_CARROT);
        ItemMeta meta = item.getItemMeta();
        FoodComponent foodComponent = meta.getFood();
        foodComponent.setCanAlwaysEat(true);
        foodComponent.setNutrition(0);
        meta.setFood(foodComponent);
        List<Component> lore = new ArrayList<>(
                List.of(TextUtil.makeText("  Regeneration I (00:15)", DARK_PURPLE))
        );
        meta.lore(lore);
        meta.setEnchantmentGlintOverride(true);
        meta.displayName(TextUtil.makeText(DISPLAY_NAME, TextUtil.YELLOW));
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 15 * 20, 0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 5 * 20, 0));
        player.setCooldown(item, 15 * 20);
        player.playSound(sound(ENTITY_PLAYER_BURP, MASTER, 1f, 1f), Sound.Emitter.self());
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 45 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("  Regeneration I (00:15)\n" +
                "  Saturation I (00:05)");
    }

    @Override
    public List<Component> getUsageLore() {
        return parseLore("Upon %c [Right Click] %c gain Regeneration I"
                + " for 15 seconds and Saturation I for 5 seconds", GOLD, DARK_PURPLE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(45, Map.of());
    }
}
