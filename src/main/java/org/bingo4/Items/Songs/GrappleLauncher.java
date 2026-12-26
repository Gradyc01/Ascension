package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Effects.GrappleLauncherEffects;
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

public class GrappleLauncher extends Passive implements ItemClick {
    private static final double ROPE_LENGTH = 32.0;
    private static final double THROW_SPEED = 1.7;   // blocks per tick
    private static final double GRAVITY = 0.06;      // how quickly the throw drops
    private static final double DRAG = 0.99;
    private static final int MAX_FLIGHT_TICKS = 60;
    private static final int COOLDOWN_SECONDS = 15;

    public GrappleLauncher() {
        super("Grapple Launcher", "grapple_launcher");
        registerItem();
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        if (!e.getAction().isLeftClick() || GrapplingHookEffects.isBusy(pD.getPlayer())) return false;

        if (pD.getPlayerAbilities().tryUse(this)) {
            uponUse(pD, getResult());
        }
        return false;
    }

    /** Throws the anvil like a fishing bobber: it has its own momentum and drops until it hits a block. */
    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        Location at = GrapplingHookEffects.handLocation(player);
        Vector velocity = player.getEyeLocation().getDirection().multiply(THROW_SPEED);

        GrapplingHookEffects.setBusy(player, true);
        BlockDisplay anvil = GrapplingHookEffects.spawnAnvil(at);
        BlockDisplay rope = GrapplingHookEffects.spawnRope(at);
        player.getWorld().playSound(at, Sound.ENTITY_FISHING_BOBBER_THROW, 1.5f, 0.6f);

        new BukkitRunnable() {
            int tick = 0;

            public void run() {
                if (!player.isOnline() || !playerData.checkState(PlayerData.STATE_ALIVE)
                        || !player.getWorld().equals(at.getWorld())) {
                    discard();
                    return;
                }

                // Check the whole step so a fast throw can't pass through a wall
                RayTraceResult hit = at.getWorld().rayTraceBlocks(at, velocity.clone().normalize(),
                        velocity.length(), FluidCollisionMode.NEVER, true);
                if (hit != null && hit.getHitBlockFace() != null) {
                    Location anchor = hit.getHitPosition()
                            .add(hit.getHitBlockFace().getDirection().multiply(0.3))
                            .toLocation(at.getWorld());
                    cancel();
                    GrapplingHookEffects.moveAnvil(anvil, anchor);
                    anchor.getWorld().playSound(anchor, Sound.BLOCK_ANVIL_LAND, 0.8f, 1.4f);
                    new GrappleLauncherEffects(playerData, anchor, player.getLocation(), anvil, rope);
                    return;
                }

                at.add(velocity);
                velocity.multiply(DRAG).setY(velocity.getY() - GRAVITY);
                Location hand = GrapplingHookEffects.handLocation(player);

                if (++tick > MAX_FLIGHT_TICKS || at.distanceSquared(hand) > ROPE_LENGTH * ROPE_LENGTH) {
                    // Missed: reel it in and give the cooldown back
                    player.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.0f, 1.0f);
                    adjustCooldown(playerData, getCooldownTicks(playerData));
                    discard();
                    return;
                }
                GrapplingHookEffects.moveAnvil(anvil, at);
                GrapplingHookEffects.stretchRope(rope, hand, at);
            }

            private void discard() {
                anvil.remove();
                rope.remove();
                GrapplingHookEffects.setBusy(player, false);
                cancel();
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
        ItemStack item = new ItemStack(Material.FISHING_ROD);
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
        return parseLore("Cast yourself off");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(CHARGED, "%c Left Click%c your bow to cast a grappling hook. " +
                "When it lands you are launched towards it", WHITE, DARK_PURPLE);
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(COOLDOWN_SECONDS, Map.of("Killing Mob", "+25%"));
    }
}