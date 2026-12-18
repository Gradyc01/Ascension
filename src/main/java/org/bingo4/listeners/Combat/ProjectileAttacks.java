package org.bingo4.listeners.Combat;

import org.bingo4.Bingo4;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bingo4.Utility.ItemComparison;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;

import java.util.Set;

public class ProjectileAttacks implements Listener {
    private final Set<Material> projectiles = Set.of(Material.BOW, Material.CROSSBOW, Material.TRIDENT,
            Material.SNOWBALL, Material.EGG, Material.ENDER_PEARL, Material.SPLASH_POTION, Material.LINGERING_POTION);
    private final Bingo4 plugin = Bingo4.getInstance();

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        ProjectileSource source = projectile.getShooter();
        fixProjectileBug(projectile, source);
        if (projectile instanceof Trident trident && source instanceof LivingEntity shooter) {
            Event e = new EntityShootBowEvent(shooter, findShooterItem(shooter, trident.getItemStack()), trident.getItemStack(),
                    projectile, EquipmentSlot.HAND, 1.0F, false);
            event.setCancelled(!e.callEvent());
        }
    }

    @EventHandler
    public void onShootProjectile(EntityShootBowEvent event) {
        ItemStack weapon = event.getBow();
        Projectile projectile = (Projectile) event.getProjectile();
        ShootsProjectiles customProjectile = ShootsProjectiles.getProjectile(weapon);
        if (customProjectile != null) {
            if (customProjectile.applyKey(event, weapon)) {
                ShootsProjectiles.applyProjectileKey(projectile, weapon);
            };
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        ShootsProjectiles customProjectile = ShootsProjectiles.getProjectileByEntity(projectile);
        if (customProjectile != null) {
            event.setCancelled(!customProjectile.onHit(event));
        }
    }

    public static void fixProjectileBug(Projectile projectile, ProjectileSource source) {
        Bingo4 plugin = Bingo4.getInstance();
        if (source instanceof Player player && player.canSee(projectile)) {
            player.hideEntity(plugin, projectile);
            plugin.getServer().getScheduler()
                    .runTaskLater(plugin,
                            bukkitTask -> player.showEntity(plugin, projectile), 1);
        }
    }

    private ItemStack findShooterItem(ProjectileSource source) {
        if (source instanceof LivingEntity livingEntity) {
            EntityEquipment equipment = livingEntity.getEquipment();
            if (equipment == null) return null;
            ItemStack mainHand = equipment.getItemInMainHand();
            if (ShootsProjectiles.getProjectile(mainHand) != null || projectiles.contains(mainHand.getType())) {
                return mainHand;
            }
            ItemStack offHand = equipment.getItemInOffHand();
            if (ShootsProjectiles.getProjectile(offHand) != null){
                return offHand;
            }
        }
        return null;
    }

    private ItemStack findShooterItem(ProjectileSource source, ItemStack item) {
        if (source instanceof LivingEntity livingEntity) {
            EntityEquipment equipment = livingEntity.getEquipment();
            if (equipment == null) return null;
            ItemStack mainHand = equipment.getItemInMainHand();
            if (ItemComparison.equalItems(mainHand, item)) {
                return mainHand;
            }
            ItemStack offHand = equipment.getItemInOffHand();
            if (ItemComparison.equalItems(offHand, item)){
                return offHand;
            }
        }
        return null;
    }

}
