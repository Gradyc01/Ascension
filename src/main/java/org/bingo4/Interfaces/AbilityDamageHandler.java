package org.bingo4.Interfaces;

import org.bukkit.entity.LivingEntity;

public interface AbilityDamageHandler {
    /**
     * Sets any projectile component that needs to be set.
     * Returns the new damage value of the event, -1 if not want it to change*/
    double setAbilityDamage(LivingEntity attacker, LivingEntity victim, boolean isPlayerVictim, boolean isPlayerAttacker);
}
