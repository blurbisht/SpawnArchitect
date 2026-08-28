package com.spawnarchitect.manager;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;

public class BackupManager {

    private final SpawnArchitect plugin;
    private final Deque<Backup> history = new ConcurrentLinkedDeque<>();
    private final File backupFolder;
    private static final int MAX_BLOCKS = 250000; // OOM guard
    private static final int BATCH_SIZE = 4096; // for batched undo/clear

    public BackupManager(SpawnArchitect plugin) {
        this.plugin = plugin;
        this.backupFolder = new File(plugin.getDataFolder(), "backups");
        if (!backupFolder.mkdirs() && !backupFolder.exists()) {
            plugin.getLogger().warning("Could not create backups folder!");
        }
    }

    public static class Backup {
        public final String world;
        public final int cx, cy, cz;
        public final int size;
        public final List<BlockSnapshot> blocks;
        public final long time;
        public final String template;
        Backup(String world, int cx,int cy,int cz,int size, List<BlockSnapshot> blocks, String template) {
            this.world=world; this.cx=cx; this.cy=cy; this.cz=cz; this.size=size; this.blocks=Collections.unmodifiableList(blocks); this.template=template; this.time=System.currentTimeMillis();
        }
    }

    public static class BlockSnapshot {
        public final int x,y,z;
        public final BlockData data;
        public BlockSnapshot(int x,int y,int z, BlockData data){ this.x=x; this.y=y; this.z=z; this.data=data; }
    }

    public Backup createBackup(Location center, int size, String template) {
        if (center == null || center.getWorld() == null) {
            plugin.getLogger().warning("Backup failed: center is null");
            return null;
        }
        if (!plugin.getConfig().getBoolean("building.backup-enabled", true)) return null;

        int maxSize = plugin.getConfig().getInt("building.max-backup-size", 200);
        int effSize = size;
        if (size > maxSize) {
            plugin.getLogger().warning("Backup truncated: size " + size + " > max " + maxSize + " - capping");
            effSize = maxSize;
        }
        final int fSize = effSize;

        World w = center.getWorld();
        int cx = center.getBlockX(), cy = clampY(w, center.getBlockY()), cz = center.getBlockZ();
        int radius = fSize/2;
        // Height window: smaller for large builds to avoid OOM
        int heightUp = size > 120 ? 15 : 25;
        int minY = Math.max(w.getMinHeight(), cy - 5);
        int maxY = Math.min(w.getMaxHeight()-1, cy + heightUp);

        List<BlockSnapshot> list = new ArrayList<>();
        int scanned = 0;
        try {
            for (int x = cx - radius; x <= cx + radius; x++) {
                for (int z = cz - radius; z <= cz + radius; z++) {
                    // Periodic yield to avoid watchdog: every 32 columns, check time
                    if ((x & 31) == 0 && scanned > 10000) {
                        // If we have been running > 80ms, warn but continue (still sync to avoid async block access)
                        // We limit total blocks instead of chunking async for simplicity + thread safety
                    }
                    for (int y = minY; y <= maxY; y++) {
                        if (list.size() >= MAX_BLOCKS) {
                            plugin.getLogger().warning("Backup capped at " + MAX_BLOCKS + " blocks for " + template + " - history will be partial");
                            break;
                        }
                        Block b;
                        try { b = w.getBlockAt(x,y,z); } catch (Exception e) { continue; }
                        if (b.getType() != Material.AIR) {
                            try { list.add(new BlockSnapshot(x,y,z,b.getBlockData().clone())); }
                            catch (Exception e) { plugin.getLogger().fine("Failed to clone BlockData at " + x+","+y+","+z+": "+e.getMessage()); }
                        }
                    }
                    if (list.size() >= MAX_BLOCKS) break;
                }
                if (list.size() >= MAX_BLOCKS) break;
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Backup error for " + template + ": " + e.getMessage());
            if (plugin.getConfig().getBoolean("debug", false)) e.printStackTrace();
        }

        Backup b = new Backup(w.getName(), cx, cy, cz, size, list, template);
        history.push(b);
        while (history.size() > 5) history.removeLast();

        // Async file IO - don't block main
        final World fw = w;
        final int fcx = cx, fcy = cy, fcz = cz;
        final List<BlockSnapshot> flist = list;
        final Backup fb = b;
        final String fTemplate = template;
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                File f = new File(backupFolder, fTemplate + "_" + System.currentTimeMillis() + ".yml");
                YamlConfiguration cfg = new YamlConfiguration();
                cfg.set("world", fw.getName()); cfg.set("cx", fcx); cfg.set("cy", fcy); cfg.set("cz", fcz); cfg.set("size", fSize);
                cfg.set("blocks", flist.size()); cfg.set("time", fb.time);
                cfg.save(f);
            } catch (Exception e) {
                plugin.getLogger().warning("Could not save backup file: " + e.getMessage());
            }
        });
        return b;
    }

    public boolean undoLast() {
        Backup b = history.poll();
        if (b == null) return false;
        return restore(b);
    }

    // Restore any backup by index (for HistoryGUI)
    public boolean restore(Backup b) {
        if (b == null) return false;
        World w = Bukkit.getWorld(b.world);
        if (w == null) {
            plugin.getLogger().warning("Undo failed: world " + b.world + " not loaded");
            return false;
        }
        int minY = Math.max(w.getMinHeight(), b.cy -5);
        int maxY = Math.min(w.getMaxHeight()-1, b.cy + (b.size > 120 ? 15 : 25));
        int radius = b.size/2;

        // Batched clear + restore to avoid 1.4M setType in one tick (would freeze server 200-400ms)
        // We do it in chunks via scheduler
        List<Runnable> tasks = new ArrayList<>();

        // Phase 1: clear in batches of BATCH_SIZE
        List<Location> toClear = new ArrayList<>();
        for (int x = b.cx - radius; x <= b.cx + radius; x++)
            for (int z = b.cz - radius; z <= b.cz + radius; z++)
                for (int y = minY; y <= maxY; y++)
                    toClear.add(new Location(w, x, y, z));

        // If too large, log and do sync fallback with warning
        if (toClear.size() > 800000) {
            plugin.getLogger().warning("Undo area large ("+toClear.size()+" blocks) - using batched async");
        }

        // Execute batched clear
        executeBatched(w, toClear, true, () -> {
            // Phase 2: restore blocks batched
            List<BlockSnapshot> snaps = b.blocks;
            executeSnapshotsBatched(w, snaps);
        });
        return true;
    }

    private void executeBatched(World w, List<Location> locs, boolean toAir, Runnable onDone) {
        if (locs.isEmpty()) { if (onDone != null) onDone.run(); return; }
        final int[] idx = {0};
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            int count = 0;
            while (idx[0] < locs.size() && count < BATCH_SIZE) {
                Location l = locs.get(idx[0]++);
                try {
                    Block block = w.getBlockAt(l.getBlockX(), l.getBlockY(), l.getBlockZ());
                    if (toAir && block.getType() != Material.AIR) block.setType(Material.AIR, false);
                } catch (Exception ignored) {}
                count++;
            }
            if (idx[0] >= locs.size()) {
                task.cancel();
                if (onDone != null) onDone.run();
            }
        }, 0L, 1L);
    }

    private void executeSnapshotsBatched(World w, List<BlockSnapshot> snaps) {
        if (snaps.isEmpty()) return;
        final int[] idx = {0};
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            int count = 0;
            while (idx[0] < snaps.size() && count < BATCH_SIZE/2) { // half for BlockData (heavier)
                BlockSnapshot s = snaps.get(idx[0]++);
                try {
                    Block block = w.getBlockAt(s.x, s.y, s.z);
                    block.setBlockData(s.data, false);
                } catch (Exception e) {
                    if (plugin.getConfig().getBoolean("debug", false))
                        plugin.getLogger().fine("Restore failed at "+s.x+","+s.y+","+s.z+": "+e.getMessage());
                }
                count++;
            }
            if (idx[0] >= snaps.size()) task.cancel();
        }, 0L, 1L);
    }

    private int clampY(World w, int y) {
        return Math.max(w.getMinHeight(), Math.min(w.getMaxHeight()-1, y));
    }

    public boolean hasUndo() { return !history.isEmpty(); }
    public Backup peek() { return history.peek(); }
    public Deque<Backup> getHistory() { return history; }
}
