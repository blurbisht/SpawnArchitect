package com.spawnarchitect.util;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.template.SpawnTemplate;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class AnimatedBuilder {

    private final SpawnArchitect plugin;
    private final SpawnTemplate template;
    private final Location center;
    private final SpawnTemplate.BuildContext ctx;
    private final Player player;

    public AnimatedBuilder(SpawnArchitect plugin, SpawnTemplate template, Location center, SpawnTemplate.BuildContext ctx, Player player) {
        this.plugin = plugin; this.template = template; this.center = center; this.ctx = ctx; this.player = player;
    }

    public void start() {
        int delay = plugin.getConfig().getInt("building.animated-speed", 2);
        int bpt = plugin.getConfigManager().getEffectiveBlocksPerTick();
        List<BlockUtil.QueuedBlock> queue = new ArrayList<>();
        BlockUtil.startCapture((List) queue, center);

        long capStart = System.currentTimeMillis();
        try {
            template.build(center, ctx);
        } catch (Exception e) {
            plugin.getLogger().warning("Animated capture failed for " + template.getId() + ": " + e.getMessage());
            if (plugin.getConfig().getBoolean("debug", false)) e.printStackTrace();
            BlockUtil.stopCapture();
            player.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.RED + "Animated capture failed, falling back to instant.");
            BlockUtil.clearCapture();
            template.build(center, ctx);
            Location spawnLoc = new Location(center.getWorld(), center.getX()+0.5, center.getY()+2, center.getZ()+0.5);
            plugin.getSpawnManager().setSpawn(spawnLoc);
            return;
        } finally {
            BlockUtil.stopCapture();
        }
        long capTime = System.currentTimeMillis() - capStart;

        if (queue.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Nothing to build (empty).");
            return;
        }

        queue.sort(Comparator.comparingInt((BlockUtil.QueuedBlock q) -> q.y).thenComparingInt(q -> Math.abs(q.x - center.getBlockX()) + Math.abs(q.z - center.getBlockZ())));

        Map<Integer, List<BlockUtil.QueuedBlock>> byY = new LinkedHashMap<>();
        for (BlockUtil.QueuedBlock q : queue) byY.computeIfAbsent(q.y, k -> new ArrayList<>()).add(q);
        List<Integer> layers = new ArrayList<>(byY.keySet());
        Collections.sort(layers);

        player.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.YELLOW + "Animated: " + queue.size() + " blocks in " + layers.size() + " layers (captured in " + capTime + "ms)...");
        player.sendMessage(ChatColor.GRAY + "Speed: " + bpt + " blocks/tick, delay " + delay + " ticks/layer | 2GB safe | " + ChatColor.LIGHT_PURPLE + "FUN MODE ON");

        final int[] layerIdx = {0};
        final int[] placed = {0};

        new BukkitRunnable() {
            @Override public void run() {
                if (layerIdx[0] >= layers.size()) {
                    Location spawnLoc = new Location(center.getWorld(), center.getX()+0.5, center.getY()+2, center.getZ()+0.5, player.getLocation().getYaw(), player.getLocation().getPitch());
                    try { plugin.getSpawnManager().setSpawn(spawnLoc); } catch (Exception ignored) {}
                    player.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GREEN + "✓ Animated " + template.getDisplayName() + ChatColor.GREEN + " done! (" + placed[0] + " blocks, " + layers.size() + " layers)");
                    player.sendMessage(ChatColor.GRAY + "Use /spawn to teleport. /spawn undo to revert.");
                    FunEffects.finishEffect(player, center, template.getDisplayName());
                    cancel();
                    return;
                }
                int y = layers.get(layerIdx[0]++);
                List<BlockUtil.QueuedBlock> layer = byY.get(y);
                // Fun per layer
                FunEffects.layerEffect(player, center, y, layers.size());
                if (layer.size() <= bpt) {
                    for (BlockUtil.QueuedBlock q : layer) {
                        try {
                            World w = center.getWorld();
                            if (w != null) w.getBlockAt(q.x, q.y, q.z).setBlockData(q.data, false);
                            placed[0]++;
                        } catch (Exception ignored) {}
                    }
                    if (layerIdx[0] % 3 == 0) {
                        player.sendActionBar(ChatColor.YELLOW + "Building layer " + layerIdx[0] + "/" + layers.size() + " (Y=" + y + ") " + placed[0] + "/" + queue.size());
                    }
                } else {
                    final int[] subIdx = {0};
                    new BukkitRunnable() {
                        @Override public void run() {
                            int c=0;
                            while (subIdx[0] < layer.size() && c < bpt) {
                                BlockUtil.QueuedBlock q = layer.get(subIdx[0]++);
                                try { center.getWorld().getBlockAt(q.x, q.y, q.z).setBlockData(q.data, false); placed[0]++; } catch (Exception ignored) {}
                                c++;
                            }
                            if (subIdx[0] >= layer.size()) cancel();
                        }
                    }.runTaskTimer(plugin, 0L, 1L);
                }
            }
        }.runTaskTimer(plugin, 0L, Math.max(1, delay));
    }
}
