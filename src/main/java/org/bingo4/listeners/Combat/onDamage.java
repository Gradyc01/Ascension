package org.bingo4.listeners.Combat;

import net.kyori.adventure.text.Component;
import org.apache.commons.lang3.tuple.Pair;
import org.bingo4.Interfaces.AttackType;
import org.bingo4.Interfaces.ShootsProjectiles;
import org.bingo4.Player.Cooldowns.CombatTimer;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Explosive;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

import static org.bingo4.Interfaces.AttackType.ABILITY;
import static org.bingo4.Interfaces.AttackType.ABILITY_DAMAGE;
import static org.bingo4.Interfaces.AttackType.EXPLOSION;
import static org.bingo4.Interfaces.AttackType.MELEE;
import static org.bingo4.Interfaces.AttackType.PROJECTILE;
import static org.bingo4.Interfaces.AttackType.UNKNOWN;
import static org.bukkit.event.entity.EntityDamageEvent.DamageCause.FALL;

public class onDamage extends PlayerCombat {
    public onDamage() {
    }

    @EventHandler
    public void onLobbyTriggerFightPit(EntityDamageEvent event) {
        if (!plugin.getGameState().inLobby() || !(event.getEntity() instanceof Player player)) return;
        PlayerData playerData = PlayerUtil.getPlayerData(player);
        if (playerData == null) return;
        if (event.getCause().equals(FALL)
                && playerData.checkLobbyState(0)
                && plugin.getLobby().getFightPit().contains(player.getBoundingBox())) {
            playerData.resetForLobbyCombat();
        }
    }

    @EventHandler
    public void onDamaged(EntityDamageByEntityEvent event) {
        if (/*!plugin.getGameState().inGame() ||*/ !(event.getEntity() instanceof LivingEntity victimEntity)) return;

        AttackType attackType = dealWithDifferentAttackTypes(event);

        if (isPlayerVictim(event)) {
            Player victim = (Player) event.getEntity();
            PlayerData victimData = PlayerUtil.getPlayerData(victim);


            if (victimData != null && event.getDamageSource().getCausingEntity() instanceof LivingEntity attackerEntity) {
                playerDamagedEffects(event, victimData, attackerEntity, attackType);
                victimData.getPlayerAbilities().processListener(ability -> ability.uponBeingDamagedByEntity(event, victimData, attackerEntity, attackType, isPlayerAttacker(event)));
            }

            Pair<Player, Boolean> damageData = setDamageMetadata(event, victim);
            if (damageData == null) return;
            Player attacker = damageData.getLeft();

            if (canNotDamage(attacker, victim)) {
                event.setCancelled(true);
                return;
            }
        }

        if (isPlayerAttacker(event)) {
            Player attacker = (Player) event.getDamageSource().getCausingEntity();
            PlayerData attackerData = PlayerUtil.getPlayerData(attacker);

            if (attackerData != null) {
                attackerData.getPlayerAbilities().processListener(ability -> ability.uponDamagingEntity(event, attackerData, victimEntity, attackType, isPlayerVictim(event)));
            }
        }
    }

    private AttackType dealWithDifferentAttackTypes(EntityDamageByEntityEvent event) {
        AttackType attackType = UNKNOWN;

        if (isAbilityAttack(event)) {
            return ABILITY;
        }

        if (isMeleeAttack(event)) {
            dealWithMeleeAttacks(event);
            attackType = MELEE;
        }

        if (isProjectileAttack(event)) {
            AbstractArrow arrow = (AbstractArrow) event.getDamager();
            setSpecialArrowIfNecessary(event, arrow.getWeapon());
            attackType = PROJECTILE;
        }

        if (event.getDamager() instanceof Explosive explosive) {
            dealWithExplosiveDamage(explosive, event);
            attackType = EXPLOSION;
        }

        return attackType;
    }

    //====================================================================================
    private boolean isAnAxe(ItemStack item) {
        Material type = item.getType();
        return type == Material.WOODEN_AXE ||
                type == Material.STONE_AXE ||
                type == Material.IRON_AXE ||
                type == Material.GOLDEN_AXE ||
                type == Material.DIAMOND_AXE ||
                type == Material.NETHERITE_AXE;
    }

    private boolean isMeleeAttack(EntityDamageByEntityEvent event) {
        return event.getDamager() instanceof LivingEntity && !event.getCause().equals(EntityDamageEvent.DamageCause.CUSTOM);
    }

    private boolean isAbilityAttack(EntityDamageByEntityEvent event) {
        return event.getDamageSource()
                .getDamageContext()
                .get(AttackType.ABILITY_DAMAGE)
                .orElse(false);
    }

    private boolean isProjectileAttack(EntityDamageByEntityEvent event) {
        return event.getDamager() instanceof AbstractArrow;
    }

    private boolean isPlayerAttacker(EntityDamageByEntityEvent event) {
        return event.getDamageSource().getCausingEntity() instanceof Player;
    }

    private boolean isPlayerVictim(EntityDamageByEntityEvent event) {
        return event.getEntity() instanceof Player;
    }

    //====================================================================================

    private void dealWithMeleeAttacks(EntityDamageByEntityEvent event) {
        LivingEntity attacker =  (LivingEntity) event.getDamager();
        LivingEntity victim = (LivingEntity) event.getEntity();
        EntityEquipment equipment = attacker.getEquipment();
        if (equipment == null) return;
//        Weapon weapon = Weapon.findCustomWeapon(equipment.getItemInMainHand());
//        if (weapon != null) event.setCancelled(!weapon.onCustomWeaponUse(event, attacker, victim));
    }

    private void setSpecialArrowIfNecessary(EntityDamageByEntityEvent event, ItemStack weapon) {
        try {
            TextUtil.debugText("[Special Arrow] Attempting to find custom weapon... ");
            ShootsProjectiles customWeapon = ShootsProjectiles.getProjectile(weapon);
            if (customWeapon != null && (!(event.getEntity() instanceof Player) || event.getFinalDamage() != 0) &&
                    event.getEntity() instanceof LivingEntity livingEntity) {
                TextUtil.debugText("[Special Arrow] Weapon found!");
                double newDamage = customWeapon.setProjectileComponent(event, livingEntity);
                if (newDamage != -1) event.setDamage(newDamage);
            }
        } catch (Exception ignored) {}
    }

    private void dealWithExplosiveDamage(Explosive explosive, EntityDamageByEntityEvent event) {
//        Entity victim = event.getEntity();
//        Entity owner = explosive instanceof TNTPrimed tnt ? tnt.getSource() :
//                explosive instanceof Projectile projectile ? (Entity) projectile.getShooter() : null;
//
//        if (!(victim instanceof Player) && owner != null && !(owner instanceof Player)) {
//            TextUtil.debugText("Explosive", "reducing damage for" + victim.getName());
//            event.setDamage(event.getDamage()/10);
//        }
    }


    private void entityDamagedEffects(EntityDamageByEntityEvent event, LivingEntity victim) {
//        victim.setNoDamageTicks(7);

//        setSpecialArrowIfNecessary(event); //Called somewhere else
    }


    private void playerDamagedEffects(EntityDamageByEntityEvent event, PlayerData victimData, LivingEntity attackingEntity, AttackType attackType) {
        Player victim = victimData.getPlayer();
        CombatTimer.getInstance().setCooldownTimer(victim);
        setShieldCooldown(event, victimData, attackingEntity, attackType);
        if (victim.isGliding()) {
            victim.setGliding(false);
            TextUtil.debugText("Set Gliding false");
        }
        if (isProjectileAttack(event) && isPlayerAttacker(event)) {
            sendArrowDamageMessage(victim, (Player) ((AbstractArrow) event.getDamager()).getShooter(), event);
        }
    }


    private void setShieldCooldown(EntityDamageByEntityEvent event, PlayerData victimData, LivingEntity attackerEntity, AttackType attackType) {
        Player victim = (Player) event.getEntity();
        if (isBlockingWithShield(victim, event)) {
            int shieldCooldown = Math.clamp((int) event.getDamage(), 3, 20);
            TextUtil.debugText(victim.getName() + " Shield Cooldown = " + shieldCooldown + "sec");
            victim.setCooldown(Material.SHIELD, shieldCooldown * 20);
            victimData.getPlayerAbilities().processListener(ability -> ability.uponBlockingAttackFromEntity(event, victimData, attackerEntity, attackType, isPlayerAttacker(event)));
        }
    }

    private boolean isBlockingWithShield(Player player, EntityDamageByEntityEvent event) {
        return player.isBlocking() && event.getFinalDamage() <= 0;
    }

    //====================================================================================

    private Pair<Player, Boolean> setDamageMetadata(EntityDamageByEntityEvent event, Player victim) {
        if (isMeleeAttack(event) && isPlayerAttacker(event)) {
            victim.setMetadata(getDamageSourceKey(), new FixedMetadataValue(plugin, getPLAYER_DAMAGE()));
            return Pair.of((Player) event.getDamager(), true);
        } else if (isProjectileAttack(event) && isPlayerAttacker(event)) {
            victim.setMetadata(getDamageSourceKey(), new FixedMetadataValue(plugin, getPLAYER_DAMAGE()));
            Player attacker = (Player) ((AbstractArrow) event.getDamager()).getShooter();
            return Pair.of(attacker, false);
        } else {
            victim.setMetadata(getDamageSourceKey(), new FixedMetadataValue(plugin, event.getCause().toString()));
            return null;
        }
    }

    private void sendArrowDamageMessage(Player victim, Player damager, EntityDamageByEntityEvent event) {
        double health = victim.getHealth()/* + victim.getAbsorptionAmount() */- event.getFinalDamage();
        if (health <= 0) return;
        Component name = TextUtil.makeText(victim.getName(), TextUtil.RED);
        Component isAt = TextUtil.makeText(" is at ", TextUtil.YELLOW);
//        BigDecimal.valueOf(health).setScale(1, RoundingMode.HALF_UP)
        Component num = TextUtil.makeText(  (double) ((int) (health * 10))/10 + "", TextUtil.RED);
        Component hp = TextUtil.makeText(" HP!", TextUtil.YELLOW);
        damager.sendMessage(name.append(isAt).append(num).append(hp));
    }

    //=====================================================================================================================

    private boolean canNotDamage(Player attacker, Player victim) {
        PlayerData attackerData = PlayerUtil.getPlayerData(attacker);
        return (attackerData == null ||
                attackerData.getPlayerTeam().getTeam().getOtherTeamMembers(attacker).contains(victim) ||
                plugin.getGameState().canNotPVP());
    }



}
