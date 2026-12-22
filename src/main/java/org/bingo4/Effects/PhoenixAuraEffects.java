package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TargetFinder;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * A circle of yellow and orange terracotta around a block. Any living player standing in it gets
 * Regeneration and Speed, plus a pulse of Instant Health, until the aura fades after {@code seconds}.
 *
 * The terrain itself is never modified; the terracotta is only a visual sent to clients.
 */
public class PhoenixAuraEffects {
    // Buff tuning
    private static final int REGEN_AMPLIFIER = 1;           // Regeneration II
    private static final int SPEED_AMPLIFIER = 1;           // Speed II
    private static final int HEAL_AMPLIFIER = 0;            // Instant Health I (2 hearts per pulse)
    private static final int HEAL_INTERVAL_TICKS = 40;      // one heal pulse every 2 seconds
    private static final int BUFF_TICKS = 90;               // buffs linger up to 3 seconds after leaving
    private static final int BUFF_REFRESH_TICKS = 15;       // only reapply when nearly out, so regen can tick

    // Area tuning
    private static final int VERTICAL_SEARCH = 3;           // how far above/below the block the ground can be
    private static final double REACH_HEIGHT = 3.0;         // above the block's top face
    private static final double REACH_BELOW = 3.0;          // below the block's top face

    private static final int LOOP_PERIOD_TICKS = 10;        // must divide HEAL_INTERVAL_TICKS

    private final World world;
    private final Block centerBlock;
    private final Location center;
    private final int radius;
    private final int seconds;
    private Set<PlayerData> playerDataSet;

    /** Every covered block and the terracotta it is shown as. */
    private final Map<Location, BlockData> covered = new HashMap<>();

    /**
     * @param block   the block at the middle of the aura
     * @param radius  radius of the circle, in blocks
     * @param seconds how long the aura lasts
     * @param playerData the user and team members that should benefit from this effect
     */
    public PhoenixAuraEffects(PlayerData playerData, Block block, int radius, int seconds) {
        this.centerBlock = block;
        this.world = block.getWorld();
        this.center = block.getLocation().add(0.5, 1, 0.5);
        this.radius = Math.max(0, radius);
        this.seconds = seconds;
        this.playerDataSet = new HashSet<>(playerData.getPlayerTeam().getTeam().getTeamMembersData());
        start();
    }

    /**
     * @param block   the block at the middle of the aura
     * @param radius  radius of the circle, in blocks
     * @param seconds how long the aura lasts
     */
    public PhoenixAuraEffects(Block block, int radius, int seconds) {
        this.centerBlock = block;
        this.world = block.getWorld();
        this.center = block.getLocation().add(0.5, 1, 0.5);
        this.radius = Math.max(0, radius);
        this.seconds = seconds;
        start();
    }

    private void start() {
        buildArea();
        world.playSound(center, Sound.ITEM_FIRECHARGE_USE, 1.5f, 0.6f);
        world.playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 1.5f, 1.4f);
        loop();
    }

    private void loop() {
        new BukkitRunnable() {
            int tick = 0;

            public void run() {
                if (tick >= seconds * 20) {
                    stop();
                    cancel();
                    return;
                }
                // Resent constantly: clicking a block or reloading a chunk shows the real one again
                paint();
                particles();
                buff(tick % HEAL_INTERVAL_TICKS == 0);
                tick += LOOP_PERIOD_TICKS;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, LOOP_PERIOD_TICKS);
    }

    private void stop() {
        restore();
        world.playSound(center, Sound.BLOCK_FIRE_EXTINGUISH, 1.5f, 0.8f);
    }

    // ------------------------------------------------------------------
    // Terrain visual
    // ------------------------------------------------------------------

    /** Picks the ground blocks inside the circle and a colour for each one. */
    private void buildArea() {
        double limit = (radius + 0.5) * (radius + 0.5);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > limit) continue;

                Block ground = findGround(centerBlock.getX() + dx, centerBlock.getZ() + dz);
                if (ground == null) continue;

                Material colour = ThreadLocalRandom.current().nextBoolean()
                        ? Material.YELLOW_TERRACOTTA : Material.ORANGE_TERRACOTTA;
                covered.put(ground.getLocation(), colour.createBlockData());
            }
        }
    }

    /**
     * The exposed full block in this column closest to the center block's height.
     * Slabs, stairs, chests etc. are left alone so nobody's client gets the wrong shape or loses sign text.
     */
    private Block findGround(int x, int z) {
        if (!world.isChunkLoaded(x >> 4, z >> 4)) return null;

        for (int offset = 0; offset <= VERTICAL_SEARCH; offset++) {
            for (int y : new int[]{centerBlock.getY() - offset, centerBlock.getY() + offset}) {
                Block block = world.getBlockAt(x, y, z);
                if (block.getType().isOccluding()
                        && !block.getRelative(0, 1, 0).getType().isOccluding()
                        && !(block.getState() instanceof TileState)) {
                    return block;
                }
            }
        }
        return null;
    }

    private void paint() {
        for (Player viewer : world.getPlayers()) {
            viewer.sendMultiBlockChange(covered);
        }
    }

    /** Shows everyone what is really there now, including anything that changed while the aura was up. */
    private void restore() {
        Map<Location, BlockData> real = new HashMap<>();
        for (Location location : covered.keySet()) {
            if (!world.isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)) continue;
            real.put(location, location.getBlock().getBlockData());
        }
        for (Player viewer : world.getPlayers()) {
            viewer.sendMultiBlockChange(real);
        }
    }

    // ------------------------------------------------------------------
    // Effects
    // ------------------------------------------------------------------

    private void buff(boolean heal) {
        for (LivingEntity target : TargetFinder.getInCylinder(center, radius + 0.5, REACH_HEIGHT, REACH_BELOW,
                this::canBuff)) {
            refresh(target, PotionEffectType.REGENERATION, REGEN_AMPLIFIER);
            refresh(target, PotionEffectType.SPEED, SPEED_AMPLIFIER);
            if (heal) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.INSTANT_HEALTH, 1, HEAL_AMPLIFIER, false, false));
            }
        }
    }

    private void refresh(LivingEntity target, PotionEffectType type, int amplifier) {
        PotionEffect current = target.getPotionEffect(type);
        if (current == null || current.getAmplifier() < amplifier
                || (current.getAmplifier() == amplifier && !current.isInfinite()
                && current.getDuration() <= BUFF_REFRESH_TICKS)) {
            target.addPotionEffect(new PotionEffect(type, BUFF_TICKS, amplifier, false, true));
        }
    }

    private boolean canBuff(LivingEntity entity) {
        if (!(entity instanceof Player player)) return false;
        if (player.isDead() || player.getGameMode() == GameMode.SPECTATOR) return false;

        PlayerData playerData = PlayerUtil.getPlayerData(player);

        boolean isCorrectTeam = playerDataSet == null || playerDataSet.contains(playerData);

        return playerData != null && playerData.checkState(PlayerData.STATE_ALIVE) && isCorrectTeam;
    }

    /** Flames rising around the edge. */
    private void particles() {
        double edge = radius + 0.5;
        int count = Math.max(12, (int) (edge * 6));
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            world.spawnParticle(Particle.FLAME,
                    center.getX() + Math.cos(angle) * edge,
                    center.getY() + 0.1,
                    center.getZ() + Math.sin(angle) * edge,
                    1, 0.05, 0.2, 0.05, 0.01);
        }
    }
}