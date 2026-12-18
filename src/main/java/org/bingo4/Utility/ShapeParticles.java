package org.bingo4.Utility;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Draws the footprint of an area on the floor with block particles.
 * The shapes match TargetFinder.getInBox and TargetFinder.getInConeHorizontal
 * (both follow yaw only, measured from the given origin).
 *
 * Each particle uses the BlockData of the block it sits on, so the effect looks like
 * the actual floor being kicked up. Points with no ground nearby are skipped.
 *
 * Pass player.getLocation() (feet) as the origin.
 */
public final class ShapeParticles {

    private ShapeParticles() {}

    // How many blocks above/below the origin's Y we look for ground
    private static final int GROUND_SEARCH_UP = 1;
    private static final int GROUND_SEARCH_DOWN = 5;

    // ---------------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------------

    /** Particles spread across the whole box footprint. */
    public static void fillBox(Location origin, double length, double width, double spacing, Particle particle) {
        spawnOnGround(origin.getWorld(), sampleBoxFill(origin, length, width, spacing), origin, particle);
    }

    /** Particles along the border of the box footprint only. */
    public static void outlineBox(Location origin, double length, double width, double spacing, Particle particle) {
        spawnOnGround(origin.getWorld(), sampleBoxOutline(origin, length, width, spacing), origin, particle);
    }

    /** Particles spread across the whole sector footprint. */
    public static void fillSector(Location origin, double range, double angleDegrees, double spacing, Particle particle) {
        spawnOnGround(origin.getWorld(), sampleSectorFill(origin, range, angleDegrees, spacing), origin, particle);
    }

    /** Particles along the border of the sector footprint only (two edges + the arc). */
    public static void outlineSector(Location origin, double range, double angleDegrees, double spacing, Particle particle) {
        spawnOnGround(origin.getWorld(), sampleSectorOutline(origin, range, angleDegrees, spacing), origin, particle);
    }

    // ---------------------------------------------------------------------
    // Sampling: returns flat (x, z) points. Kept separate so other effects can reuse them.
    // ---------------------------------------------------------------------

    public static List<Vector> sampleBoxFill(Location origin, double length, double width, double spacing) {
        List<Vector> points = new ArrayList<>();
        Vector forward = TargetFinder.horizontalForward(origin);
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0));
        double half = width / 2.0;

        for (double f = 0; f <= length; f += spacing) {
            for (double r = -half; r <= half; r += spacing) {
                points.add(boxPoint(origin, forward, right, f, r));
            }
        }
        return points;
    }

    public static List<Vector> sampleBoxOutline(Location origin, double length, double width, double spacing) {
        List<Vector> points = new ArrayList<>();
        Vector forward = TargetFinder.horizontalForward(origin);
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0));
        double half = width / 2.0;

        // Left and right edges
        for (double f = 0; f <= length; f += spacing) {
            points.add(boxPoint(origin, forward, right, f, -half));
            points.add(boxPoint(origin, forward, right, f, half));
        }
        // Near and far edges (skip the corners already added)
        for (double r = -half + spacing; r < half; r += spacing) {
            points.add(boxPoint(origin, forward, right, 0, r));
            points.add(boxPoint(origin, forward, right, length, r));
        }
        return points;
    }

    public static List<Vector> sampleSectorFill(Location origin, double range, double angleDegrees, double spacing) {
        List<Vector> points = new ArrayList<>();
        Vector forward = TargetFinder.horizontalForward(origin);
        double halfRad = Math.toRadians(angleDegrees / 2.0);

        points.add(origin.toVector()); // apex
        for (double d = spacing; d <= range; d += spacing) {
            // Keep the arc spacing roughly constant at every ring
            int steps = Math.max(1, (int) Math.ceil((2 * halfRad * d) / spacing));
            for (int i = 0; i <= steps; i++) {
                double angle = -halfRad + (2 * halfRad) * i / steps;
                points.add(sectorPoint(origin, forward, d, angle));
            }
        }
        return points;
    }

    public static List<Vector> sampleSectorOutline(Location origin, double range, double angleDegrees, double spacing) {
        List<Vector> points = new ArrayList<>();
        Vector forward = TargetFinder.horizontalForward(origin);
        double halfRad = Math.toRadians(angleDegrees / 2.0);

        // Two straight edges
        for (double d = 0; d <= range; d += spacing) {
            points.add(sectorPoint(origin, forward, d, -halfRad));
            points.add(sectorPoint(origin, forward, d, halfRad));
        }
        // Outer arc
        int steps = Math.max(1, (int) Math.ceil((2 * halfRad * range) / spacing));
        for (int i = 1; i < steps; i++) {
            double angle = -halfRad + (2 * halfRad) * i / steps;
            points.add(sectorPoint(origin, forward, range, angle));
        }
        return points;
    }

    // ---------------------------------------------------------------------
    // Internals
    // ---------------------------------------------------------------------

    private static Vector boxPoint(Location origin, Vector forward, Vector right, double f, double r) {
        return origin.toVector().add(forward.clone().multiply(f)).add(right.clone().multiply(r));
    }

    private static Vector sectorPoint(Location origin, Vector forward, double dist, double angleRad) {
        return origin.toVector().add(forward.clone().rotateAroundY(-angleRad).multiply(dist));
    }

    private static void spawnOnGround(World world, List<Vector> points, Location origin, Particle particle) {
        if (world == null) return;
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        for (Vector p : points) {
            Block ground = findGround(world, p.getX(), origin.getY(), p.getZ());
            if (ground == null) continue;

            BlockData data = ground.getBlockData();
            double surfaceY = ground.getBoundingBox().getMaxY() + 0.05;

            // Small jitter so it doesn't look like a perfect grid
            double x = p.getX() + (rng.nextDouble() - 0.5) * 0.3;
            double z = p.getZ() + (rng.nextDouble() - 0.5) * 0.3;

            // Particle.BLOCK was called BLOCK_CRACK before 1.20.5
            world.spawnParticle(particle, x, surfaceY, z,
                    2,          // count per point
                    0.15, 0.05, 0.15, // spread
                    0.05,       // speed
                    data);
        }
    }

    /** Finds the nearest solid block under (x, z), searching a few blocks around the origin's height. */
    private static Block findGround(World world, double x, double originY, double z) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int startY = (int) Math.floor(originY) + GROUND_SEARCH_UP;

        for (int i = 0; i <= GROUND_SEARCH_UP + GROUND_SEARCH_DOWN; i++) {
            Block b = world.getBlockAt(bx, startY - i, bz);
            if (!b.isPassable() && !b.isLiquid()) return b;
        }
        return null;
    }
}