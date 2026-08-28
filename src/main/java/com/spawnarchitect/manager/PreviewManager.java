package com.spawnarchitect.manager;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.template.SpawnTemplate;
import com.spawnarchitect.util.BlockUtil;
import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class PreviewManager {

    private final SpawnArchitect plugin;
    private final Map<UUID, PreviewSession> previews = new HashMap<>();

    public PreviewManager(SpawnArchitect plugin) { this.plugin = plugin; }

    public static class PreviewSession {
        public Location center; public String template; public int rotation; public Set<Location> ghostBlocks = new HashSet<>(); public BukkitTask task;
    }

    public void showPreview(Player p, SpawnTemplate template, Location center, int rotation) {
        clearPreview(p);
        PreviewSession s = new PreviewSession();
        s.center = center; s.template = template.getId(); s.rotation = rotation;

        World w = center.getWorld();
        int cx = center.getBlockX(), cy = center.getBlockY(), cz = center.getBlockZ();
        int size = plugin.getConfigManager().getTemplateSize(template.getId());
        int r = size/2;

        // Simple preview: show platform outline + corner towers as GLASS (ghost)
        // Send fake blocks only to this player via sendBlockChange
        List<Location> ghosts = new ArrayList<>();

        // Platform edge
        for (int x = cx-r; x <= cx+r; x++) {
            ghosts.add(new Location(w, x, cy, cz-r));
            ghosts.add(new Location(w, x, cy, cz+r));
        }
        for (int z = cz-r; z <= cz+r; z++) {
            ghosts.add(new Location(w, cx-r, cy, z));
            ghosts.add(new Location(w, cx+r, cy, z));
        }
        // Center beacon
        ghosts.add(new Location(w, cx, cy+1, cz));
        ghosts.add(new Location(w, cx, cy, cz));

        Material glass = Material.GLASS;
        BlockData glassData = glass.createBlockData();
        Material beacon = Material.BEACON;
        BlockData beaconData = beacon.createBlockData();

        for (Location loc : ghosts) {
            BlockData data = (loc.getBlockX()==cx && loc.getBlockZ()==cz) ? beaconData : glassData;
            p.sendBlockChange(loc, data);
            s.ghostBlocks.add(loc);
        }

        s.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Location loc : s.ghostBlocks) {
                BlockData d = (loc.getBlockX()==cx && loc.getBlockZ()==cz) ? beaconData : glassData;
                p.sendBlockChange(loc, d);
            }
            // particle outline
            p.spawnParticle(Particle.END_ROD, center.clone().add(0,1,0), 5, r/2.0, 2, r/2.0, 0);
        }, 20L, 20L);

        previews.put(p.getUniqueId(), s);
        p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GREEN + "Preview " + template.getDisplayName() + ChatColor.GRAY + " at your location (only you can see). " + ChatColor.YELLOW + "Use /spawnpreview confirm or /spawnbuild " + template.getId().toLowerCase() + " to build, /spawnpreview cancel to hide.");
        com.spawnarchitect.util.FunEffects.previewFun(p, center);
    }

    public void clearPreview(Player p) {
        PreviewSession s = previews.remove(p.getUniqueId());
        if (s == null) return;
        if (s.task != null) s.task.cancel();
        for (Location loc : s.ghostBlocks) {
            // Send real block back
            p.sendBlockChange(loc, loc.getBlock().getBlockData());
        }
        p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GRAY + "Preview cleared.");
    }

    public boolean hasPreview(Player p) { return previews.containsKey(p.getUniqueId()); }
    public PreviewSession getPreview(Player p) { return previews.get(p.getUniqueId()); }
    public void clearAll() { for (UUID id : new ArrayList<>(previews.keySet())) { Player p = Bukkit.getPlayer(id); if (p!=null) clearPreview(p);} }
}
