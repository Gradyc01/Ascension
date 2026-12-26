package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

import static io.papermc.paper.datacomponent.DataComponentTypes.CUSTOM_NAME;
import static io.papermc.paper.datacomponent.DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE;
import static org.bingo4.Interfaces.AttackType.EXPLOSION;
import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.TextUtil.RED;
import static org.bingo4.Utility.TextUtil.YELLOW;
import static org.bingo4.Utility.TextUtil.makeText;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.Material.GOLDEN_SHOVEL;

public class Blink extends Active {
    private static final double TELEPORT_DISTANCE = 16.0;
    private static final int WINDUP_TICKS = 20;
    private static final float EXPLOSION_POWER = 7.0f; // same as TNT

    public Blink() {
        super("Blink", "blink");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.5f, 1.6f);

        new BukkitRunnable() {
            int tick = 0;

            public void run() {
                if (!player.isOnline() || !playerData.checkState(PlayerData.STATE_ALIVE)) {
                    cancel();
                    return;
                }
                if (tick >= WINDUP_TICKS) {
                    cancel();
                    blink(player);
                    return;
                }
                windup(player, tick);
                tick++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    /** A ring that closes in and rises around the player, with a rising pitch. */
    private void windup(Player player, int tick) {
        double progress = tick / (double) WINDUP_TICKS;
        double radius = 2.0 * (1 - progress) + 0.4;
        Location base = player.getLocation();

        for (int i = 0; i < 6; i++) {
            double angle = 2 * Math.PI * i / 6 + tick * 0.3;
            Location point = base.clone().add(Math.cos(angle) * radius, 2.0 * progress, Math.sin(angle) * radius);
            player.getWorld().spawnParticle(Particle.END_ROD, point, 1, 0, 0, 0, 0);
        }
        if (tick % 4 == 0) {
            player.getWorld().playSound(base, Sound.BLOCK_NOTE_BLOCK_CHIME, 1.5f, (float) (0.8 + 1.2 * progress));
        }
    }

    /** Teleport and explode on the same tick. Uses where the player is looking when the windup ends. */
    private void blink(Player player) {
        Location destination = findDestination(player);
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation().add(0, 1, 0), 40, 0.3, 0.6, 0.3, 0.5);

        player.teleport(destination);
        player.setFallDistance(0);

        // No fire, no block damage. The player is the source, so it doesn't hurt them
        destination.getWorld().createExplosion(destination.clone().add(0, 1, 0), EXPLOSION_POWER, true, true, player);
        destination.getWorld().playSound(destination, Sound.ENTITY_ENDERMAN_TELEPORT, 1.5f, 0.8f);
    }

    /** Goes through walls: takes the furthest spot along the look direction where the player fits. */
    private Location findDestination(Player player) {
        Location start = player.getLocation();
        Vector direction = start.getDirection();

        // Start at full distance and only come back if that spot is inside a block
        for (double d = TELEPORT_DISTANCE; d > 0; d -= 0.5) {
            Location spot = start.clone().add(direction.clone().multiply(d));
            if (fits(spot)) return spot;

            // Clipped a floor or ledge: try standing on top of it
            spot.setY(Math.floor(spot.getY()) + 1);
            if (fits(spot)) return spot;
        }
        return start;
    }

    private boolean fits(Location feet) {
        // Never into the void or past the world border
        return feet.getY() >= feet.getWorld().getMinHeight()
                && feet.getWorld().getWorldBorder().isInside(feet)
                && feet.getBlock().isPassable()
                && feet.clone().add(0, 1.5, 0).getBlock().isPassable();
    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (isPlayerVictim) {
            adjustCooldownByPercentageToTotal(attacker, 2);
        }
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        if (event.getEntity() instanceof Monster) {
            adjustCooldownByPercentageToTotal(playerData, 1);
        };
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 240 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("%c<b> No Fear!!! </b>", RED);
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "teleport 16 blocks in front of you and explode");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(240, Map.of(
                "Attacking Player", "+2%",
                "Killing Mob",  "+1%"));
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(GOLDEN_SHOVEL);
        item.setData(CUSTOM_NAME, makeText(getDisplayName(), YELLOW));
        item.setData(ENCHANTMENT_GLINT_OVERRIDE, true);
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }
}