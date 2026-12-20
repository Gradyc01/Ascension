package org.bingo4.Player.Cooldowns;

import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.Scoreboards.GameBoard;
import org.bingo4.Utility.TextUtil;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Tracks cooldowns per PlayerData. Must only be used from the main server thread.
 *
 * A PlayerData can hold at most one cooldown per CooldownAble. CooldownAbles are
 * compared with equals()/hashCode(), so use singletons/enums (or override equals)
 * for cooldown types that should count as "the same".
 *
 * The repeating task adapts to what is happening:
 *  - no progressing cooldowns          -> no task at all
 *  - all of them have a while to go    -> SLOW loop (every 20 ticks), mainly for visuals
 *  - any of them is about to finish    -> FAST loop (every 2 ticks) until it has finished
 *
 * Because the loop period varies, time is NOT counted per loop run. Every cooldown stores
 * the server tick at which its "remaining" value was last accurate and elapsed time is
 * derived from that, so the countdown is exact whatever the loop period is.
 */
public class PlayerCooldowns {

    /** Loop period while nothing is close to finishing. */
    private static final int SLOW_PERIOD = 40;
    /** Loop period while something is about to finish. */
    private static final int FAST_PERIOD = 10;
    /**
     * A progressing cooldown with this many ticks (or fewer) left forces the fast loop.
     * Must be >= SLOW_PERIOD, otherwise a cooldown could finish between two slow runs.
     */
    private static final int FAST_THRESHOLD = SLOW_PERIOD;

    private final Bingo4 plugin = Bingo4.getInstance();

    /** PlayerData -> (CooldownAble -> state) */
    private final Map<PlayerData, Map<CooldownAble, ActiveCooldown>> cooldowns = new HashMap<>();

    private BukkitTask task = null;
    /** Period of the running task, or 0 if there is none. */
    private int currentPeriod = 0;
    /** True while periodicLoop is running; task changes are deferred until it ends. */
    private boolean looping = false;

    public PlayerCooldowns() {

    }

    /** Mutable state of one running cooldown. */
    private static final class ActiveCooldown {
        int total;            // length used for percentage calculations
        int remaining;        // ticks left as of lastUpdateTick
        int lastUpdateTick;   // server tick at which "remaining" was last accurate

        ActiveCooldown(int ticks, int nowTick) {
            this.total = ticks;
            this.remaining = ticks;
            this.lastUpdateTick = nowTick;
        }
    }

    // ------------------------------------------------------------------
    // Adding / refreshing
    // ------------------------------------------------------------------

    /**
     * Adds a cooldown. If the player already has this cooldown active it is refreshed
     * to the new tick value instead (uponInflicted is NOT called a second time).
     *
     * Note: in the slow loop the first periodic() call can come up to 20 ticks after this,
     * so draw the initial visuals from uponInflicted.
     */
    public void addCooldown(PlayerData playerData, CooldownAble cooldown, int ticks) {
        if (ticks <= 0) {
            // Nothing to wait for. Finish immediately if it was active.
            cooldownFinished(playerData, cooldown);
            return;
        }

        Map<CooldownAble, ActiveCooldown> active = cooldowns.computeIfAbsent(playerData, k -> new HashMap<>());
        ActiveCooldown existing = active.get(cooldown);

        if (existing != null) {
            existing.total = ticks;
            existing.remaining = ticks;
            existing.lastUpdateTick = now();
            updateTaskState();
            return;
        }

        active.put(cooldown, new ActiveCooldown(ticks, now()));
        updateTaskState();
        cooldown.uponInflicted(playerData);
    }

    /**
     * Resets an active cooldown to a new length.
     * @return false if the cooldown isn't active (nothing is added).
     */
    public boolean refreshCooldown(PlayerData playerData, CooldownAble cooldown, int ticks) {
        if (!hasCooldown(playerData, cooldown)) return false;
        addCooldown(playerData, cooldown, ticks);
        return true;
    }

    /**
     * Adds (or subtracts, if negative) ticks to an active cooldown. Works for both
     * progressing and non-progressing cooldowns. If the result is 0 or less the
     * cooldown finishes immediately.
     *
     * If the cooldown is extended past its original length, the "total" grows with it
     * so the percentage never exceeds 100.
     *
     * @return false if the cooldown isn't active.
     */
    public boolean adjustCooldown(PlayerData playerData, CooldownAble cooldown, int deltaTicks) {
        ActiveCooldown ac = getActive(playerData, cooldown);
        if (ac == null) return false;

        int now = now();
        int updated = remainingAt(ac, isTicking(cooldown), now) + deltaTicks;
        if (updated <= 0) {
            cooldownFinished(playerData, cooldown);
        } else {
            ac.remaining = updated;
            ac.lastUpdateTick = now;
            ac.total = Math.max(ac.total, updated);
            updateTaskState(); // may have moved in/out of the "about to finish" window
            cooldown.periodic(playerData);
            globalPeriodic(playerData);
        }
        return true;
    }

    private void globalPeriodic(PlayerData playerData) {
        playerData.getPlayerScoreboard().updateAbilities();
    }

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    public boolean hasCooldown(PlayerData playerData, CooldownAble cooldown) {
        return getActive(playerData, cooldown) != null;
    }

    /** @return remaining ticks (exact, even between loop runs), or -1 if the cooldown isn't active. */
    public int getRemainingTicks(PlayerData playerData, CooldownAble cooldown) {
        ActiveCooldown ac = getActive(playerData, cooldown);
        return ac == null ? -1 : Math.max(0, remainingNow(cooldown, ac));
    }

    /**
     * Percentage of the cooldown that is still REMAINING: 100.0 right after it was
     * applied, 0.0 when it is finished. Returns 0.0 if the cooldown isn't active.
     */
    public double getCooldownPercentage(PlayerData playerData, CooldownAble cooldown) {
        ActiveCooldown ac = getActive(playerData, cooldown);
        if (ac == null || ac.total <= 0) return 0.0;
        int remaining = Math.max(0, remainingNow(cooldown, ac));
        return Math.min(100.0, (remaining * 100.0) / ac.total);
    }

    /**
     * Percentage of the cooldown that has ELAPSED: 0.0 right after it was applied,
     * 100.0 when finished. Returns 100.0 if the cooldown isn't active.
     * Handy for filling progress bars.
     */
    public double getCooldownElapsedPercentage(PlayerData playerData, CooldownAble cooldown) {
        return 100.0 - getCooldownPercentage(playerData, cooldown);
    }

    private ActiveCooldown getActive(PlayerData playerData, CooldownAble cooldown) {
        Map<CooldownAble, ActiveCooldown> active = cooldowns.get(playerData);
        return active == null ? null : active.get(cooldown);
    }

    // ------------------------------------------------------------------
    // Time helpers
    // ------------------------------------------------------------------

    private int now() {
        return plugin.getServer().getCurrentTick();
    }

    private boolean canProgress() {
        return plugin.getGameState().canProgressAbilities();
    }

    /** Whether this cooldown is currently counting down by itself. */
    private boolean isTicking(CooldownAble cooldown) {
        return cooldown.progressesWithTime() && canProgress();
    }

    /** Remaining ticks as of tick "now", without modifying anything. */
    private int remainingAt(ActiveCooldown ac, boolean ticking, int now) {
        return ticking ? ac.remaining - (now - ac.lastUpdateTick) : ac.remaining;
    }

    private int remainingNow(CooldownAble cooldown, ActiveCooldown ac) {
        return remainingAt(ac, isTicking(cooldown), now());
    }

    // ------------------------------------------------------------------
    // Task management
    // ------------------------------------------------------------------

    /**
     * @return 0 if no task is needed, FAST_PERIOD if a progressing cooldown is about to
     *         finish, otherwise SLOW_PERIOD.
     */
    private int desiredPeriod() {
        boolean canProgress = canProgress();
        int now = now();
        boolean anyProgressing = false;

        for (Map<CooldownAble, ActiveCooldown> active : cooldowns.values()) {
            for (Map.Entry<CooldownAble, ActiveCooldown> entry : active.entrySet()) {
                if (!entry.getKey().progressesWithTime()) continue;
                anyProgressing = true;
                if (remainingAt(entry.getValue(), canProgress, now) <= FAST_THRESHOLD) {
                    return FAST_PERIOD;
                }
            }
        }
        return anyProgressing ? SLOW_PERIOD : 0;
    }

    /** Starts, stops or re-times the repeating task to match the current cooldowns. */
    private void updateTaskState() {
        if (looping) return; // periodicLoop calls this once when it is done

        int desired = desiredPeriod();
        if (desired == currentPeriod) return;

        if (task != null) {
            task.cancel();
            task = null;
        }
        currentPeriod = desired;
        if (desired > 0) {
            task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::periodicLoop, desired, desired);
        }
    }

    // ------------------------------------------------------------------
    // Loop
    // ------------------------------------------------------------------

    private void periodicLoop() {
        looping = true;
        try {
            boolean canProgress = canProgress();
            int now = now();
            int numUpdates = 0; //Logging Variable

            // Iterate over snapshots: callbacks (periodic/uponFinished) are free to add,
            // refresh, adjust or finish cooldowns while we're looping.
            for (PlayerData playerData : new ArrayList<>(cooldowns.keySet())) {
                Map<CooldownAble, ActiveCooldown> active = cooldowns.get(playerData);
                if (active == null) continue;

                for (CooldownAble cooldown : new ArrayList<>(active.keySet())) {
                    if (!cooldown.progressesWithTime()) continue;

                    // Re-read each time: an earlier callback may have finished/changed it.
                    ActiveCooldown ac = active.get(cooldown);
                    if (ac == null) continue;

                    if (!canProgress) {
                        ac.lastUpdateTick = now; // paused: don't let the paused time count later
                        continue;
                    }

                    ac.remaining -= now - ac.lastUpdateTick;
                    ac.lastUpdateTick = now;
                    numUpdates++;

                    if (ac.remaining <= 0) {
                        cooldownFinished(playerData, cooldown);
                    } else {
                        cooldown.periodic(playerData);
                    }
                }
                globalPeriodic(playerData);
            }
            TextUtil.debugText(String.format("[Player Cooldowns] Updated %s Cooldowns", numUpdates));
        } finally {
            looping = false;
        }
        updateTaskState();
    }

    // ------------------------------------------------------------------
    // Finishing
    // ------------------------------------------------------------------

    /**
     * Ends a cooldown and calls uponFinished. Safe to call from anywhere (including
     * prematurely). The entry is removed BEFORE the callback, so the loop will never
     * finish it a second time, and calling this twice only fires uponFinished once.
     */
    public void cooldownFinished(PlayerData playerData, CooldownAble cooldownAble) {
        Map<CooldownAble, ActiveCooldown> active = cooldowns.get(playerData);
        if (active == null || active.remove(cooldownAble) == null) return; // not active / already finished

        if (active.isEmpty()) {
            cooldowns.remove(playerData);
        }
        updateTaskState();
        cooldownAble.uponFinished(playerData);
    }

    // ------------------------------------------------------------------
    // Cleanup
    // ------------------------------------------------------------------

    /** Silently removes a cooldown without calling uponFinished. */
    public void cancelCooldown(PlayerData playerData, CooldownAble cooldown) {
        Map<CooldownAble, ActiveCooldown> active = cooldowns.get(playerData);
        if (active == null) return;
        active.remove(cooldown);
        if (active.isEmpty()) cooldowns.remove(playerData);
        updateTaskState();
    }

    /** Silently removes every cooldown for a player (e.g. on quit / game end). */
    public void clearCooldowns(PlayerData playerData) {
        cooldowns.remove(playerData);
        updateTaskState();
    }

    /** Call from onDisable. */
    public void shutdown() {
        cooldowns.clear();
        updateTaskState();
    }
}