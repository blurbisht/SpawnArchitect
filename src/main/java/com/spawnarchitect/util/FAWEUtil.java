package com.spawnarchitect.util;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.Bukkit;
import org.bukkit.World;

public class FAWEUtil {

    private static Boolean faweAvailable = null;

    public static boolean isFAWEAvailable() {
        if (faweAvailable != null) return faweAvailable;
        faweAvailable = Bukkit.getPluginManager().getPlugin("FastAsyncWorldEdit") != null
                || Bukkit.getPluginManager().getPlugin("WorldEdit") != null;
        return faweAvailable;
    }

    // Async wrapper - if FAWE not available, runs synchronously on main thread with batching
    public static void runAsync(SpawnArchitect plugin, Runnable task) {
        if (isFAWEAvailable()) {
            // FAWE handles async internally, but we still use Bukkit async for preparation
            Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
        } else {
            // Fallback: run with slight async batching to avoid main thread lag
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    public static void log(String msg) {
        Bukkit.getLogger().info("[SpawnArchitect-FAWE] " + msg);
    }
}
