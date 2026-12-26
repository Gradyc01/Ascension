package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Effects.GrapplingHookEffects;
import org.bingo4.Interfaces.ItemClick;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

import static io.papermc.paper.datacomponent.DataComponentTypes.CUSTOM_NAME;
import static org.bingo4.Items.ItemKeyWord.CHARGED;
import static org.bingo4.Items.ItemList.DEFAULT_BOW;
import static org.bingo4.Utility.TextUtil.DARK_PURPLE;
import static org.bingo4.Utility.TextUtil.WHITE;
import static org.bingo4.Utility.TextUtil.parseLore;

public class GrapplingHook extends Passive implements ItemClick {
    private static final double RANGE = 100.0;
    private static final double THROW_SPEED = 2.0;  // blocks per tick
    private static final int COOLDOWN_SECONDS = 30;

    public GrapplingHook() {
        super("Grappling Hook", "grappling_hook");
        registerItem();
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        if (!e.getAction().isLeftClick() || GrapplingHookEffects.isBusy(pD.getPlayer())) return false;

        // Look for something to hook before spending the cooldown
        if (findAnchor(pD.getPlayer()) == null) {
            TextUtil.sendActionBar(pD.getPlayer(), TextUtil.makeText("Nothing to hook", TextUtil.GRAY), 30);
        } else if (pD.getPlayerAbilities().tryUse(this)) {
            uponUse(pD, getResult());
        }
        return false;
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Location anchor = findAnchor(playerData.getPlayer());
        if (anchor != null) throwHook(playerData, anchor);
    }

    private Location findAnchor(Player player) {
        Location eye = player.getEyeLocation();
        RayTraceResult hit = player.getWorld().rayTraceBlocks(eye, eye.getDirection(), RANGE,
                FluidCollisionMode.NEVER, true);
        if (hit == null || hit.getHitBlockFace() == null) return null;

        // Sit the anvil just outside the face that was hit, not inside the block
        Vector pos = hit.getHitPosition().add(hit.getHitBlockFace().getDirection().multiply(0.3));
        return pos.toLocation(player.getWorld());
    }

    /** The anvil flies out in a slight arc, trailing its rope. The effect takes over when it lands. */
    private void throwHook(PlayerData playerData, Location anchor) {
        Player player = playerData.getPlayer();
        Location start = GrapplingHookEffects.handLocation(player);
        double distance = start.distance(anchor);
        int flightTicks = Math.max(3, (int) Math.ceil(distance / THROW_SPEED));
        double arc = Math.min(2.0, distance * 0.08);

        GrapplingHookEffects.setBusy(player, true);
        BlockDisplay anvil = GrapplingHookEffects.spawnAnvil(start);
        BlockDisplay rope = GrapplingHookEffects.spawnRope(start);
        player.getWorld().playSound(start, Sound.ENTITY_FISHING_BOBBER_THROW, 1.5f, 0.6f);

        new BukkitRunnable() {
            int tick = 0;

            public void run() {
                if (!player.isOnline() || !playerData.checkState(PlayerData.STATE_ALIVE)
                        || !player.getWorld().equals(anchor.getWorld())) {
                    anvil.remove();
                    rope.remove();
                    GrapplingHookEffects.setBusy(player, false);
                    cancel();
                    return;
                }

                tick++;
                double t = Math.min(1.0, tick / (double) flightTicks);
                Vector path = anchor.toVector().subtract(start.toVector()).multiply(t);
                Location at = start.clone().add(path).add(0, arc * Math.sin(Math.PI * t), 0);

                GrapplingHookEffects.moveAnvil(anvil, at);
                GrapplingHookEffects.stretchRope(rope, GrapplingHookEffects.handLocation(player), at);

                if (tick >= flightTicks) {
                    cancel();
                    anchor.getWorld().playSound(anchor, Sound.BLOCK_ANVIL_LAND, 0.8f, 1.4f);
                    new GrapplingHookEffects(playerData, anchor, player.getLocation(), anvil, rope);
                }
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        if (event.getEntity() instanceof Monster) {
            adjustCooldown(playerData, getCooldownTicks(playerData) / 4);
        }
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return COOLDOWN_SECONDS * 20;
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.ANVIL);
        item.setData(CUSTOM_NAME, TextUtil.makeText(getDisplayName(), TextUtil.AQUA));
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public ItemStack getItem() {
        return DEFAULT_BOW.item().getResult();
    }

    @Override
    public void registerItem() {
        addItem(getItem(), this);
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("Hang on");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(CHARGED, "%c Left Click%c your bow to throw a grappling hook. " +
                "Hook near your feet to fling upwards", WHITE, DARK_PURPLE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(COOLDOWN_SECONDS, Map.of("Killing Mob", "+25%"));
    }
}