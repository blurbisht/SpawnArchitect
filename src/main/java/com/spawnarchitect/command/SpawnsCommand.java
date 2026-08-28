package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.template.SpawnTemplate;
import com.spawnarchitect.template.TemplateRegistry;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class SpawnsCommand implements CommandExecutor, TabCompleter {

    private final SpawnArchitect plugin;

    public SpawnsCommand(SpawnArchitect plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String prefix = plugin.getConfigManager().getPrefix();

        // /spawns GUI
        if (cmd.getName().equalsIgnoreCase("spawns") && (args.length == 0 || args[0].equalsIgnoreCase("gui"))) {
            if (!(sender instanceof Player)) { sender.sendMessage(plugin.getConfigManager().getMessage("player-only")); return true; }
            Player p = (Player) sender;
            if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")) { p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
            new com.spawnarchitect.gui.SpawnGUI(plugin).openMain(p);
            return true;
        }

        // /spawnbuild <template> [animated] [terrain]
        // Also /spawns build <template> ... or /spawnarchitect build ...
        String templateArg = null;
        boolean animated = false;
        String terrain = null;

        // Default animated from config (now ANIMATED for 2GB)
        boolean defaultAnimated = plugin.getConfig().getString("building.default-mode", "ANIMATED").equalsIgnoreCase("ANIMATED");
        animated = defaultAnimated;
        // Parse args for spawnbuild
        if (cmd.getName().equalsIgnoreCase("spawnbuild") || (args.length>0 && args[0].equalsIgnoreCase("build"))) {
            int offset = args[0].equalsIgnoreCase("build") ? 1 : 0;
            if (args.length <= offset) {
                sender.sendMessage(prefix + ChatColor.RED + "Usage: /spawnbuild <template> [animated|instant] [clear|preserve|platform] [rotate:90]");
                sender.sendMessage(prefix + ChatColor.GRAY + "Templates: " + String.join(", ", TemplateRegistry.getIds()));
                return true;
            }
            templateArg = args[offset];
            for (int i=offset+1; i<args.length; i++) {
                if (args[i].equalsIgnoreCase("animated") || args[i].equalsIgnoreCase("anim")) animated = true;
                if (args[i].equalsIgnoreCase("instant")) animated = false;
                if (args[i].equalsIgnoreCase("clear") || args[i].equalsIgnoreCase("preserve") || args[i].equalsIgnoreCase("platform")) terrain = args[i].toUpperCase();
            }
        } else if (args.length>0) {
            // /spawns <template>
            templateArg = args[0];
            for (int i=1;i<args.length;i++) {
                if (args[i].equalsIgnoreCase("animated")) animated = true;
                if (args[i].equalsIgnoreCase("instant")) animated = false;
                if (args[i].equalsIgnoreCase("clear")||args[i].equalsIgnoreCase("preserve")||args[i].equalsIgnoreCase("platform")) terrain = args[i].toUpperCase();
            }
        }

        if (templateArg != null) {
            if (!(sender instanceof Player)) { sender.sendMessage(plugin.getConfigManager().getMessage("player-only")); return true; }
            Player p = (Player) sender;
            if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")) { p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
            SpawnTemplate t = TemplateRegistry.get(templateArg);
            if (t == null) { p.sendMessage(prefix + plugin.getConfigManager().getMessage("template-not-found", java.util.Map.of("template", templateArg))); return true; }
            if (!plugin.getConfigManager().isTemplateEnabled(t.getId())) { p.sendMessage(prefix + ChatColor.RED + "Template disabled in config."); return true; }
            if (terrain == null) terrain = plugin.getConfigManager().getTerrain(t.getId());
            int size = plugin.getConfigManager().getTemplateSize(t.getId());
            int height = plugin.getConfigManager().getTemplateHeight(t.getId());
            // 2GB guard: estimate blocks (hollow walls ~ size*4*height + platform)
            long estBlocks = (long)size * size / 4 + (long)size * 4 * height; // ~80% less than solid
            int maxBlocks = plugin.getConfigManager().getMaxBlocksPerBuild();
            if (estBlocks > maxBlocks) {
                p.sendMessage(prefix + ChatColor.RED + "Build too large for 2GB mode: ~" + estBlocks + " > " + maxBlocks + " blocks");
                p.sendMessage(ChatColor.GRAY + "Use smaller Low template, or set building.low-ram: false and max-blocks-per-build higher (needs 4GB+)");
                p.sendMessage(ChatColor.GRAY + "Or try: /spawnbuild " + t.getId().toLowerCase() + " clear (current: low-ram=" + plugin.getConfig().getBoolean("building.low-ram", true) + ")");
                return true;
            }
            // Warn if high CPU
            if (size >= 200 && !com.spawnarchitect.util.FAWEUtil.isFAWEAvailable()) {
                p.sendMessage(ChatColor.YELLOW + "Note: Gigantic without FAWE will be throttled to 1000 blocks/tick to keep 2GB/100% CPU safe (slower but no lag)");
            }
            // Parse rotation/mirror from args
            int rotation = 0; boolean mirrorX=false, mirrorZ=false;
            for (String a : args) {
                if (a.toLowerCase().startsWith("rotate:")) try { rotation = Integer.parseInt(a.split(":")[1]) % 360; } catch(Exception ignored){}
                if (a.equalsIgnoreCase("mirrorx")) mirrorX=true;
                if (a.equalsIgnoreCase("mirrorz")) mirrorZ=true;
                if (a.equalsIgnoreCase("mirror")) mirrorX=true;
            }
            Location center = new Location(p.getWorld(), p.getLocation().getBlockX(), p.getLocation().getBlockY(), p.getLocation().getBlockZ());
            SpawnTemplate.BuildContext ctx = new SpawnTemplate.BuildContext(animated, terrain, size, height);

            // backup
            if (plugin.getConfig().getBoolean("building.backup-enabled", true)) {
                p.sendMessage(prefix + ChatColor.GRAY + "Creating backup...");
                plugin.getBackupManager().createBackup(center, size, t.getId());
            }
            // FAWE async check
            boolean useFAWE = com.spawnarchitect.util.FAWEUtil.isFAWEAvailable() && plugin.getConfig().getBoolean("building.fawe-async", true);
            if (useFAWE) p.sendMessage(prefix + ChatColor.GRAY + "FAWE async enabled - building without lag...");

            final int fRotation = rotation;
            final boolean fMirrorX = mirrorX, fMirrorZ = mirrorZ;
            if (animated) {
                // For animated with rotation, set context per layer
                com.spawnarchitect.util.BlockUtil.setRotationContext(center.getBlockX(), center.getBlockZ(), fRotation, fMirrorX, fMirrorZ);
                new com.spawnarchitect.util.AnimatedBuilder(plugin, t, center, ctx, p).start();
                // clear after build completes is handled inside builder, but ensure clear after delay
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> com.spawnarchitect.util.BlockUtil.clearRotationContext(), 20*6);
            } else {
                long start = System.currentTimeMillis();
                com.spawnarchitect.util.BlockUtil.setRotationContext(center.getBlockX(), center.getBlockZ(), fRotation, fMirrorX, fMirrorZ);
                if (useFAWE) {
                    final long fStart = start;
                    com.spawnarchitect.util.FAWEUtil.runAsync(plugin, () -> {
                        t.build(center, ctx);
                        com.spawnarchitect.util.BlockUtil.clearRotationContext();
                        plugin.getServer().getScheduler().runTask(plugin, () -> {
                            Location spawnLoc = new Location(center.getWorld(), center.getX()+0.5, center.getY()+2, center.getZ()+0.5);
                            plugin.getSpawnManager().setSpawn(spawnLoc);
                            long time = System.currentTimeMillis() - fStart;
                            p.sendMessage(prefix + ChatColor.GREEN + "✓ " + t.getDisplayName() + ChatColor.GREEN + " built! (" + time + "ms)" + (fRotation!=0?" rot:"+fRotation:"") + (useFAWE?" [FAWE]":""));
                        });
                    });
                } else {
                    t.build(center, ctx);
                    com.spawnarchitect.util.BlockUtil.clearRotationContext();
                    long time = System.currentTimeMillis() - start;
                    Location spawnLoc = new Location(center.getWorld(), center.getX()+0.5, center.getY()+2, center.getZ()+0.5);
                    plugin.getSpawnManager().setSpawn(spawnLoc);
                    p.sendMessage(prefix + ChatColor.GREEN + "✓ " + t.getDisplayName() + ChatColor.GREEN + " built! (" + time + "ms)" + (fRotation!=0?" rot:"+fRotation:""));
                }
            }
            return true;
        }

        // Help
        sender.sendMessage(prefix + ChatColor.GOLD + "SpawnArchitect v1.0.0" + ChatColor.GRAY + " - 100 templates (2GB friendly)");
        sender.sendMessage(ChatColor.YELLOW + "/spawns" + ChatColor.GRAY + " - Open GUI (paginated, 100)");
        sender.sendMessage(ChatColor.YELLOW + "/spawnbuild <template> [animated] [terrain] [rotate:90]" + ChatColor.GRAY + " - Build directly");
        sender.sendMessage(ChatColor.YELLOW + "/spawn" + ChatColor.GRAY + " - Teleport to spawn");
        sender.sendMessage(ChatColor.YELLOW + "/setspawn /setlobby /sethub" + ChatColor.GRAY + " - Set spawns");
        sender.sendMessage(ChatColor.YELLOW + "/spawn undo" + ChatColor.GRAY + " - Undo last build");
        sender.sendMessage(ChatColor.GRAY + "Templates: " + String.join(", ", TemplateRegistry.getIds()).substring(0, Math.min(100, String.join(", ", TemplateRegistry.getIds()).length())) + "... (+100 total)");
        sender.sendMessage(ChatColor.GRAY + "Low=2GB Massive/Gigantic auto-throttled to 1000 blocks/tick when low-ram:true");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            String a = args[0].toLowerCase();
            for (String id : TemplateRegistry.getIds()) if (id.toLowerCase().startsWith(a)) out.add(id.toLowerCase());
            if ("build".startsWith(a)) out.add("build");
            if ("animated".startsWith(a)) out.add("animated");
        } else if (args.length == 2) {
            String a = args[1].toLowerCase();
            if ("animated".startsWith(a)) out.add("animated");
            for (String t : new String[]{"clear","preserve","platform"}) if (t.startsWith(a)) out.add(t);
        }
        return out;
    }
}
