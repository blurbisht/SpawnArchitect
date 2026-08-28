package com.spawnarchitect.util;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.Bukkit;
import org.bukkit.Material;

public class VersionGuard {

    public static void check(SpawnArchitect plugin) {
        String version = Bukkit.getBukkitVersion(); // e.g., 1.20.4-R0.1-SNAPSHOT
        String nms = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
        plugin.getLogger().info("VersionGuard: Bukkit " + version + " NMS " + nms + " Java " + System.getProperty("java.version"));

        // Check risky materials for 1.16.5 compat (we use 1.16 API but some mats are newer)
        String[] risky = {"CHERRY_LOG", "CHERRY_LEAVES", "COPPER_BLOCK", "AMETHYST_BLOCK", "MOSS_BLOCK", "BLACKSTONE", "MUSHROOM_STEM"};
        for (String mat : risky) {
            try { Material.valueOf(mat); }
            catch (Exception e) {
                plugin.getLogger().warning("VersionGuard: Material " + mat + " not in this server version (" + version + ") - will fallback via BlockUtil.mat()");
            }
        }

        // Check Paper vs Spigot
        boolean isPaper = false;
        try { Class.forName("io.papermc.paper.threadedregions.RegionizedServer"); isPaper = true; } catch (Exception ignored) {}
        try { Class.forName("com.destroystokyo.paper.PaperConfig"); isPaper = true; } catch (Exception ignored) {}
        if (isPaper) plugin.getLogger().info("VersionGuard: Paper detected - FAWE async & Adventure supported");
        else plugin.getLogger().info("VersionGuard: Spigot detected - some features will fallback");

        // Java check
        String java = System.getProperty("java.version");
        if (java != null && java.startsWith("1.8")) {
            plugin.getLogger().warning("VersionGuard: Java 8 detected - plugin needs Java 17+ for Paper 1.20.4, may fail");
        }
    }
}
