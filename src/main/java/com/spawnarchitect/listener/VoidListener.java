package com.spawnarchitect.listener;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VoidListener implements Listener {

    private final SpawnArchitect plugin;
    private final Map<UUID, Long> cooldown = new ConcurrentHashMap<>();

    public VoidListener(SpawnArchitect plugin){ this.plugin=plugin; }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e){
        if (!plugin.getConfig().getBoolean("spawn.teleport-on-void", true)) return;
        Player p = e.getPlayer();
        // Only check if Y decreased significantly (falling)
        if (e.getFrom().getY() <= e.getTo().getY()) return; // not falling
        int threshold = plugin.getConfig().getInt("spawn.void-threshold", -5);
        if (p.getLocation().getY() >= threshold) return;

        long now = System.currentTimeMillis();
        Long last = cooldown.get(p.getUniqueId());
        if (last != null && now - last < 2000) return; // 2 sec cooldown
        cooldown.put(p.getUniqueId(), now);

        try {
            p.teleport(plugin.getSpawnManager().getSpawn(p.getWorld()));
            p.sendMessage(plugin.getConfigManager().getPrefix() + plugin.getConfigManager().getMessage("void-teleported"));
            p.setFallDistance(0);
        } catch (Exception ex) {
            plugin.getLogger().warning("Void tp failed for "+p.getName()+": "+ex.getMessage());
        }
    }
}
