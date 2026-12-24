package org.bingo4.Mobs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.event.entity.EntityRemoveEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ThrowableItem extends ItemEntity {

    private static final int GROUND_LIFETIME_TICKS = 30 * 20; // default ground lifetime (pick your value)
    private static final int AFTER_HIT_TICKS = 30 * 20;           // remaining ground time after a surviving hit
    private static final double HIT_MARGIN = 0.3;                 // extra reach around targets

    private final float damage;
    private final boolean discardOnHit;

    private int groundTicks = 0;
    private int groundLimit = GROUND_LIFETIME_TICKS;

    public ThrowableItem(Location loc, org.bukkit.inventory.ItemStack bukkitStack,
                  float damage, boolean discardOnHit) {
        super(((CraftWorld) loc.getWorld()).getHandle(),
                loc.getX(), loc.getY(), loc.getZ(),
                CraftItemStack.asNMSCopy(bukkitStack));
        this.damage = damage;
        this.discardOnHit = discardOnHit;

        // Never pickable, and never merges with other items
        // (isMergable() is false while pickupDelay == 32767).
        this.setNeverPickUp();
        this.canMobPickup = false;
    }

    /** Throw it: set velocity, owner, then spawn. */
    public void launch(Vec3 velocity, org.bukkit.entity.LivingEntity owner) {
        this.setDeltaMovement(velocity);
        if (owner != null) {
            this.setThrower(((CraftEntity) owner).getHandle());
        }
        this.level().addFreshEntity(this);
    }

    // Optional: flatter, more projectile-like flight for fast throws.
    // @Override
    // public double getDefaultGravity() {
    //     return 0.01;
    // }

    @Override
    public void playerTouch(Player player) {
        // Intentionally empty: hits are handled in tickHit(), and this blocks any pickup path.
    }

    @Override
    public void tick() {
        super.tick();
        tickHit();
        tickGroundDespawn();
    }

    @Override
    public void inactiveTick() {
        super.inactiveTick();
        tickGroundDespawn();
    }

    private void tickHit() {
        if (this.isRemoved()) return;
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        Entity owner = this.getOwner();

        // xo/yo/zo hold this tick's starting position, position() is where it ended up.
        Vec3 start = new Vec3(this.xo, this.yo, this.zo);
        Vec3 end = this.position();

        // Broad phase: everything near the swept path.
        AABB sweep = this.getBoundingBox()
                .minmax(new AABB(start, start).inflate(0.125))
                .inflate(HIT_MARGIN);

        List<LivingEntity> hits = new ArrayList<>();
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, sweep)) {
            if (!target.isAlive() || target.isSpectator() || !target.isAttackable()) continue;
            if (owner != null && target.getUUID().equals(owner.getUUID())) continue;

            // Narrow phase: does the item's path pass through the target's (inflated) box?
            AABB targetBox = target.getBoundingBox().inflate(HIT_MARGIN + 0.125);
            if (targetBox.contains(start) || targetBox.clip(start, end).isPresent()) {
                hits.add(target);
            }
        }
        if (hits.isEmpty()) return;

        // Closest to where the item started this tick gets hit first.
        hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(start)));

        for (LivingEntity target : hits) {
            DamageSource source = serverLevel.damageSources().thrown(this, owner);
            if (target.hurtServer(serverLevel, source, this.damage)) {
                if (this.discardOnHit) {
                    this.discard(EntityRemoveEvent.Cause.HIT);
                    return;
                }
                // Only ever shorten the timer, never extend it.
                this.groundLimit = Math.min(this.groundLimit, this.groundTicks + AFTER_HIT_TICKS);
            }
        }
    }

    private void tickGroundDespawn() {
        if (this.isRemoved() || this.level().isClientSide()) return;

        if (this.onGround() && ++this.groundTicks >= this.groundLimit) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
    }
}