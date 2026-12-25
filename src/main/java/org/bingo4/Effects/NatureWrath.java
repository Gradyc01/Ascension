package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Interfaces.AbilityDamageHandler;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import static org.bingo4.Interfaces.AttackType.ABILITY;
import static org.bingo4.Items.ItemList.GROUND_POUND;
import static org.bingo4.Items.ItemList.TRIDENT_STUN;

/**
 * Slows the target and smites it with lightning once a second for {@code seconds}.
 * Works on any living entity. Players additionally get the title, chat message and personal sounds.
 */
public class NatureWrath {
    private final LivingEntity target;
    private final PlayerData targetData; // null for mobs
    private final int seconds;
    private final PlayerData attackerData;
    private final AbilityDamageHandler damageHandler;

    public NatureWrath(PlayerData playerData, PlayerData attacker, int seconds, AbilityDamageHandler damageHandler) {
        this.targetData = playerData;
        this.target = playerData.getPlayer();
        this.attackerData = attacker;
        this.seconds = seconds;
        this.damageHandler = damageHandler;
        start();
    }

    public NatureWrath(LivingEntity target, PlayerData attacker, int seconds, AbilityDamageHandler damageHandler) {
        this.target = target;
        this.targetData = target instanceof Player p ? PlayerUtil.getPlayerData(p) : null;
        this.attackerData = attacker;
        this.seconds = seconds;
        this.damageHandler = damageHandler;
        start();
    }

    private void start() {
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, seconds * 20, 9, false, false));
        if (target instanceof Player player) {
            player.playSound(player.getLocation(), Sound.ENTITY_ELDER_GUARDIAN_CURSE, 1.0f, 2.0f);
            player.playSound(player.getLocation(), Sound.ITEM_TRIDENT_RETURN, 100, 2);
        }
        loop();
    }

    private void loop() {
        Component text = TextUtil.makeText("SMITED", TextUtil.GRAY);
        DamageSource source = DamageSource.builder(DamageType.LIGHTNING_BOLT).build();
        if (target instanceof Player player) {
            player.showTitle(TextUtil.makeTitle(text, 0, Math.max(0, seconds - 2), 2));
        }
        new BukkitRunnable() {
            int timer = seconds;

            public void run() {
                // isValid covers death, despawning, unloading and logging out
                if (!target.isValid() || target.isDead()
                        || (targetData != null && !targetData.checkState(PlayerData.STATE_ALIVE))) {
                    canceled();
                    cancel();
                    return;
                }
                if (timer <= 0) {
                    stop();
                    cancel();
                    return;
                }
                strike(text, source);
                timer--;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 20);
    }

    private void strike(Component text, DamageSource source) {
        World world = target.getWorld();
        Location loc = target.getLocation();

        if (target instanceof Player player) {
            player.sendMessage(text);
            player.playSound(loc, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 1.0f, 2.0f);
        }
        world.strikeLightningEffect(loc);
        world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0F, 1.0F);
        world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1.0F, 0.0F);

        // setHealth ignores invulnerability, so check it ourselves
        boolean protectedTarget = target.isInvulnerable()
                || (target instanceof Player p && p.getGameMode() == GameMode.CREATIVE);
        if (!protectedTarget) {
            target.setHealth(Double.max(0.1, target.getHealth() - 2.5));
        }
//        target.damage(1, source);
        ABILITY.createAbilityDamageEvent(attackerData.getPlayer(), target, damageHandler);
    }

    private void stop() {

    }

    private void canceled() {
    }
}