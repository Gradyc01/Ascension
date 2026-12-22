package org.bingo4.Mobs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.event.entity.EntityRemoveEvent;

public class ThrowableItem extends ItemEntity {
    private static final int GROUND_LIFETIME_TICKS = 5 * 60 * 20; // default ground lifetime (pick your value)
    private static final int AFTER_HIT_TICKS = 30 * 20;           // remaining ground time after a hit

    private int groundTicks = 0;
    private int groundLimit = GROUND_LIFETIME_TICKS;

    private final float damage;
    private final boolean discardOnHit;

    public ThrowableItem(Location loc, org.bukkit.inventory.ItemStack bukkitStack,
                         float damage, boolean discardOnHit) {
        super(((CraftWorld) loc.getWorld()).getHandle(),
                loc.getX(), loc.getY(), loc.getZ(),
                CraftItemStack.asNMSCopy(bukkitStack));
        this.damage = damage;
        this.discardOnHit = discardOnHit;

        // Never pickable, and (as a side effect) never merges with other items,
        // since isMergable() is false while pickupDelay == 32767.
        this.setNeverPickUp();
    }

    /** Throw it: set velocity, owner, then spawn. */
    public void launch(Vec3 velocity, org.bukkit.entity.LivingEntity owner) {
        this.setDeltaMovement(velocity);
        if (owner != null) {
            this.setThrower(((CraftEntity) owner).getHandle());
        }
        this.level().addFreshEntity(this);
    }

    @Override
    public void tick() {
        super.tick();
        tickHit();
        tickGroundDespawn();
    }

//    @Override
//    public void playerTouch(Player player) {
//        if (!(this.level() instanceof ServerLevel serverLevel)) return;
//        if (!player.isAlive() || player.isSpectator()) return;
//
//        Entity owner = this.getOwner();
//        if (owner != null && owner.getUUID().equals(player.getUUID())) return; // don't hit the thrower
//
//        DamageSource source = serverLevel.damageSources().thrown(this, owner);
//        if (player.hurtServer(serverLevel, source, this.damage) && this.discardOnHit) {
//            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT);
//        }
//    }

    private void tickHit() {
        if (this.isRemoved()) return;
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        Entity owner = this.getOwner();
        AABB box = this.getBoundingBox().inflate(0.1);

        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, box)) {
            if (!target.isAlive() || target.isSpectator() || !target.isAttackable()) continue;
            if (owner != null && target.getUUID().equals(owner.getUUID())) continue;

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