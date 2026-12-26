package org.bingo4.Interfaces;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;

import java.util.HashMap;
import java.util.UUID;

public interface SpecialRideableEntities {
    HashMap<UUID, SpecialRideableEntities> entities = new HashMap<>();

    void uponMountsDeath(EntityDeathEvent event);
    void uponMounting(EntityMountEvent event, Entity rider, Entity mount, boolean isPlayerRider, boolean isPlayerMount);
    boolean uponDismounting(EntityDismountEvent event, Entity rider, Entity mount, boolean isPlayerRider, boolean isPlayerMount);
    Entity createAndSpawnMount(Location location);

    default void addRideableEntity(Entity rider, Entity mount, SpecialRideableEntities interaction) {
        mount.addPassenger(rider);
        UUID uuid = mount.getUniqueId();
        entities.put(uuid, interaction);
        new EntityMountEvent(rider, mount).callEvent();
    }

    default void removeRideableEntity(Entity entity) {
        entity.remove();
        entities.remove(entity.getUniqueId());
    }

    static SpecialRideableEntities getRideableEntity(Entity entity) {
        return entities.get(entity.getUniqueId());
    }

    default void clearRideableEntities() {
        entities.clear();
    }


}
