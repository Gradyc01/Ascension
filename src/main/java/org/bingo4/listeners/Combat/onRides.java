package org.bingo4.listeners.Combat;

import org.bingo4.Interfaces.SpecialRideableEntities;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;

import static org.bingo4.Interfaces.SpecialRideableEntities.getRideableEntity;

public class onRides extends PlayerCombat {

    @EventHandler
    public void onMountingEntity(EntityMountEvent event) {
        Entity mount = event.getMount();
        Entity rider = event.getEntity();
        SpecialRideableEntities entity = getRideableEntity(mount);
        if (entity != null) {
            entity.uponMounting(event, rider, mount, rider instanceof Player, mount instanceof Player);
        }
    }

    @EventHandler
    public void onDismountingEntity(EntityDismountEvent event) {
        Entity mount = event.getDismounted();
        Entity rider = event.getEntity();
        SpecialRideableEntities entity = getRideableEntity(mount);
        if (entity != null) {
            if (entity.uponDismounting(event, rider, mount, rider instanceof Player, mount instanceof Player)) {
                entity.removeRideableEntity(mount);
            };

        }
    }
}
