package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.WindCharge;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.bingo4.Items.ItemKeyWord.PLACING;
import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.WHITE;
import static org.bingo4.Utility.TextUtil.parseLore;

public class InstantBoomTNT extends Active {

    // --- Tunables ---
    private static final float EXPLOSION_POWER = 1.0f;   // real explosion power
    private static final boolean SET_FIRE = false;
    private static final boolean BREAK_BLOCKS = true;  // set true if you want terrain damage
    private static final double LAUNCH_RADIUS = 6.0;    // how far the "5 TNTs" blast reaches
    private static final double LAUNCH_STRENGTH = 3.5;  // horizontal/outward force at point blank
    private static final double LAUNCH_UPWARD = 0.8;    // extra upward kick
    private static final double MIN_FALLOFF = 0.35;     // players at the edge still get launched a bit

    public InstantBoomTNT() {
        super("Instant Boom TNT", "instant_boom_tnt", 3);
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.TNT);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(TextUtil.makeText(getDisplayName(), TextUtil.AQUA));
        item.setItemMeta(meta);
        addCooldownGroup(item);
        generateUniqueModelNumber(item);
        return item;
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        player.setCooldown(item, 7 * 20);
    }

    private void spawnExplosive(PlayerInteractEvent e, Location loc) {
        Player source = e.getPlayer();
        World world = loc.getWorld();
        if (world == null) return;

        // Effect 1: a real (small) explosion, credited to the player who used the item
        world.createExplosion(loc, EXPLOSION_POWER, SET_FIRE, BREAK_BLOCKS, source);

        Collection<Player> targets = world.getNearbyPlayers(loc, LAUNCH_RADIUS);

        // Effect 2: wind charge burst on each player for the fall protection
        for (Player target : targets) {
            WindCharge charge = world.spawn(target.getLocation(), WindCharge.class);
            charge.explode();
        }

        // Effect 3: fake "5 TNTs" knockback, applied last so it replaces the wind knockback
        for (Player target : targets) {
            Location targetCenter = target.getBoundingBox().getCenter().toLocation(world);
            Vector direction = targetCenter.toVector().subtract(loc.toVector());
            double distance = direction.length();

            if (distance < 0.001) {
                // Standing right on the blast point: just send them up
                direction = new Vector(0, 1, 0);
            } else {
                direction.normalize();
            }

            // Stronger the closer you are, but never below MIN_FALLOFF
            double falloff = Math.max(MIN_FALLOFF, 1.0 - (distance / LAUNCH_RADIUS));

            Vector velocity = direction.multiply(LAUNCH_STRENGTH * falloff);
            velocity.setY(Math.max(velocity.getY(), 0) + LAUNCH_UPWARD * falloff);

            target.setVelocity(velocity);
        }
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        Block block = e.getClickedBlock();
        if (block != null && !block.getType().isAir() && super.uponClick(e, pD)) {
            // Center of the air block on the face that was clicked
            Location blastLoc = block.getRelative(e.getBlockFace())
                    .getLocation().add(0.5, 0.5, 0.5);
            spawnExplosive(e, blastLoc);
            return true;
        }
        return false;
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 30 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("Instant Boom");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(PLACING, "instantly ignite the TNT giving users affect massive %cknockback",
                WHITE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(30, Map.of());
    }
}