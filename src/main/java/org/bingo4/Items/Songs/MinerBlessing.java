package org.bingo4.Items.Songs;

import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

import static net.kyori.adventure.sound.Sound.Source.MASTER;
import static net.kyori.adventure.sound.Sound.sound;
import static org.bukkit.Sound.ENTITY_PLAYER_BURP;

public class MinerBlessing extends Active {
    public MinerBlessing() {
        super("Miner's Blessing", "miner_blessing", 1);
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.displayName(TextUtil.makeText(getDisplayName(), TextUtil.AQUA));
        meta.addEnchant(Enchantment.EFFICIENCY, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 2, true);
        meta.setMaxDamage(1500);
        item.setItemMeta(meta);
        addCooldownGroup(item);
        generateUniqueModelNumber(item);
        return item;
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        launchTNT(player);
    }

    private void launchTNT(Player p) {
        World world = p.getWorld();
        Location loc = p.getEyeLocation();
        TNTPrimed tnt = (TNTPrimed) world.spawnEntity(loc, EntityType.TNT);
//        tnt.setFuseTicks(2 * 20);
        tnt.setYield(5);
        tnt.setSource(p);
        tnt.setVelocity(loc.getDirection().normalize().multiply(1.8));
        world.playSound(loc, org.bukkit.Sound.ENTITY_WITHER_SPAWN, 2f, 2f);
        world.playSound(loc, org.bukkit.Sound.ENTITY_CREEPER_PRIMED, 1f, 1f);
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 15 * 20;
    }
}
