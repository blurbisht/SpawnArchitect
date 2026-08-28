package com.spawnarchitect.manager;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class SpawnManager {

    private final SpawnArchitect plugin;
    private final File file;
    private YamlConfiguration cfg;
    private final Map<String, Location> spawns = new HashMap<>();
    private Location globalSpawn;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public SpawnManager(SpawnArchitect plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "spawns.yml");
        load();
    }

    private void load() {
        lock.writeLock().lock();
        try {
            if (!file.exists()) {
                try {
                    if (file.getParentFile() != null) file.getParentFile().mkdirs();
                    file.createNewFile();
                } catch (IOException e) {
                    plugin.getLogger().warning("Could not create spawns.yml: " + e.getMessage());
                    cfg = new YamlConfiguration();
                    return;
                }
            }
            cfg = YamlConfiguration.loadConfiguration(file);
            globalSpawn = null;
            spawns.clear();
            try {
                if (cfg.contains("global.world")) globalSpawn = locFrom("global");
                if (cfg.contains("worlds") && cfg.getConfigurationSection("worlds") != null) {
                    for (String w : cfg.getConfigurationSection("worlds").getKeys(false)) {
                        try {
                            Location l = locFrom("worlds." + w);
                            if (l != null) spawns.put(w, l);
                        } catch (Exception e) { plugin.getLogger().fine("Failed to load spawn for world "+w+": "+e.getMessage()); }
                    }
                }
            } catch (Exception e) { plugin.getLogger().warning("Failed to load spawns.yml: "+e.getMessage()); }
        } finally { lock.writeLock().unlock(); }
    }

    public void reload() { load(); }

    public void save() {
        // Async to avoid blocking main on disk IO
        YamlConfiguration toSave;
        lock.readLock().lock();
        try { toSave = cfg; } finally { lock.readLock().unlock(); }
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try { synchronized (toSave) { toSave.save(file); } } catch (IOException e) { plugin.getLogger().warning("Could not save spawns.yml: " + e.getMessage()); }
        });
    }

    // Synchronous save for onDisable
    public void saveSync() {
        try { cfg.save(file); } catch (IOException e) { plugin.getLogger().warning("Could not save spawns.yml: " + e.getMessage()); }
    }

    private Location locFrom(String path) {
        try {
            String world = cfg.getString(path + ".world");
            if (world == null) return null;
            World w = Bukkit.getWorld(world);
            if (w == null) {
                // World not loaded yet, create location with dummy world (first loaded)
                if (Bukkit.getWorlds().isEmpty()) return null;
                w = Bukkit.getWorlds().get(0);
                // Try to keep original world name for later
            }
            double x = cfg.getDouble(path + ".x");
            double y = cfg.getDouble(path + ".y");
            double z = cfg.getDouble(path + ".z");
            float yaw = (float) cfg.getDouble(path + ".yaw");
            float pitch = (float) cfg.getDouble(path + ".pitch");
            // Validate
            if (Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)) return null;
            return new Location(w, x, y, z, yaw, pitch);
        } catch (Exception e) { return null; }
    }

    private void locTo(String path, Location loc) {
        if (loc == null || loc.getWorld() == null) throw new IllegalArgumentException("Location or world is null");
        lock.writeLock().lock();
        try {
            cfg.set(path + ".world", loc.getWorld().getName());
            cfg.set(path + ".x", loc.getX());
            cfg.set(path + ".y", loc.getY());
            cfg.set(path + ".z", loc.getZ());
            cfg.set(path + ".yaw", loc.getYaw());
            cfg.set(path + ".pitch", loc.getPitch());
        } finally { lock.writeLock().unlock(); }
    }

    public void setSpawn(Location loc) { setSpawn(loc, null); }

    public void setSpawn(Location loc, String worldName) {
        if (loc == null || loc.getWorld() == null) throw new IllegalArgumentException("Invalid location");
        lock.writeLock().lock();
        try {
            String mode;
            try { mode = plugin.getConfig().getString("worlds.mode","ALL"); } catch (Exception e) { mode = "ALL"; }
            if (worldName == null || "SINGLE".equalsIgnoreCase(mode) || "ALL".equalsIgnoreCase(mode)) {
                globalSpawn = loc;
                locTo("global", loc);
            } else {
                String w = worldName != null ? worldName : loc.getWorld().getName();
                spawns.put(w, loc);
                locTo("worlds." + w, loc);
            }
        } finally { lock.writeLock().unlock(); }
        save();
    }

    public Location getSpawn(World world) {
        if (world == null) return getSpawn();
        lock.readLock().lock();
        try {
            String mode;
            try { mode = plugin.getConfig().getString("worlds.mode","ALL"); } catch (Exception e) { mode = "ALL"; }
            if ("PER_WORLD".equalsIgnoreCase(mode) || "MULTIVERSE".equalsIgnoreCase(mode)) {
                Location l = spawns.get(world.getName());
                if (l != null) return safe(l);
            }
            if (globalSpawn != null) return safe(globalSpawn);
            if (cfg.contains("lobby.world")) {
                try { Location l = locFrom("lobby"); if (l != null && l.getWorld() != null && l.getWorld().equals(world)) return safe(l); } catch (Exception ignored) {}
            }
            if (cfg.contains("hub.world")) {
                try { Location h = locFrom("hub"); if (h != null && h.getWorld() != null && h.getWorld().equals(world)) return safe(h); } catch (Exception ignored) {}
            }
            return safe(world.getSpawnLocation());
        } finally { lock.readLock().unlock(); }
    }

    public Location getSpawn() {
        lock.readLock().lock();
        try {
            if (globalSpawn != null) return safe(globalSpawn);
            if (cfg.contains("lobby.world")) { try { Location l = locFrom("lobby"); if (l != null) return safe(l); } catch (Exception ignored) {} }
            if (cfg.contains("hub.world")) { try { Location h = locFrom("hub"); if (h != null) return safe(h); } catch (Exception ignored) {} }
            if (Bukkit.getWorlds().isEmpty()) return null;
            return safe(Bukkit.getWorlds().get(0).getSpawnLocation());
        } finally { lock.readLock().unlock(); }
    }

    private Location safe(Location loc) {
        if (loc == null) return null;
        try {
            boolean safeSpawn = plugin.getConfig().getBoolean("spawn.safe-spawn", true);
            if (!safeSpawn) return loc;
            return com.spawnarchitect.util.SafeSpawnUtil.getSafe(loc);
        } catch (Exception e) { return loc; }
    }

    public Location getLobby() {
        lock.readLock().lock();
        try { return cfg.contains("lobby.world") ? safe(locFrom("lobby")) : getSpawn(); } finally { lock.readLock().unlock(); }
    }
    public Location getHub() {
        lock.readLock().lock();
        try { return cfg.contains("hub.world") ? safe(locFrom("hub")) : getSpawn(); } finally { lock.readLock().unlock(); }
    }
    public void setLobby(Location loc) { if (loc==null||loc.getWorld()==null) return; locTo("lobby", loc); save(); }
    public void setHub(Location loc) { if (loc==null||loc.getWorld()==null) return; locTo("hub", loc); save(); }

    public boolean hasSpawn() {
        lock.readLock().lock();
        try { return globalSpawn != null || !spawns.isEmpty() || cfg.contains("lobby.world") || cfg.contains("hub.world"); }
        finally { lock.readLock().unlock(); }
    }
}
