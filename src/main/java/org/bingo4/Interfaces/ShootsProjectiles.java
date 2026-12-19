package org.bingo4.Interfaces;

import org.bingo4.Bingo4;
import org.bingo4.Items.CustomItem;
import org.bingo4.Utility.ItemComparison;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;


public interface ShootsProjectiles {
    NamespacedKey key = new NamespacedKey(Bingo4.getInstance(), "projectiles");
    Map<String, ShootsProjectiles> projectiles = new HashMap<>();
    boolean applyKey(EntityShootBowEvent event, ItemStack weapon);
    default void addProjectile(CustomItem customItem, ShootsProjectiles projectile) {
        projectiles.put(ItemComparison.itemParser(customItem.getResult()), projectile);
    }

    default void addProjectile(ItemStack item, ShootsProjectiles projectile) {
        projectiles.put(ItemComparison.itemParser(item), projectile);
    }

    /*Sets any projectile component that needs to be set.
    Returns the new damage value of the event, -1 if not want it to change*/
    double setProjectileComponent(EntityDamageByEntityEvent event, LivingEntity victim);
    boolean onHit(ProjectileHitEvent event);

    static ShootsProjectiles getProjectile(ItemStack item) {
//        TextUtil.debugText(ItemComparison.itemParser(item));
        return projectiles.get(ItemComparison.itemParser(item));
    }

    static ShootsProjectiles getProjectileByEntity(Entity entity) {
        PersistentDataContainer container = entity.getPersistentDataContainer();
        String string = container.get(key, PersistentDataType.STRING);
        if (string == null) return null;
        return projectiles.get(string);
    }

    static void applyProjectileKey(Entity entity, ItemStack item) {
        PersistentDataContainer container = entity.getPersistentDataContainer();
        container.set(key, PersistentDataType.STRING, ItemComparison.itemParser(item));
    }
}
