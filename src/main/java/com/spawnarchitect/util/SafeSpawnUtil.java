package com.spawnarchitect.util;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

public class SafeSpawnUtil {

    // Find safe location near given loc: highest solid + 2 air above, no lava, no suffocation
    public static Location getSafe(Location loc) {
        if (loc == null) return null;
        World w = loc.getWorld();
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();

        // Try original Y first, then scan up/down
        for (int dy = 0; dy < 10; dy++) {
            for (int offset : new int[]{dy, -dy}) {
                int ny = y + offset;
                if (ny < w.getMinHeight() || ny >= w.getMaxHeight() - 2) continue;
                Block feet = w.getBlockAt(x, ny, z);
                Block head = w.getBlockAt(x, ny + 1, z);
                Block ground = w.getBlockAt(x, ny - 1, z);
                if (isSafe(feet) && isSafe(head) && isSolid(ground)) {
                    Location safe = new Location(w, x + 0.5, ny, z + 0.5, loc.getYaw(), loc.getPitch());
                    // avoid void: ensure not below threshold
                    if (safe.getY() < w.getMinHeight() + 2) continue;
                    return safe;
                }
            }
        }
        // Fallback: highest block
        int highest = w.getHighestBlockYAt(x, z);
        Block feet = w.getBlockAt(x, highest + 1, z);
        Block head = w.getBlockAt(x, highest + 2, z);
        if (isSafe(feet) && isSafe(head)) return new Location(w, x + 0.5, highest + 1, z + 0.5, loc.getYaw(), loc.getPitch());
        // Last resort: original
        return loc;
    }

    private static boolean isSafe(Block b) {
        Material m = b.getType();
        return m.isAir() || m == Material.WATER || m == Material.CAVE_AIR || m == Material.VOID_AIR;
    }

    private static boolean isSolid(Block b) {
        Material m = b.getType();
        if (m.isAir()) return false;
        if (m == Material.LAVA || m == Material.MAGMA_BLOCK || m == Material.CACTUS || m == Material.FIRE) return false;
        return m.isSolid() && m.isOccluding();
    }

    // Anti-void: if Y below min, return safe spawn
    public static boolean isVoid(Location loc, int threshold) {
        return loc.getY() < threshold;
    }
}
