package com.spawnarchitect.manager;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class SnapshotManager {

    private final SpawnArchitect plugin;
    private final File file;
    private final Map<String, Location> snapshots = new HashMap<>();

    public SnapshotManager(SpawnArchitect plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "snapshots.yml");
        load();
    }

    private void load() {
        if (!file.exists()) return;
        try {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            for (String key : cfg.getKeys(false)) {
                String world = cfg.getString(key + ".world");
                World w = Bukkit.getWorld(world);
                if (w == null) continue;
                double x = cfg.getDouble(key + ".x"), y = cfg.getDouble(key + ".y"), z = cfg.getDouble(key + ".z");
                float yaw = (float) cfg.getDouble(key + ".yaw"), pitch = (float) cfg.getDouble(key + ".pitch");
                snapshots.put(key, new Location(w, x, y, z, yaw, pitch));
            }
        } catch (Exception e) { plugin.getLogger().warning("Failed to load snapshots: " + e.getMessage()); }
    }

    private void save() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                YamlConfiguration cfg = new YamlConfiguration();
                for (Map.Entry<String, Location> e : snapshots.entrySet()) {
                    Location l = e.getValue();
                    cfg.set(e.getKey() + ".world", l.getWorld().getName());
                    cfg.set(e.getKey() + ".x", l.getX()); cfg.set(e.getKey() + ".y", l.getY()); cfg.set(e.getKey() + ".z", l.getZ());
                    cfg.set(e.getKey() + ".yaw", l.getYaw()); cfg.set(e.getKey() + ".pitch", l.getPitch());
                }
                cfg.save(file);
            } catch (Exception ex) { plugin.getLogger().warning("Failed to save snapshots: " + ex.getMessage()); }
        });
    }

    public void saveSnapshot(String name, Location loc) {
        if (name == null || loc == null || loc.getWorld() == null) throw new IllegalArgumentException("Invalid snapshot");
        snapshots.put(name.toLowerCase(), loc.clone());
        save();
    }

    public Location getSnapshot(String name) {
        if (name == null) return null;
        return snapshots.get(name.toLowerCase());
    }

    public boolean hasSnapshot(String name) { return snapshots.containsKey(name.toLowerCase()); }

    public Map<String, Location> getAll() { return new HashMap<>(snapshots); }

    public boolean deleteSnapshot(String name) {
        boolean r = snapshots.remove(name.toLowerCase()) != null;
        if (r) save();
        return r;
    }
}
