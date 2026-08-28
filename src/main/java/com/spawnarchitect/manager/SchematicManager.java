package com.spawnarchitect.manager;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;
import java.util.regex.Pattern;

public class SchematicManager {

    private final SpawnArchitect plugin;
    private final File folder;
    private static final Pattern SAFE_NAME = Pattern.compile("^[a-zA-Z0-9_\\-]{1,32}$");
    private static final int MAX_BLOCKS = 500000;

    public SchematicManager(SpawnArchitect plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "schematics");
        if (!folder.mkdirs() && !folder.exists()) {
            plugin.getLogger().warning("Could not create schematics folder");
        }
    }

    public static class Schematic {
        String name;
        int sizeX, sizeY, sizeZ;
        List<BlockEntry> blocks = new ArrayList<>();
        static class BlockEntry { int x,y,z; String data; BlockEntry(int x,int y,int z,String data){this.x=x;this.y=y;this.z=z;this.data=data;} }
    }

    private void validateName(String name) {
        if (name == null || !SAFE_NAME.matcher(name).matches())
            throw new IllegalArgumentException("Invalid name: use 1-32 alphanumeric, _ or - (no path traversal)");
    }

    public void save(String name, Location pos1, Location pos2) throws Exception {
        validateName(name);
        if (pos1 == null || pos2 == null) throw new IllegalArgumentException("Positions not set - use /spawnwand first");
        if (pos1.getWorld() == null || pos2.getWorld() == null) throw new IllegalArgumentException("World is null");
        if (!pos1.getWorld().equals(pos2.getWorld())) throw new IllegalArgumentException("Pos1 and Pos2 must be in same world");
        World w = pos1.getWorld();
        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.max(w.getMinHeight(), Math.min(pos1.getBlockY(), pos2.getBlockY()));
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int maxY = Math.min(w.getMaxHeight()-1, Math.max(pos1.getBlockY(), pos2.getBlockY()));
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        long vol = (long)(maxX-minX+1)*(maxY-minY+1)*(maxZ-minZ+1);
        if (vol > MAX_BLOCKS) throw new IllegalArgumentException("Selection too large: " + vol + " > " + MAX_BLOCKS + " blocks");

        Schematic s = new Schematic();
        s.name = name; s.sizeX=maxX-minX+1; s.sizeY=maxY-minY+1; s.sizeZ=maxZ-minZ+1;
        for (int x=minX; x<=maxX; x++) for (int y=minY; y<=maxY; y++) for (int z=minZ; z<=maxZ; z++) {
            Block b;
            try { b = w.getBlockAt(x,y,z); } catch (Exception e) { continue; }
            if (b.getType() == Material.AIR) continue;
            try { s.blocks.add(new Schematic.BlockEntry(x-minX, y-minY, z-minZ, b.getBlockData().getAsString())); }
            catch (Exception e) { plugin.getLogger().fine("Skip block at "+x+","+y+","+z+": "+e.getMessage()); }
        }
        File f = new File(folder, name + ".yml");
        // Prevent path traversal
        if (!f.getCanonicalPath().startsWith(folder.getCanonicalPath())) throw new SecurityException("Path traversal blocked");
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("name", name); cfg.set("sizeX", s.sizeX); cfg.set("sizeY", s.sizeY); cfg.set("sizeZ", s.sizeZ);
        List<Map<String,Object>> list = new ArrayList<>();
        for (Schematic.BlockEntry e : s.blocks) {
            Map<String,Object> m = new HashMap<>();
            m.put("x", e.x); m.put("y", e.y); m.put("z", e.z); m.put("data", e.data);
            list.add(m);
        }
        cfg.set("blocks", list);
        cfg.set("world", w.getName());
        cfg.set("savedAt", System.currentTimeMillis());
        cfg.save(f);
        plugin.getLogger().info("Saved schematic "+name+" ("+s.blocks.size()+" blocks, "+s.sizeX+"x"+s.sizeY+"x"+s.sizeZ+")");
    }

    public void paste(String name, Location origin, int rotation, boolean mirrorX, boolean mirrorZ) throws Exception {
        validateName(name);
        if (origin == null || origin.getWorld() == null) throw new IllegalArgumentException("Origin is null");
        File f = new File(folder, name + ".yml");
        if (!f.getCanonicalPath().startsWith(folder.getCanonicalPath())) throw new SecurityException("Path traversal blocked");
        if (!f.exists()) {
            // Try .schem
            File s = new File(folder, name + ".schem");
            File s2 = new File(folder, name + ".schematic");
            if (s.exists() || s2.exists()) throw new IllegalArgumentException("Found .schem but WorldEdit/FAWE required to paste it. Use FAWE //schem load");
            throw new IllegalArgumentException("Schematic " + name + " not found in /schematics/");
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(f);
        List<Map<?,?>> list = (List<Map<?,?>>) cfg.getList("blocks");
        if (list == null || list.isEmpty()) throw new IllegalArgumentException("Schematic is empty");
        if (list.size() > MAX_BLOCKS) throw new IllegalArgumentException("Schematic too large: "+list.size());
        World w = origin.getWorld();
        int ox = origin.getBlockX(), oy = origin.getBlockY(), oz = origin.getBlockZ();
        // Validate bounds
        for (Map<?,?> m : list) {
            int x = toInt(m.get("x")), y = toInt(m.get("y")), z = toInt(m.get("z"));
            int[] t = com.spawnarchitect.util.RotationUtil.transform(x, z, rotation, mirrorX, mirrorZ);
            int nx = t[0], nz = t[1];
            int ny = oy + y;
            if (ny < w.getMinHeight() || ny >= w.getMaxHeight()) throw new IllegalArgumentException("Paste out of world bounds at Y "+ny);
            if (Math.abs(nx) > 30000000 || Math.abs(nz) > 30000000) throw new IllegalArgumentException("Paste out of world bounds");
        }
        // Batched paste to avoid freeze
        final int[] idx = {0};
        List<Map<?,?>> copy = new ArrayList<>(list);
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            int count=0;
            while (idx[0] < copy.size() && count < 2048) {
                Map<?,?> m = copy.get(idx[0]++);
                try {
                    int x = toInt(m.get("x")), y = toInt(m.get("y")), z = toInt(m.get("z"));
                    String dataStr = (String) m.get("data");
                    int[] t = com.spawnarchitect.util.RotationUtil.transform(x, z, rotation, mirrorX, mirrorZ);
                    int nx = t[0], nz = t[1];
                    BlockData data = Bukkit.createBlockData(dataStr);
                    Block b = w.getBlockAt(ox + nx, oy + y, oz + nz);
                    b.setBlockData(data, false);
                } catch (Exception e) {
                    if (plugin.getConfig().getBoolean("debug", false))
                        plugin.getLogger().fine("Paste failed at index "+(idx[0]-1)+": "+e.getMessage());
                }
                count++;
            }
            if (idx[0] >= copy.size()) task.cancel();
        }, 0L, 1L);
    }

    private int toInt(Object o) {
        if (o instanceof Number) return ((Number)o).intValue();
        return Integer.parseInt(String.valueOf(o));
    }

    public List<String> list() {
        try {
            String[] files = folder.list((dir, name) -> name.endsWith(".yml") || name.endsWith(".schem") || name.endsWith(".schematic"));
            if (files == null) return Collections.emptyList();
            List<String> out = new ArrayList<>();
            for (String f : files) out.add(f.replace(".yml","").replace(".schem","").replace(".schematic",""));
            Collections.sort(out);
            return out;
        } catch (Exception e) { return Collections.emptyList(); }
    }

    public Map<String, String> bulkImport() {
        Map<String, String> result = new LinkedHashMap<>();
        try {
            File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml") || name.endsWith(".schem") || name.endsWith(".schematic"));
            if (files == null) return result;
            for (File f : files) {
                String base = f.getName().replace(".yml","").replace(".schem","").replace(".schematic","");
                try {
                    if (f.getName().endsWith(".yml")) {
                        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(f);
                        List<?> list = cfg.getList("blocks");
                        int count = list != null ? list.size() : 0;
                        result.put(base, "OK YAML ("+count+" blocks, "+cfg.getInt("sizeX",0)+"x"+cfg.getInt("sizeY",0)+"x"+cfg.getInt("sizeZ",0)+")");
                    } else {
                        boolean we = Bukkit.getPluginManager().getPlugin("WorldEdit") != null || Bukkit.getPluginManager().getPlugin("FastAsyncWorldEdit") != null;
                        if (we) result.put(base, "OK SCHEM (WorldEdit ready - use /spawnsave paste "+base+")");
                        else result.put(base, "NEEDS WorldEdit/FAWE to paste");
                    }
                } catch (Exception e) { result.put(base, "ERROR: "+e.getMessage()); }
            }
        } catch (Exception e) { plugin.getLogger().warning("bulkImport failed: "+e.getMessage()); }
        return result;
    }

    public File getFolder() { return folder; }
}
