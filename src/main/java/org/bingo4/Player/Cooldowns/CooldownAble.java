package org.bingo4.Player.Cooldowns;

import org.bingo4.Player.Data.PlayerData;

public interface CooldownAble {

    void uponInflicted(PlayerData playerData);
    void periodic(PlayerData playerData);
    void uponFinished(PlayerData playerData);

    /**
     * Whether this cooldown counts down on its own. Return false for cooldowns that
     * only change through PlayerCooldowns#adjustCooldown (or finish via
     * PlayerCooldowns#cooldownFinished). Non-progressing cooldowns never receive
     * periodic() calls.
     */
    default boolean progressesWithTime() {
        return true;
    }
}