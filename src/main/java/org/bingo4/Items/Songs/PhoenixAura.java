package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Effects.PhoenixAuraEffects;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Interfaces.ItemClick;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Items.ItemKeyWord.CHARGED;
import static org.bingo4.Items.ItemList.DEFAULT_BOW;
import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.WHITE;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bingo4.listeners.Combat.ProjectileAttacks.fixProjectileBug;
import static org.bukkit.HeightMap.WORLD_SURFACE;

public class PhoenixAura extends Passive implements ShootsProjectiles, ItemClick {
    public PhoenixAura() {
        super("Phoenix Aura", "phoenix_aura", 3);
        registerItem();
        addProjectile(this, this);
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        Location loc = player.getEyeLocation();
        Projectile proj = (Projectile) loc.getWorld().spawnEntity(loc, EntityType.SNOWBALL);
        proj.setShooter(player);
        proj.setVelocity(loc.getDirection().multiply(2.0));
        ShootsProjectiles.applyProjectileKey(proj, item);
        EntityShootBowEvent event = new EntityShootBowEvent(player, item, null, proj,
                EquipmentSlot.HAND, 1, false);
        event.callEvent();
        fixProjectileBug(proj, player);

        player.setCooldown(item, 5 * 10);
    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (isPlayerVictim && attackType.equals(PROJECTILE)) {
            adjustCooldownByPercentageToTotal(attacker, 20);
        }
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        if (event.getEntity() instanceof Monster) {
            adjustCooldownByPercentageToTotal(playerData, 10);
        };
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 20 * 20;
    }

    @Override
    protected ItemStack initResult() {
        String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM" +
                "2Q4NjA3MjFkMzZiYjliNzllZWY3ZTM5MGQzYzQ4MTRhZTU1MDhhODkyOTE5ODI1OWJkMTgyYmY3NjE4MGI1In19fQ==";
        ItemStack item = buildHead(base64, TextUtil.makeText(getDisplayName(), TextUtil.AQUA), new ArrayList<>());
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public boolean applyKey(EntityShootBowEvent event, ItemStack weapon) {
        Entity e = event.getProjectile();
        Bukkit.getScheduler().runTaskTimer(Bingo4.getInstance(), () -> {
            if (e.isDead()) return;
            e.getLocation().getWorld().spawnParticle(Particle.WAX_OFF, e.getLocation(), 5, 0, 0, 0);
        }, 1, 1);
        return false;
    }

    @Override
    public double setProjectileComponent(EntityDamageByEntityEvent event, LivingEntity victim) {
        return -1;
    }

    @Override
    public boolean onHit(ProjectileHitEvent event) {
        Block block = event.getHitBlock();
        if (block == null) {
            block = event.getEntity().getLocation().getWorld().getHighestBlockAt(event.getEntity().getLocation(), WORLD_SURFACE);
        }
        if (event.getEntity().getShooter() instanceof Player player) {
            PlayerData playerData = PlayerUtil.getPlayerData(player);
            if (playerData != null) {
                new PhoenixAuraEffects(playerData, block, 5, 2);
                return true;
            }
        }
        new PhoenixAuraEffects(block, 5, 2);
        return true;
    }

    @Override
    public ItemStack getItem() {
        return DEFAULT_BOW.item().getResult();
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        if (e.getAction().isLeftClick() && pD.getPlayerAbilities().tryUse(this)) {
            uponUse(pD, getResult());
        }
        return false;
    }

    @Override
    public void registerItem() {
        addItem(getItem(), this);
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("Boom");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(CHARGED, "%c Left Click%c your bow to shoot a explosive arrow",
                WHITE, DARK_PURPLE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(60, Map.of(
                "Projectile Attack Player", "+33%",
                "Killing Mob", "+10%"
        ));
    }
}
