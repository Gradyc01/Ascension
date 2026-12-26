package org.bingo4.Items.Songs;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.text.Component;
import net.minecraft.world.phys.Vec3;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Items.ItemList;
import org.bingo4.Mobs.ThrowableItem;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.ItemComparison;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

import static io.papermc.paper.datacomponent.DataComponentTypes.CUSTOM_NAME;
import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Items.ItemList.HYPERION_AXE;
import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.makeText;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.potion.PotionEffectType.REGENERATION;
import static org.bukkit.potion.PotionEffectType.RESISTANCE;

public class ThrowingAxe extends Active {
    public ThrowingAxe() {
        super("Throwing Axe", "throwing_axe", 1);
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        ThrowableItem throwableItem = new ThrowableItem(player.getEyeLocation(), item, 8, true);
        Vector vec = player.getLocation().getDirection();
        throwableItem.launch(new Vec3(vec.getX(), vec.getY(), vec.getZ()).scale(2.0), player);
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 20 * 20;
    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (event.getDamager() instanceof Item item && ItemComparison.equalItems(item.getItemStack(), getResult())) {
            if (isPlayerVictim) {
                attacker.getPlayer().addPotionEffect(new PotionEffect(RESISTANCE, 10 * 20, 0));
            }
            attacker.getPlayer().addPotionEffect(new PotionEffect(REGENERATION, 5 * 20, 1));
            adjustCooldownByPercentageToTotal(attacker, 50);
        }
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("%cCleaved", TextUtil.YELLOW);
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "throw an axe causing the enemy pain and yourself health");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(20, Map.of(
                "Throwing Axe attack", "+50%"
        ));
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = HYPERION_AXE.item().getResult();
        item.setData(CUSTOM_NAME, makeText(getDisplayName(), AQUA));
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }
}
