package org.bingo4.Interfaces;

import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public enum AttackType {
    MELEE("melee"),
    PROJECTILE("projectile"),
    EXPLOSION("explosion"),
    UNKNOWN("unknown"),
    ABILITY("ability");

    private final String type;
//    private final AbilityDamageHandler handler;
    AttackType(String type) {
        this.type = type;
//        this.handler = null;
    }

//    AttackType(AbilityDamageHandler handler) {
//        this.type = "ability";
//        this.handler = handler;
//    }
//
    public boolean isAbilityDamage() {
        return type.equals(ABILITY.type);
    }

    public void createAbilityDamageEvent(LivingEntity attacker, LivingEntity victim, AbilityDamageHandler handler) {
        if (!isAbilityDamage()) {
            throw new RuntimeException("AttackType is not an ability");
        }

        DamageSource damageSource = DamageSource.builder(DamageType.GENERIC)
                .withCausingEntity(attacker)
                .withDamageLocation(victim.getLocation())
                .withDirectEntity(attacker)
                .build();

        victim.damage(handler.setAbilityDamage(attacker, victim,
                victim instanceof Player, attacker instanceof Player), damageSource);
    }

//    public void createAbilityDamageEvent(LivingEntity attacker, LivingEntity victim) {
//        if (!isAbilityDamage()) {
//            throw new RuntimeException(String.format("AttackType %s is not an ability and does not possess a Handler, " +
//                    "please use isAbilityDamage() beforehand", type));
//        }
//        DamageSource damageSource = DamageSource.builder(DamageType.PLAYER_ATTACK)
//                .withCausingEntity(attacker)
//                .withDamageLocation(victim.getLocation())
//                .withDirectEntity(attacker)
//                .build();
//        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim, EntityDamageEvent.DamageCause.CUSTOM, damageSource,
//                Map.of(EntityDamageEvent.DamageModifier.BASE, 1.0), new HashMap<>(), true);
//        event.callEvent();
//        victim.damage(event.getDamage(), attacker);
//    }

//
//    public AbilityDamageHandler getAbilityDamageHandler() {
//        if (handler != null) {
//            return handler;
//        }
//        throw new RuntimeException(String.format("AttackType %s is not an ability and does not possess a Handler, " +
//                "please use isAbilityDamage() beforehand", isAbilityDamage()));
//    }
//
}
