package org.bingo4.Interfaces;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.pointer.Pointer;
import net.kyori.adventure.pointer.Pointers;
import org.bingo4.Bingo4;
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

    public static final Pointer<Boolean> ABILITY_DAMAGE =
            Pointer.pointer(Boolean.class, Key.key(Bingo4.getInstance().getName(), "ability_damage"));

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
            throw new IllegalStateException("AttackType is not an ability");
        }

        DamageType type = attacker instanceof Player
                ? DamageType.PLAYER_ATTACK
                : DamageType.MOB_ATTACK;

        DamageSource damageSource = DamageSource.builder(type)
                .withCausingEntity(attacker)
                .withDirectEntity(attacker)
                .withDamageContext(context -> context.withStatic(ABILITY_DAMAGE, true))
                .build();

        double damage = handler.setAbilityDamage(attacker, victim,
                victim instanceof Player, attacker instanceof Player);

        victim.damage(damage, damageSource);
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
