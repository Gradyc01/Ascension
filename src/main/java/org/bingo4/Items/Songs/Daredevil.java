package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Interfaces.RequiresReset;
import org.bingo4.Interfaces.SpecialRideableEntities;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SkeletonHorse;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bingo4.Utility.TextUtil.makeText;
import static org.bukkit.attribute.Attribute.MAX_HEALTH;
import static org.bukkit.attribute.Attribute.MOVEMENT_SPEED;
import static org.bukkit.entity.EntityType.SKELETON_HORSE;

public class Daredevil extends Active implements SpecialRideableEntities, RequiresReset {
    private static Map<PlayerData, Entity> horseMap = new HashMap<>();
    public Daredevil() {
        super("Daredevil", "daredevil");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Entity entity = createAndSpawnMount(playerData.getPlayer().getLocation());
        addRideableEntity(playerData.getPlayer(), entity, this);
        horseMap.put(playerData, entity);
    }

    @Override
    public void uponMountsDeath(EntityDeathEvent event) {
//        Entity entity = event.getEntity();
//        for (Entity e : entity.getPassengers()) {
//            if (e instanceof Player player) {
//                PlayerData playerData = PlayerUtil.getPlayerData(player);
//                if (playerData != null) {
//                    horseMap.remove(playerData);
//                }
//            }
//        }//Unnecessary here since entity death also counts as dismount
    }



    @Override
    public void uponMounting(EntityMountEvent event, Entity rider, Entity mount, boolean isPlayerRider, boolean isPlayerMount) {
        World world = rider.getWorld();
        Location loc = rider.getLocation();
        world.strikeLightningEffect(loc);
        world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0F, 1.0F);
        world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1.0F, 0.0F);
        world.playSound(loc, Sound.ENTITY_HORSE_ANGRY, 5.0F, 0.0F);
        world.playSound(loc, Sound.ENTITY_SKELETON_HORSE_DEATH, 5.0F, 0.0F);
    }

    @Override
    public boolean uponDismounting(EntityDismountEvent event, Entity rider, Entity mount, boolean isPlayerRider, boolean isPlayerMount) {
        if (isPlayerRider) {
            PlayerData playerData = PlayerUtil.getPlayerData((Player) rider);
            if (playerData != null) {
                horseMap.remove(playerData);
            }
        }
        return true;
    }

    @Override
    public Entity createAndSpawnMount(Location location) {
        SkeletonHorse horse = (SkeletonHorse) location.getWorld().spawnEntity(location, SKELETON_HORSE);
        horse.setTrapped(false);
        horse.setTamed(true);
        horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));
        horse.getAttribute(MOVEMENT_SPEED).setBaseValue(0.3375);
        //Vanilla max speed 0.3375
        horse.setJumpStrength(0.8);
        horse.getAttribute(MAX_HEALTH).setBaseValue(24.0);
        horse.setHealth(20.0);
        horse.customName(makeText(getDisplayName(), TextUtil.DARK_RED));
        return horse;
    }

    @Override
    public void periodic(PlayerData playerData) {
        if (horseMap.containsKey(playerData)) {
            refreshCooldown(playerData, getCooldownTicks(playerData));
        }
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 90 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return List.of();
    }

    @Override
    public List<Component> getUsageLore() {
        return List.of();
    }

    @Override
    public List<Component> getChargingLore() {
        return List.of();
    }

    @Override
    protected ItemStack initResult() {
        String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvND" +
                "dlZmZjZTM1MTMyYzg2ZmY3MmJjYWU3N2RmYmIxZDIyNTg3ZTk0ZGYzY2JjMjU3MGVkMTdjZjg5NzNhIn19fQ==";
        ItemStack item = buildHead(base64, makeText(getDisplayName(), TextUtil.YELLOW), new ArrayList<>());
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public void reset() {
        horseMap.clear();
    }
}
