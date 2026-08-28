package com.spawnarchitect.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class EventInspectorListener implements Listener {

    private static final Map<String, AtomicLong> counts = new ConcurrentHashMap<>();
    private static volatile boolean enabled = false;

    public static void setEnabled(boolean e) {
        enabled = e;
        if (!e) counts.clear();
    }
    public static boolean isEnabled() { return enabled; }
    public static Map<String, AtomicLong> getCounts() { return counts; }

    private void inc(String event) {
        if (!enabled) return;
        counts.computeIfAbsent(event, k -> new AtomicLong()).incrementAndGet();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        // Only count block changes to avoid spam
        if (e.getFrom().getBlockX() == e.getTo().getBlockX() && e.getFrom().getBlockY() == e.getTo().getBlockY() && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) return;
        inc("PlayerMove");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) { inc("BlockPlace"); }
}
