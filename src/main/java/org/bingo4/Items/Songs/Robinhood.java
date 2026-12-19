package org.bingo4.Items.Songs;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Effects.RobinhoodTimeline;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Interfaces.Boss;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static net.kyori.adventure.sound.Sound.Source.MASTER;
import static net.kyori.adventure.sound.Sound.sound;
import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Items.ItemKeyWord.CROUCH;
import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Items.ItemList.DEFAULT_BOW;
import static org.bingo4.Utility.ItemUtil.buildHead;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.Sound.ENTITY_BLAZE_AMBIENT;
import static org.bukkit.Sound.ENTITY_BLAZE_SHOOT;

public class Robinhood extends Active implements ShootsProjectiles {
    private final Map<UUID, RobinhoodTimeline> timeFrame = new HashMap<>();
    public Robinhood() {
        super("Robin", "robinhood");
        registerItem();
        addProjectile(DEFAULT_BOW.item(), this);
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        player.sendMessage(TextUtil.makeText("Artemis would be proud if she could see what you've become", TextUtil.DARK_RED));
        Audience audience = Audience.audience(player.getLocation().getNearbyPlayers(32, 5));
        audience.sendMessage(TextUtil.makeText("The Huntress draws her bow. Pray you are not her prey.", TextUtil.RED));
        audience.playSound(sound(ENTITY_BLAZE_AMBIENT, MASTER, 4f, 0f));
        timeFrame.put(player.getUniqueId(), new RobinhoodTimeline(playerData, 15));
    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (isPlayerVictim && attackType.equals(PROJECTILE)) {
            adjustCooldown(attacker, getCooldownTicks(attacker) / 33);
        }
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        if (event.getEntity() instanceof Monster) {
            adjustCooldown(playerData, getCooldownTicks(playerData) / 100);
        };
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 240 * 20;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("One with the quiver");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(RIGHT_CLICK, "your next fully charged arrow will instantly kill anything " +
                "except Bosses");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(240, Map.of(
                "Projectile Attack Player", "+3%",
                "Killing Mobs", "+1%"
        ));
    }

    @Override
    protected ItemStack initResult() {
        String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleH" +
                "R1cmUvNzg1NmNmOTcxNjIzOWE3NzA2MjY4NjUyZWZmM2IyOWNlNWRhY2RmYWIxZmIyZmIzMGE1NGIwNzk2NzQwMDYyIn19fQ==";
        ItemStack item = buildHead(base64, TextUtil.makeText(getDisplayName(), TextUtil.YELLOW), new ArrayList<>());
        generateUniqueModelNumber(item);
        addCooldownGroup(item);
        return item;
    }

    @Override
    public boolean applyKey(EntityShootBowEvent event, ItemStack weapon) {
        if (timeFrame.containsKey(event.getEntity().getUniqueId())) {
            RobinhoodTimeline robinhoodTimeline = timeFrame.get(event.getEntity().getUniqueId());
            TextUtil.debugText("A");
            AbstractArrow e = (AbstractArrow) event.getProjectile();

            if (robinhoodTimeline.isCanFireShot(e)) {
                TextUtil.debugText("B");
                robinhoodTimeline.shotFired();
                World world = e.getWorld();
                world.playSound(e.getLocation(), ENTITY_BLAZE_SHOOT, 4f, 1);
                new BukkitRunnable() {
                    int ticks = 30;
                    @Override
                    public void run() {
                        if (e.isDead() || e.isInBlock() || ticks-- < 0) {
                            cancel();
                            return;
                        }
                        world.spawnParticle(Particle.FLAME, e.getLocation(), 3, .5, .5, .5, 0);
                    }
                }.runTaskTimer(Bingo4.getInstance(), 1, 2);
                return true;
            }
        }
        return false;
    }

    @Override
    public double setProjectileComponent(EntityDamageByEntityEvent event, LivingEntity victim) {
        if (!(((CraftLivingEntity) victim).getHandle() instanceof Boss)
                && ShootsProjectiles.getProjectileByEntity(event.getDamager()) != null) {
            if (event.getDamageSource().getCausingEntity() instanceof Player player) {
                PlayerData attacker = PlayerUtil.getPlayerData(player);
            }
            return 999;
        };
        event.getDamager().remove();
        return -1;
    }

    @Override
    public boolean onHit(ProjectileHitEvent event) {
        return true;
    }

    @Override
    public boolean uponClick(PlayerInteractEvent e, PlayerData pD) {
        if (e.getAction().isRightClick() && pD.getPlayerAbilities().tryUse(this)) {
            uponUse(pD, getResult());
        }
        return false;
    }
}
