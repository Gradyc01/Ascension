package org.bingo4.Utility;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Reusable area-query helpers for abilities.
 * Both queries do a cheap axis-aligned broad phase via Bukkit, then an exact shape test.
 */
public final class TargetFinder {

    private TargetFinder() {}

    /**
     * Horizontal "forward" unit vector from yaw only (never zero, even when looking straight up/down).
     */
    public static Vector horizontalForward(Location loc) {
        double yawRad = Math.toRadians(loc.getYaw());
        return new Vector(-Math.sin(yawRad), 0, Math.cos(yawRad));
    }

    /**
     * Cone: every living entity within {@code range} blocks of the origin whose center lies within
     * {@code angleDegrees} (full cone angle, e.g. 60 = 30 degrees each side of the look direction).
     * The cone follows the full 3D look direction (including pitch).
     */
    public static List<LivingEntity> getInCone(Location origin, double range, double angleDegrees,
                                               Predicate<LivingEntity> filter) {
        List<LivingEntity> result = new ArrayList<>();
        World world = origin.getWorld();
        if (world == null) return result;

        Vector dir = origin.getDirection().normalize();
        double cosHalfAngle = Math.cos(Math.toRadians(angleDegrees / 2.0));
        double rangeSq = range * range;

        for (Entity e : world.getNearbyEntities(origin, range, range, range)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (filter != null && !filter.test(living)) continue;

            Vector toTarget = center(living).subtract(origin.toVector());
            double distSq = toTarget.lengthSquared();
            if (distSq > rangeSq) continue;

            // Entity practically on top of the origin: always counts
            if (distSq < 0.25) {
                result.add(living);
                continue;
            }

            double cos = toTarget.dot(dir) / Math.sqrt(distSq);
            if (cos >= cosHalfAngle) result.add(living);
        }
        return result;
    }

    /**
     * Pitch-independent cone: a horizontal sector that only follows the player's yaw.
     * The angle is measured on the horizontal plane (entity height is ignored for the angle),
     * and height is limited separately so the sector doesn't hit things far above or below.
     *
     * @param angleDegrees full sector angle on the horizontal plane
     * @param height       how far above the origin's Y entities still count
     * @param below        how far below the origin's Y entities still count
     */
    public static List<LivingEntity> getInConeHorizontal(Location origin, double range, double angleDegrees,
                                                         double height, double below,
                                                         Predicate<LivingEntity> filter) {
        List<LivingEntity> result = new ArrayList<>();
        World world = origin.getWorld();
        if (world == null) return result;

        Vector forward = horizontalForward(origin);
        double cosHalfAngle = Math.cos(Math.toRadians(angleDegrees / 2.0));
        double rangeSq = range * range;
        double reachY = Math.max(height, below);

        for (Entity e : world.getNearbyEntities(origin, range, Math.max(range, reachY), range)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (filter != null && !filter.test(living)) continue;

            Vector rel = center(living).subtract(origin.toVector());

            // Vertical band check
            double dy = rel.getY();
            if (dy > height || dy < -below) continue;

            // Flatten to the horizontal plane for distance and angle
            rel.setY(0);
            double distSq = rel.lengthSquared();
            if (distSq > rangeSq) continue;

            // Entity practically on top of the origin: always counts
            if (distSq < 0.25) {
                result.add(living);
                continue;
            }

            double cos = rel.dot(forward) / Math.sqrt(distSq);
            if (cos >= cosHalfAngle) result.add(living);
        }
        return result;
    }

    /**
     * Circle: every living entity whose center is within {@code radius} blocks horizontally of the origin,
     * limited to a vertical band ({@code height} above and {@code below} beneath the origin's Y).
     */
    public static List<LivingEntity> getInCylinder(Location origin, double radius, double height, double below,
                                                   Predicate<LivingEntity> filter) {
        List<LivingEntity> result = new ArrayList<>();
        World world = origin.getWorld();
        if (world == null) return result;

        double radiusSq = radius * radius;
        for (Entity e : world.getNearbyEntities(origin, radius, Math.max(height, below), radius)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (filter != null && !filter.test(living)) continue;

            Vector rel = center(living).subtract(origin.toVector());
            double dy = rel.getY();
            if (dy > height || dy < -below) continue;

            if (rel.getX() * rel.getX() + rel.getZ() * rel.getZ() <= radiusSq) result.add(living);
        }
        return result;
    }

                /**
                 * Box: oriented rectangular area in front of the origin, rotated with the player's yaw only
                 * (so looking up/down does not tilt it).
                 *
                 * @param length how far in front of the origin the box reaches
                 * @param width  total side-to-side width (centered on the look line)
                 * @param height how far above the origin's feet the box reaches
                 * @param below  how far below the origin the box reaches (0 = feet level; use ~1 for a bit of leniency)
                 */
    public static List<LivingEntity> getInBox(Location origin, double length, double width,
                                              double height, double below,
                                              Predicate<LivingEntity> filter) {
        List<LivingEntity> result = new ArrayList<>();
        World world = origin.getWorld();
        if (world == null) return result;

        Vector forward = horizontalForward(origin);
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0)); // unit length, horizontal
        double halfWidth = width / 2.0;

        // Broad phase: sphere-ish AABB that safely contains the box
        double reach = Math.max(length, Math.max(halfWidth, Math.max(height, below)));
        for (Entity e : world.getNearbyEntities(origin, reach, reach, reach)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (filter != null && !filter.test(living)) continue;

            // Convert entity center into the box's local space
            Vector rel = center(living).subtract(origin.toVector());
            double f = rel.dot(forward);
            double r = rel.dot(right);
            double u = rel.getY();

            if (f >= 0 && f <= length && Math.abs(r) <= halfWidth && u >= -below && u <= height) {
                result.add(living);
            }
        }
        return result;
    }

    private static Vector center(LivingEntity e) {
        BoundingBox box = e.getBoundingBox();
        return new Vector(box.getCenterX(), box.getCenterY(), box.getCenterZ());
    }
}