package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.Map;

import static io.papermc.paper.datacomponent.DataComponentTypes.CUSTOM_NAME;
import static io.papermc.paper.datacomponent.DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE;
import static org.bingo4.Items.ItemKeyWord.DEATH;
import static org.bingo4.Utility.TextUtil.GOLD;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.EntityEffect.PROTECTED_FROM_DEATH;
import static org.bukkit.Material.TOTEM_OF_UNDYING;
import static org.bukkit.potion.PotionEffectType.ABSORPTION;
import static org.bukkit.potion.PotionEffectType.REGENERATION;
import static org.bukkit.potion.PotionEffectType.RESISTANCE;

public class PhoenixTotem extends Passive {
    public PhoenixTotem() {
        super("Rise from the Ashes", "phoenix_totem");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        player.playEffect(PROTECTED_FROM_DEATH);
        player.setHealth(4);
        player.addPotionEffect(new PotionEffect(RESISTANCE, 3 * 20, 4, true));
        player.addPotionEffect(new PotionEffect(REGENERATION, 14 * 20, 1, true));
        player.addPotionEffect(new PotionEffect(ABSORPTION, 30 * 20, 3, true));
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 240 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("<b>%c RISE!!!</b>", GOLD);
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(DEATH, "revive");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(300, Map.of());
    }

    @Override
    public void uponPlayerDeath(PlayerDeathEvent event, PlayerData playerData) {
        if (playerData.getPlayerAbilities().tryUse(this)) {
            uponUse(playerData, getResult());
            event.setCancelled(true);
        }
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(TOTEM_OF_UNDYING);
        item.setData(CUSTOM_NAME, TextUtil.makeText(getDisplayName(), TextUtil.YELLOW));
        item.setData(ENCHANTMENT_GLINT_OVERRIDE, true);
        generateUniqueModelNumber(item);
        return item;
    }
}
