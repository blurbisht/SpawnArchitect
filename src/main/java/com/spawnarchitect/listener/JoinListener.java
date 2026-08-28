package com.spawnarchitect.listener;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class JoinListener implements Listener {

    private final SpawnArchitect plugin;
    public JoinListener(SpawnArchitect plugin){ this.plugin=plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent e){
        if (!plugin.getConfig().getBoolean("spawn.teleport-on-join", true)) return;
        Player p = e.getPlayer();
        if (plugin.getSpawnManager().hasSpawn()) {
            // delay 1 tick for world load
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline()) p.teleport(plugin.getSpawnManager().getSpawn(p.getWorld()));
            }, 5L);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e){
        if (!plugin.getConfig().getBoolean("spawn.teleport-on-respawn", true)) return;
        if (plugin.getSpawnManager().hasSpawn()) e.setRespawnLocation(plugin.getSpawnManager().getSpawn(e.getPlayer().getWorld()));
    }
}
