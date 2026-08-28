package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SpawnCommand implements CommandExecutor {

    private final SpawnArchitect plugin;
    private final Map<UUID, Long> cooldown = new HashMap<>();

    public SpawnCommand(SpawnArchitect plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String prefix = plugin.getConfigManager().getPrefix();
        String cmdName = cmd.getName().toLowerCase();

        if (cmdName.equals("spawn")) {
            // Handle /spawn undo
            if (args.length > 0 && args[0].equalsIgnoreCase("undo")) {
                if(!sender.isOp() && !sender.hasPermission("spawnarchitect.admin")) { sender.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
                if (!plugin.getBackupManager().hasUndo()) { sender.sendMessage(prefix + plugin.getConfigManager().getMessage("undo-nothing")); return true; }
                boolean ok = plugin.getBackupManager().undoLast();
                sender.sendMessage(prefix + (ok ? plugin.getConfigManager().getMessage("undo-success") : plugin.getConfigManager().getMessage("undo-nothing")));
                return true;
            }
            if (!(sender instanceof Player)) { sender.sendMessage(plugin.getConfigManager().getMessage("player-only")); return true; }
            Player p = (Player) sender;
            if (!p.isOp() && !p.hasPermission("spawnarchitect.admin")) { p.sendMessage(ChatColor.RED + "OP only — SpawnArchitect is OP only per request."); return true; }

            // cooldown
            int cd = plugin.getConfig().getInt("spawn.cooldown", 3);
            long now = System.currentTimeMillis();
            if (cooldown.containsKey(p.getUniqueId()) && !p.hasPermission("spawnarchitect.bypass")) {
                long left = cooldown.get(p.getUniqueId()) + cd*1000L - now;
                if (left > 0) { p.sendMessage(prefix + plugin.getConfigManager().getMessage("cooldown", Map.of("time", String.valueOf(left/1000+1)))); return true; }
            }
            Location spawn = plugin.getSpawnManager().getSpawn(p.getWorld());
            if (spawn == null) spawn = plugin.getSpawnManager().getSpawn();
            if (spawn == null) { p.sendMessage(prefix + plugin.getConfigManager().getMessage("spawn-not-set")); return true; }
            p.teleport(spawn);
            cooldown.put(p.getUniqueId(), now);
            p.sendMessage(prefix + plugin.getConfigManager().getMessage("spawn-teleported"));
            try {
                String sound = plugin.getConfig().getString("spawn.sound","ENTITY_ENDERMAN_TELEPORT");
                p.playSound(p.getLocation(), Sound.valueOf(sound), 1, 1);
                p.spawnParticle(org.bukkit.Particle.PORTAL, p.getLocation(), 20, 0.5,1,0.5,0.1);
                p.spawnParticle(org.bukkit.Particle.TOTEM, p.getLocation().clone().add(0,1,0), 10, 0.3,0.5,0.3,0.2);
            } catch (Exception ignored) {}
            return true;
        }

        if (cmdName.equals("setspawn")) {
            if (!(sender instanceof Player)) { sender.sendMessage(plugin.getConfigManager().getMessage("player-only")); return true; }
            Player p = (Player) sender;
            if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")) { p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
            Location loc = p.getLocation();
            String mode = plugin.getConfig().getString("worlds.mode","ALL");
            if (mode.equalsIgnoreCase("PER_WORLD")) plugin.getSpawnManager().setSpawn(loc, p.getWorld().getName());
            else plugin.getSpawnManager().setSpawn(loc);
            Map<String,String> ph = new HashMap<>();
            ph.put("world", loc.getWorld().getName()); ph.put("x", String.valueOf(loc.getBlockX())); ph.put("y", String.valueOf(loc.getBlockY())); ph.put("z", String.valueOf(loc.getBlockZ()));
            p.sendMessage(prefix + plugin.getConfigManager().getMessage("spawn-set", ph));
            return true;
        }
        return false;
    }
}
