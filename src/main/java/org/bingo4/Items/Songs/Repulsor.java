package org.bingo4.Items.Songs;

import net.kyori.adventure.text.Component;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Interfaces.SneakActivated;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.ShapeParticles;
import org.bingo4.Utility.TargetFinder;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Items.ItemKeyWord.CROUCH;
import static org.bingo4.Items.ItemKeyWord.RIGHT_CLICK;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.Material.IRON_BOOTS;

public class Repulsor extends Passive implements SneakActivated {

    // Shared
    private static final double RANGE = 8.0;              // blocks in front of the player
    private static final double HORIZONTAL_STRENGTH = 2.8; // launch speed along look direction
    private static final double VERTICAL_STRENGTH = 1.4;   // launch speed upward

    // Cone
    private static final double CONE_ANGLE_DEGREES = 70.0; // full angle

    // Box
    private static final double BOX_WIDTH = 5.0;
    private static final double BOX_HEIGHT = 3.0;
    private static final double BOX_BELOW = 1.0;

    public Repulsor() {
        super("Repulsor", "repulsor");
    }

    @Override
    protected void uponUse(PlayerData playerData, ItemStack item) {
        Player player = playerData.getPlayer();
        Location origin = player.getLocation();

        Predicate<LivingEntity> filter = e -> {
            boolean isAlive = !e.isDead();
            if (e instanceof Player p) {
                return isAlive && !playerData.getPlayerTeam().getTeam().getTeamMembers().contains(p);
            }
            return isAlive;
        };

        List<LivingEntity> targets = TargetFinder.getInConeHorizontal(player.getEyeLocation(), RANGE, CONE_ANGLE_DEGREES, BOX_HEIGHT, BOX_HEIGHT, filter);
        ShapeParticles.fillSector(player.getEyeLocation(), RANGE, CONE_ANGLE_DEGREES, 0.3, Particle.BLOCK_CRUMBLE);
        player.getLocation().getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 2f, 1);
//            case BOX -> TargetFinder.getInBox(origin, RANGE, BOX_WIDTH, BOX_HEIGHT, BOX_BELOW, filter);

        // Horizontal push follows where the player looks (yaw only); vertical is always up
        Vector push = TargetFinder.horizontalForward(origin).multiply(HORIZONTAL_STRENGTH);
        push.setY(VERTICAL_STRENGTH);

        for (LivingEntity target : targets) {
            target.setVelocity(push.clone());
        }
    }

    @Override
    public int getCooldownTicks(PlayerData playerData) {
        return 100;
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(IRON_BOOTS);
        ArmorMeta meta = (ArmorMeta) item.getItemMeta();
        Component text = TextUtil.makeText(getDisplayName(), TextUtil.AQUA);
        meta.displayName(text);
        ArmorTrim armorTrim = new ArmorTrim(TrimMaterial.IRON, TrimPattern.SNOUT);
        meta.setTrim(armorTrim);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        return item;
    }

    @Override
    public boolean canActivateSneak(PlayerToggleSneakEvent event, PlayerData playerData) {
        return true;
    }

    @Override
    public boolean uponSneak(PlayerToggleSneakEvent event, PlayerData playerData) {
        uponUse(playerData, getResult());
        return true;
    }

    @Override
    public void uponDamagingEntity(EntityDamageByEntityEvent event, PlayerData attacker, LivingEntity victim, AttackType attackType, boolean isPlayerVictim) {
        if (isPlayerVictim) {
            adjustCooldownByPercentageToTotal(attacker, 20);
        }
    }

    @Override
    public void uponBeingDamagedByEntity(EntityDamageByEntityEvent event, PlayerData victim, LivingEntity attacker, AttackType attackType, boolean isPlayerAttacker) {
        if (isPlayerAttacker) {
            adjustCooldownByPercentageToTotal(victim, 10);
        }
    }

    @Override
    public void uponEntityDeath(EntityDeathEvent event, PlayerData playerData) {
        adjustCooldownByPercentageToTotal(playerData, 8);
    }

    @Override
    public boolean progressesWithTime() {
        return false;
    }

    @Override
    public List<Component> getStoryLore() {
        return parseLore("GET AWAY FROM ME!!!");
    }

    @Override
    public List<Component> getUsageLore() {
        return generateUsageLore(CROUCH, "Knockbacks all players in front of you");
    }

    @Override
    public List<Component> getChargingLore() {
        return generateChargeLore(-1, Map.of(
                "Attacking Player", "+20%",
                "Attacked By Player", "+10%",
                "Killing Mobs & Animals", "+8%"
        ));
    }
}